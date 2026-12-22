package com.example.util

import com.example.data.model.CityLocation
import com.example.data.model.PrayerTimesResult
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    val calculationMethods = listOf(
        "أم القرى (مكة المكرمة)",
        "رابطة العالم الإسلامي",
        "الهيئة المصرية للمساحة",
        "جامعة العلوم الإسلامية (كراتشي)"
    )

    fun calculate(
        city: CityLocation,
        methodIndex: Int = 0,
        calendar: Calendar = Calendar.getInstance()
    ): PrayerTimesResult {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))

        val dhuhrTime = fixHour(12.0 + city.timezoneOffsetHours - city.longitude / 15.0 - eqt)

        val fajrAngle: Double
        val ishaAngle: Double?
        val ishaMinutesAfterMaghrib: Double?

        when (methodIndex) {
            1 -> { fajrAngle = 18.0; ishaAngle = 17.0; ishaMinutesAfterMaghrib = null }
            2 -> { fajrAngle = 19.5; ishaAngle = 17.5; ishaMinutesAfterMaghrib = null }
            3 -> { fajrAngle = 18.0; ishaAngle = 18.0; ishaMinutesAfterMaghrib = null }
            else -> { fajrAngle = 18.5; ishaAngle = null; ishaMinutesAfterMaghrib = 90.0 }
        }

        val sunriseDiff = sunAngleOffsetHours(city.latitude, decl, 0.833)
        val sunriseTime = dhuhrTime - sunriseDiff
        val maghribTime = dhuhrTime + sunriseDiff

        val fajrDiff = sunAngleOffsetHours(city.latitude, decl, fajrAngle)
        val fajrTime = dhuhrTime - fajrDiff

        val asrDiff = asrOffsetHours(city.latitude, decl, factor = 1.0)
        val asrTime = dhuhrTime + asrDiff

        val ishaTime = if (ishaMinutesAfterMaghrib != null) {
            maghribTime + ishaMinutesAfterMaghrib / 60.0
        } else {
            val ishaDiff = sunAngleOffsetHours(city.latitude, decl, ishaAngle ?: 17.0)
            dhuhrTime + ishaDiff
        }

        val nowHours = calendar.get(Calendar.HOUR_OF_DAY) + calendar.get(Calendar.MINUTE) / 60.0
        val schedule = listOf(
            "الفجر" to fajrTime,
            "الشروق" to sunriseTime,
            "الظهر" to dhuhrTime,
            "العصر" to asrTime,
            "المغرب" to maghribTime,
            "العشاء" to ishaTime
        )
        val next = schedule.firstOrNull { it.second > nowHours } ?: ("الفجر" to fajrTime)

        return PrayerTimesResult(
            fajr = formatHours(fajrTime),
            sunrise = formatHours(sunriseTime),
            dhuhr = formatHours(dhuhrTime),
            asr = formatHours(asrTime),
            maghrib = formatHours(maghribTime),
            isha = formatHours(ishaTime),
            nextPrayerName = next.first,
            nextPrayerTime = formatHours(next.second),
            qiblaDegrees = calculateQiblaBearing(city.latitude, city.longitude)
        )
    }

    fun calculateQiblaBearing(latDeg: Double, lonDeg: Double): Double {
        val phiK = toRad(KAABA_LAT)
        val lambdaK = toRad(KAABA_LON)
        val phi = toRad(latDeg)
        val lambda = toRad(lonDeg)

        val y = sin(lambdaK - lambda)
        val x = cos(phi) * tan(phiK) - sin(phi) * cos(lambdaK - lambda)
        var psi = toDeg(atan2(y, x))
        psi = (psi + 360.0) % 360.0
        return psi
    }

    private fun sunAngleOffsetHours(lat: Double, decl: Double, angle: Double): Double {
        val cosVal = (-sinDeg(angle) - sinDeg(lat) * sinDeg(decl)) /
            (cosDeg(lat) * cosDeg(decl))
        val clamped = cosVal.coerceIn(-1.0, 1.0)
        return toDeg(acos(clamped)) / 15.0
    }

    private fun asrOffsetHours(lat: Double, decl: Double, factor: Double): Double {
        val angle = -toDeg(atan(1.0 / (factor + tan(toRad(abs(lat - decl))))))
        return sunAngleOffsetHours(lat, decl, angle)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun formatHours(rawHours: Double): String {
        val hours = fixHour(rawHours + 0.5 / 60.0)
        val h24 = floor(hours).toInt() % 24
        val m = floor((hours - floor(hours)) * 60.0).toInt() % 60
        val suffix = if (h24 < 12) "ص" else "م"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, m, suffix)
    }

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(a: Double): Double {
        var res = a % 24.0
        if (res < 0) res += 24.0
        return res
    }

    private fun toRad(d: Double) = d * PI / 180.0
    private fun toDeg(r: Double) = r * 180.0 / PI
    private fun sinDeg(d: Double) = sin(toRad(d))
    private fun cosDeg(d: Double) = cos(toRad(d))
    private fun asinDeg(x: Double) = toDeg(asin(x.coerceIn(-1.0, 1.0)))
    private fun atan2Deg(y: Double, x: Double) = toDeg(atan2(y, x))
}
