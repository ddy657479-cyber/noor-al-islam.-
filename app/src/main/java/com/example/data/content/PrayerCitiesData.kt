package com.example.data.content

import com.example.data.model.CityLocation

object PrayerCitiesData {
    val cities: List<CityLocation> = listOf(
        CityLocation("makkah", "مكة المكرمة", "السعودية", 21.4225, 39.8262, 3.0),
        CityLocation("madinah", "المدينة المنورة", "السعودية", 24.4672, 39.6111, 3.0),
        CityLocation("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, 3.0),
        CityLocation("jeddah", "جدة", "السعودية", 21.4858, 39.1925, 3.0),
        CityLocation("cairo", "القاهرة", "مصر", 30.0444, 31.2357, 2.0),
        CityLocation("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, 2.0),
        CityLocation("dubai", "دبي", "الإمارات", 25.2048, 55.2708, 4.0),
        CityLocation("abudhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, 4.0),
        CityLocation("doha", "الدوحة", "قطر", 25.2854, 51.5310, 3.0),
        CityLocation("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, 3.0),
        CityLocation("manama", "المنامة", "البحرين", 26.2285, 50.5860, 3.0),
        CityLocation("muscat", "مسقط", "عُمان", 23.5880, 58.3829, 4.0),
        CityLocation("amman", "عمّان", "الأردن", 31.9454, 35.9284, 3.0),
        CityLocation("jerusalem", "القدس الشريف", "فلسطين", 31.7683, 35.2137, 2.0),
        CityLocation("damascus", "دمشق", "سوريا", 33.5138, 36.2765, 3.0),
        CityLocation("baghdad", "بغداد", "العراق", 33.3152, 44.3661, 3.0),
        CityLocation("beirut", "بيروت", "لبنان", 33.8938, 35.5018, 2.0),
        CityLocation("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, 3.0),
        CityLocation("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, 2.0),
        CityLocation("tunis", "تونس", "تونس", 36.8065, 10.1815, 1.0),
        CityLocation("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, 1.0),
        CityLocation("rabat", "الرباط", "المغرب", 34.0209, -6.8416, 1.0),
        CityLocation("tripoli", "طرابلس", "ليبيا", 32.8872, 13.1913, 2.0),
        CityLocation("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, 3.0),
        CityLocation("jakarta", "جاكرتا", "إندونيسيا", -6.2088, 106.8456, 7.0),
        CityLocation("kualalumpur", "كوالالمبور", "ماليزيا", 3.1390, 101.6869, 8.0),
        CityLocation("london", "لندن", "بريطانيا", 51.5074, -0.1278, 0.0),
        CityLocation("paris", "باريس", "فرنسا", 48.8566, 2.3522, 1.0),
        CityLocation("newyork", "نيويورك", "الولايات المتحدة", 40.7128, -74.0060, -5.0)
    )

    fun findById(id: String): CityLocation = cities.find { it.id == id } ?: cities.first()
}
