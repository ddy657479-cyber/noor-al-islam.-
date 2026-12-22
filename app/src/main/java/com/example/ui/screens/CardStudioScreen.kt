package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.content.QuranVersesData
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class CardStylePreset(
    val id: String,
    val name: String,
    val topColor: Int,
    val bottomColor: Int,
    val borderColor: Int,
    val textColor: Int,
    val subTextColor: Int
)

private enum class ExportResolution(val label: String, val sizePx: Int) {
    RES_1K("1K", 1024),
    RES_2K("2K", 2048),
    RES_4K("4K", 4096)
}

@Composable
fun CardStudioScreen(onBack: () -> Unit) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val noor = LocalNoorColors.current

    val presets = remember {
        listOf(
            CardStylePreset("emerald", "زمردي ملكي", 0xFF0A562E.toInt(), 0xFF032312.toInt(), 0xFFF3CF68.toInt(), 0xFFFCF9EE.toInt(), 0xFFFBE185.toInt()),
            CardStylePreset("parchment", "ذهبي فاتح", 0xFFFCF5D9.toInt(), 0xFFEAD38E.toInt(), 0xFFC1922A.toInt(), 0xFF16321B.toInt(), 0xFF6B531B.toInt()),
            CardStylePreset("midnight", "ليل مبارك", 0xFF0F2B46.toInt(), 0xFF061524.toInt(), 0xFFE7C76A.toInt(), 0xFFFAF6EB.toInt(), 0xFFE7C76A.toInt()),
            CardStylePreset("burgundy", "عنابي فاخر", 0xFF4F1722.toInt(), 0xFF260910.toInt(), 0xFFF0CB6C.toInt(), 0xFFFCF6E8.toInt(), 0xFFF0CB6C.toInt())
        )
    }

    var selectedPreset by remember { mutableStateOf(presets.first()) }
    var selectedResolution by remember { mutableStateOf(ExportResolution.RES_1K) }
    var cardText by remember { mutableStateOf("﴿ فَٱذْكُرُونِي أَذْكُرْكُمْ ﴾") }
    var cardFooter by remember { mutableStateOf("سورة البقرة - الآية 152 • نور الإسلام") }
    var isSaving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "مصمم البطاقات الإسلامية",
            subtitle = "تصميم وحفظ أوفلاين 100% بدقة عالية",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Live Card Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(selectedPreset.topColor), Color(selectedPreset.bottomColor))
                        )
                    )
                    .border(3.dp, Color(selectedPreset.borderColor), RoundedCornerShape(22.dp))
                    .padding(12.dp)
                    .border(1.dp, Color(selectedPreset.borderColor).copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "نور الإسلام",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp
                        ),
                        color = Color(selectedPreset.subTextColor)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GoldOrnamentalDivider(color = Color(selectedPreset.borderColor))
                    Spacer(modifier = Modifier.height(22.dp))
                    Text(
                        text = cardText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 26.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(selectedPreset.textColor),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(22.dp))
                    GoldOrnamentalDivider(color = Color(selectedPreset.borderColor))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = cardFooter,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(selectedPreset.subTextColor),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Quick verse suggestions
            Text("اقتراحات سريعة:", style = MaterialTheme.typography.labelLarge, color = noor.goldBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuranVersesData.dailyAyahs.take(5).forEach { ayah ->
                    FilterChip(
                        selected = false,
                        onClick = {
                            cardText = "﴿ ${ayah.text} ﴾"
                            cardFooter = "${ayah.surahName} - الآية ${ayah.ayahNumber} • نور الإسلام"
                        },
                        label = { Text(ayah.surahName, fontSize = 11.5.sp) }
                    )
                }
            }

            // Theme picker
            Text("اختر التصميم:", style = MaterialTheme.typography.labelLarge, color = noor.goldBorder)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = selectedPreset.id == preset.id,
                        onClick = { selectedPreset = preset },
                        label = { Text(preset.name, fontSize = 11.sp, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = EmeraldDeep
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Resolution picker (1K / 2K / 4K)
            Text("دقة الصورة المحفوظة:", style = MaterialTheme.typography.labelLarge, color = noor.goldBorder)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExportResolution.entries.forEach { res ->
                    FilterChip(
                        selected = selectedResolution == res,
                        onClick = { selectedResolution = res },
                        label = { Text("${res.label} (${res.sizePx}×${res.sizePx})", fontSize = 11.5.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldPrimary,
                            selectedLabelColor = EmeraldDeep
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("card_res_${res.label}")
                    )
                }
            }

            // Editable Text
            OutlinedTextField(
                value = cardText,
                onValueChange = { cardText = it },
                label = { Text("نص الآية أو الدعاء") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            OutlinedTextField(
                value = cardFooter,
                onValueChange = { cardFooter = it },
                label = { Text("المرجع أو التوقيع") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    if (!isSaving) {
                        isSaving = true
                        scope.launch {
                            val ok = saveIslamicCardToGallery(
                                context = context,
                                preset = selectedPreset,
                                title = "نور الإسلام",
                                body = cardText,
                                footer = cardFooter,
                                sizePx = selectedResolution.sizePx
                            )
                            isSaving = false
                            Toast.makeText(
                                context,
                                if (ok) "تم حفظ البطاقة بدقة ${selectedResolution.label} في المعرض"
                                else "تعذّر حفظ البطاقة",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = EmeraldDeep
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_card_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.padding(end = 8.dp), color = EmeraldDeep)
                    Text("جاري التصدير بدقة ${selectedResolution.label}...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Filled.Download, contentDescription = null)
                    Text("  حفظ البطاقة في المعرض (${selectedResolution.label})", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private suspend fun saveIslamicCardToGallery(
    context: Context,
    preset: CardStylePreset,
    title: String,
    body: String,
    footer: String,
    sizePx: Int
): Boolean = withContext(Dispatchers.IO) {
    try {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val s = sizePx / 1024f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, sizePx.toFloat(),
                preset.topColor, preset.bottomColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, sizePx.toFloat(), sizePx.toFloat(), bgPaint)

        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = preset.borderColor
            style = Paint.Style.STROKE
            strokeWidth = 10f * s
        }
        canvas.drawRoundRect(RectF(36f * s, 36f * s, sizePx - 36f * s, sizePx - 36f * s), 48f * s, 48f * s, outerBorder)

        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = preset.borderColor
            alpha = 170
            style = Paint.Style.STROKE
            strokeWidth = 3f * s
        }
        canvas.drawRoundRect(RectF(62f * s, 62f * s, sizePx - 62f * s, sizePx - 62f * s), 34f * s, 34f * s, innerBorder)

        val amiriTypeface: Typeface = ResourcesCompat.getFont(context, R.font.amiri) ?: Typeface.SERIF
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = preset.subTextColor
            textSize = 54f * s
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, sizePx / 2f, 180f * s, titlePaint)

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = preset.textColor
            textSize = 72f * s
            typeface = Typeface.create(amiriTypeface, Typeface.BOLD)
        }
        val contentWidth = (sizePx - 180f * s).toInt()
        val staticLayout = StaticLayout.Builder.obtain(body, 0, body.length, bodyPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(18f * s, 1.15f)
            .build()
        canvas.save()
        canvas.translate(90f * s, (sizePx - staticLayout.height) / 2f)
        staticLayout.draw(canvas)
        canvas.restore()

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = preset.subTextColor
            textSize = 36f * s
            typeface = amiriTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(footer, sizePx / 2f, sizePx - 130f * s, footerPaint)

        val filename = "noor_card_${sizePx}_${System.currentTimeMillis()}.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/NoorAlIslam")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext false

        context.contentResolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
        }
        bitmap.recycle()
        true
    } catch (_: Exception) {
        false
    }
}
