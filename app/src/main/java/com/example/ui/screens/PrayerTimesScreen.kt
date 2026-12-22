package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface as AndroidSurface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.PrayerCitiesData
import com.example.data.model.CityLocation
import com.example.data.model.PrayerTimesResult
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.SuccessGreen
import com.example.util.PrayerTimeCalculator
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrayerTimesScreen(
    selectedCity: CityLocation,
    methodIndex: Int,
    prayerTimes: PrayerTimesResult,
    onSelectCity: (CityLocation) -> Unit,
    onSelectMethod: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val noor = LocalNoorColors.current
    var showCityDialog by remember { mutableStateOf(false) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(false) }

    // Real offline SensorManager compass listener using DisplayManager rotation
    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val accel = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        val rotationMatrix = FloatArray(9)
        val remapped = FloatArray(9)
        val orientation = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                    System.arraycopy(event.values, 0, gravity, 0, 3)
                    hasGravity = true
                } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                    System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                    hasMag = true
                }
                if (hasGravity && hasMag && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                    val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: AndroidSurface.ROTATION_0
                    when (rotation) {
                        AndroidSurface.ROTATION_90 -> SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, remapped)
                        AndroidSurface.ROTATION_180 -> SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, remapped)
                        AndroidSurface.ROTATION_270 -> SensorManager.remapCoordinateSystem(rotationMatrix, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, remapped)
                        else -> System.arraycopy(rotationMatrix, 0, remapped, 0, 9)
                    }
                    SensorManager.getOrientation(remapped, orientation)
                    val azimuthDeg = (Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0
                    deviceAzimuth = azimuthDeg.toFloat()
                    hasCompassSensor = true
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (accel != null && mag != null) {
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sensorManager.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val qiblaPointerAngle by animateFloatAsState(
        targetValue = (prayerTimes.qiblaDegrees.toFloat() - deviceAzimuth),
        label = "qibla_arrow"
    )

    val rows = listOf(
        Triple("الفجر", prayerTimes.fajr, Icons.Filled.WbTwilight),
        Triple("الشروق", prayerTimes.sunrise, Icons.Filled.WbSunny),
        Triple("الظهر", prayerTimes.dhuhr, Icons.Filled.WbSunny),
        Triple("العصر", prayerTimes.asr, Icons.Filled.WbTwilight),
        Triple("المغرب", prayerTimes.maghrib, Icons.Filled.NightsStay),
        Triple("العشاء", prayerTimes.isha, Icons.Filled.NightsStay)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "مواقيت الصلاة والقبلة",
            subtitle = "${selectedCity.nameArabic}، ${selectedCity.countryArabic} • حساب محلي",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Next Prayer Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.horizontalGradient(listOf(EmeraldMid, EmeraldDeep)))
                        .border(1.6.dp, GoldPrimary, RoundedCornerShape(22.dp))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("الصلاة القادمة", color = GoldBright, style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = prayerTimes.nextPrayerName,
                                color = CreamWhite,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 32.sp
                                )
                            )
                            Text(
                                text = prayerTimes.nextPrayerTime,
                                color = GoldBright,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.Mosque,
                            contentDescription = null,
                            tint = GoldBright.copy(alpha = 0.9f),
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }
            }

            // City & Method selectors
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LuxurySectionCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showCityDialog = true }
                            .testTag("city_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.LocationCity, contentDescription = null, tint = noor.goldBorder)
                            Column {
                                Text("المدينة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(selectedCity.nameArabic, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            }
                        }
                    }

                    LuxurySectionCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { showMethodDialog = true }
                            .testTag("method_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Explore, contentDescription = null, tint = noor.goldBorder)
                            Column {
                                Text("طريقة الحساب", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    PrayerTimeCalculator.calculationMethods[methodIndex].substringBefore(" ("),
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Prayer schedule rows
            item {
                LuxurySectionCard {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        rows.forEachIndexed { idx, (name, time, icon) ->
                            val isNext = name == prayerTimes.nextPrayerName
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isNext) GoldPrimary.copy(alpha = 0.16f) else Color.Transparent)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isNext) GoldBright else noor.goldBorder,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (isNext) noor.goldBorder else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = time,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isNext) noor.goldBorder else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (idx < rows.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .height(0.8.dp)
                                        .background(noor.goldBorder.copy(alpha = 0.22f))
                                )
                            }
                        }
                    }
                }
            }

            // Qibla Compass Card
            item {
                LuxurySectionCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "اتجاه القبلة نحو الكعبة المشرفة",
                            style = MaterialTheme.typography.titleMedium,
                            color = noor.goldBorder
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "الزاوية من الشمال: ${String.format(Locale.US, "%.1f°", prayerTimes.qiblaDegrees)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Box(
                            modifier = Modifier.size(190.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            // Outer dial
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f
                                drawCircle(
                                    color = EmeraldDeep,
                                    radius = r - 4f
                                )
                                drawCircle(
                                    color = GoldPrimary,
                                    radius = r - 4f,
                                    style = Stroke(width = 5f)
                                )
                                for (deg in 0 until 360 step 30) {
                                    val rad = Math.toRadians(deg.toDouble())
                                    val inner = if (deg % 90 == 0) r - 28f else r - 18f
                                    drawLine(
                                        color = if (deg == 0) GoldBright else GoldPrimary.copy(alpha = 0.55f),
                                        start = Offset(
                                            center.x + (inner * sin(rad)).toFloat(),
                                            center.y - (inner * cos(rad)).toFloat()
                                        ),
                                        end = Offset(
                                            center.x + ((r - 10f) * sin(rad)).toFloat(),
                                            center.y - ((r - 10f) * cos(rad)).toFloat()
                                        ),
                                        strokeWidth = if (deg % 90 == 0) 4f else 2f
                                    )
                                }
                            }

                            // Rotating Qibla Needle
                            Canvas(
                                modifier = Modifier
                                    .size(140.dp)
                                    .rotate(qiblaPointerAngle)
                            ) {
                                val needle = Path().apply {
                                    moveTo(center.x, 12f)
                                    lineTo(center.x + 14f, center.y + 8f)
                                    lineTo(center.x, center.y - 6f)
                                    lineTo(center.x - 14f, center.y + 8f)
                                    close()
                                }
                                drawPath(needle, color = GoldBright)
                                drawCircle(color = SuccessGreen, radius = 8f, center = Offset(center.x, 16f))
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary)
                                    .border(2.dp, CreamWhite, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mosque,
                                    contentDescription = "القبلة",
                                    tint = EmeraldDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (hasCompassSensor) "البوصلة نشطة — وجّه السهم الأخضر نحو الأعلى"
                            else "يعرض السهم زاوية القبلة من الشمال الحقيقي (${String.format(Locale.US, "%.0f°", prayerTimes.qiblaDegrees)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("اختر المدينة") },
            text = {
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(PrayerCitiesData.cities, key = { it.id }) { city ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCityDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(city.nameArabic, fontWeight = FontWeight.SemiBold)
                            Text(city.countryArabic, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityDialog = false }) { Text("إغلاق") }
            }
        )
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("طريقة الحساب") },
            text = {
                Column {
                    PrayerTimeCalculator.calculationMethods.forEachIndexed { idx, method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectMethod(idx)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(method, fontWeight = if (idx == methodIndex) FontWeight.Bold else FontWeight.Normal)
                            if (idx == methodIndex) Text("✓", color = noor.goldBorder)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) { Text("إغلاق") }
            }
        )
    }
}
