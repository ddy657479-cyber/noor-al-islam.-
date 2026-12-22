package com.example.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.core.content.ContextCompat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.FavoriteItemEntity
import com.example.data.local.QuizScoreEntity
import com.example.data.local.ReadingLogEntity
import com.example.data.local.TasbihLogEntity
import com.example.data.model.FavoriteTypes
import com.example.notifications.NoorNotificationScheduler
import com.example.ui.SettingsState
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
private fun TabHeader(title: String, subtitle: String) {
    val noor = LocalNoorColors.current
    Surface(
        color = noor.headerBg,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = GoldBright,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = subtitle,
                color = CreamSoft.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItemEntity>,
    onRemove: (String) -> Unit
) {
    val context = LocalContext.current
    val noor = LocalNoorColors.current
    var filter by remember { mutableStateOf<String?>(null) }

    val filtered = remember(favorites, filter) {
        if (filter == null) favorites else favorites.filter { it.itemType == filter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabHeader("المفضلة", "كل ما حفظته من الآيات والأحاديث والأدعية والأذكار والقصص")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                null to "الكل",
                FavoriteTypes.QURAN_PAGE to "صفحات",
                FavoriteTypes.AYAH to "آيات",
                FavoriteTypes.HADITH to "أحاديث",
                FavoriteTypes.DUA to "أدعية",
                FavoriteTypes.DHIKR to "أذكار",
                FavoriteTypes.STORY to "قصص"
            ).forEach { (type, label) ->
                FilterChip(
                    selected = filter == type,
                    onClick = { filter = type },
                    label = { Text(label, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = EmeraldDeep
                    )
                )
            }
        }

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        imageVector = Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = noor.goldBorder.copy(alpha = 0.65f),
                        modifier = Modifier.size(60.dp)
                    )
                    Text(
                        text = "لا توجد عناصر محفوظة بعد",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "اضغط على أيقونة القلب بجانب أي آية أو دعاء أو ذكر لحفظه هنا أوفلاين.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    LuxurySectionCard {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(item.title, color = noor.goldBorder, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Row {
                                    IconButton(onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        cm.setPrimaryClip(ClipData.newPlainText(item.title, item.content))
                                        Toast.makeText(context, "تم النسخ", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "نسخ", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onRemove(item.id) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف من المفضلة", modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            Text(
                                text = item.content,
                                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = AmiriFontFamily, fontSize = 19.sp),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (item.subtitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    tasbihLogs: List<TasbihLogEntity>,
    readingLogs: List<ReadingLogEntity>,
    quizScores: List<QuizScoreEntity>,
    totalXp: Int,
    onClearTasbih: () -> Unit,
    onClearReading: () -> Unit
) {
    val noor = LocalNoorColors.current
    val fmt = remember { SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabHeader("السجل", "تتبع تسبيحاتك وقراءاتك ونتائج المسابقات")

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Stats Summary
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LuxurySectionCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(tasbihLogs.sumOf { it.count }.toString(), style = MaterialTheme.typography.headlineLarge, color = noor.goldBorder)
                            Text("تسبيحة مسجلة", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    LuxurySectionCard(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$totalXp", style = MaterialTheme.typography.headlineLarge, color = SuccessGreen)
                            Text("نقطة مسابقات", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // Tasbih History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("سجل التسبيحات", style = MaterialTheme.typography.titleMedium, color = noor.goldBorder)
                    if (tasbihLogs.isNotEmpty()) {
                        TextButton(onClick = onClearTasbih) { Text("مسح السجل") }
                    }
                }
            }
            if (tasbihLogs.isEmpty()) {
                item { EmptyHistoryNote("لم تحفظ أي جلسة تسبيح بعد.") }
            } else {
                items(tasbihLogs.take(15), key = { "t_${it.id}" }) { log ->
                    LuxurySectionCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(log.dhikrText, style = MaterialTheme.typography.titleSmall)
                                Text(fmt.format(Date(log.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${log.count} / ${log.target}", color = noor.goldBorder, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Reading History
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("سجل قراءة القرآن", style = MaterialTheme.typography.titleMedium, color = noor.goldBorder)
                    if (readingLogs.isNotEmpty()) {
                        TextButton(onClick = onClearReading) { Text("مسح") }
                    }
                }
            }
            if (readingLogs.isEmpty()) {
                item { EmptyHistoryNote("اضغط على علامة الحفظ بجانب أي آية لتظهر هنا.") }
            } else {
                items(readingLogs.take(10), key = { "r_${it.id}" }) { log ->
                    LuxurySectionCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("سورة ${log.surahName} • الآية ${log.ayahNumber}", style = MaterialTheme.typography.titleSmall)
                            Text(fmt.format(Date(log.timestamp)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            // Quiz History
            item {
                Text("سجل المسابقات الدينية", style = MaterialTheme.typography.titleMedium, color = noor.goldBorder)
            }
            if (quizScores.isEmpty()) {
                item { EmptyHistoryNote("أكمل أول مسابقة في قسم اختبر معلوماتك.") }
            } else {
                items(quizScores.take(10), key = { "q_${it.id}" }) { score ->
                    LuxurySectionCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = GoldBright, modifier = Modifier.size(20.dp))
                                Column {
                                    Text(score.categoryTitle, style = MaterialTheme.typography.titleSmall)
                                    Text("النتيجة: ${score.score}/${score.totalQuestions}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Text("+${score.xpEarned} نقطة", color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHistoryNote(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Filled.History, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AboutScreen(onOpenSettings: () -> Unit) {
    val noor = LocalNoorColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabHeader("حول التطبيق", "نور الإسلام — رفيقك الإيماني اليومي")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .border(2.5.dp, GoldPrimary, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_art),
                    contentDescription = "شعار نور الإسلام",
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = "نور الإسلام",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = AmiriFontFamily,
                    color = noor.goldBorder
                )
            )
            Text(
                text = "رحلتك اليومية إلى الطمأنينة",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            GoldOrnamentalDivider()

            LuxurySectionCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.OfflinePin, contentDescription = null, tint = SuccessGreen)
                        Text("أوفلاين 100% بالكامل", style = MaterialTheme.typography.titleMedium, color = SuccessGreen)
                    }
                    Text(
                        text = "يعمل التطبيق محلياً بالكامل بدون إنترنت، بدون تسجيل دخول، بدون أي خوادم خارجية، وبدون أي جمع للبيانات.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = noor.goldBorder)
                        Text("تخزين محلي آمن (Room & SharedPreferences)", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            LuxurySectionCard(
                modifier = Modifier
                    .clickable(onClick = onOpenSettings)
                    .testTag("about_open_settings")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = noor.goldBorder)
                    Text("إعدادات المظهر والخط والتجويد", style = MaterialTheme.typography.titleMedium)
                }
            }

            Text(
                text = "الإصدار 1.0 • صُمّم بكل عناية لخدمة كتاب الله وذكره",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettingsScreen(
    settings: SettingsState,
    onToggleTheme: (Boolean) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onTogglePrayerNotifications: (Boolean) -> Unit,
    onToggleMorningNotif: (Boolean) -> Unit,
    onToggleEveningNotif: (Boolean) -> Unit,
    onMorningTimeChange: (Int, Int) -> Unit,
    onEveningTimeChange: (Int, Int) -> Unit,
    onTestNotification: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val noor = LocalNoorColors.current

    var pendingNotifAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingNotifAction?.invoke()
        } else {
            Toast.makeText(context, "يرجى السماح بإذن الإشعارات لتفعيل التنبيهات المحلية", Toast.LENGTH_LONG).show()
        }
        pendingNotifAction = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                action()
            } else {
                pendingNotifAction = action
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            action()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "الإعدادات",
            subtitle = "المظهر والخط والتجويد والإشعارات المحلية",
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
            LuxurySectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = noor.goldBorder)
                        Column {
                            Text("الوضع الداكن الزمردي", style = MaterialTheme.typography.titleMedium)
                            Text("مريح للعين مع إطار ذهبي فاخر", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = settings.isDarkTheme,
                        onCheckedChange = onToggleTheme,
                        colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary),
                        modifier = Modifier.testTag("theme_switch")
                    )
                }
            }

            LuxurySectionCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.ColorLens, contentDescription = null, tint = noor.goldBorder)
                        Column {
                            Text("تلوين أحكام التجويد", style = MaterialTheme.typography.titleMedium)
                            Text("تمييز الغنة والقلقلة والمد وعلامات الوقف", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(
                        checked = settings.tajweedEnabled,
                        onCheckedChange = onToggleTajweed,
                        colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary)
                    )
                }
            }

            LuxurySectionCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.FormatSize, contentDescription = null, tint = noor.goldBorder)
                        Text("حجم خط المصحف: ${settings.quranFontSizeSp.toInt()} sp", style = MaterialTheme.typography.titleMedium)
                    }
                    Slider(
                        value = settings.quranFontSizeSp,
                        onValueChange = onFontSizeChange,
                        valueRange = 18f..36f,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldBright,
                            activeTrackColor = GoldPrimary
                        )
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "﴿ بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ﴾",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = settings.quranFontSizeSp.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Local Offline Notifications Section
            Text(
                text = "الإشعارات المحلية (أوفلاين)",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = noor.goldBorder,
                modifier = Modifier.padding(top = 6.dp)
            )

            LuxurySectionCard {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Prayer Times notifications
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = noor.goldBorder)
                            Column {
                                Text("تنبيهات مواقيت الصلاة", style = MaterialTheme.typography.titleSmall)
                                Text("تعمل تلقائياً حسب المدينة المختارة دون إنترنت", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = settings.prayerNotificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable) {
                                    runWithNotificationPermission {
                                        onTogglePrayerNotifications(true)
                                        Toast.makeText(context, "تم تفعيل تنبيهات مواقيت الصلاة", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    onTogglePrayerNotifications(false)
                                }
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary),
                            modifier = Modifier.testTag("prayer_notif_switch")
                        )
                    }

                    // Morning Adhkar notification + time picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m -> onMorningTimeChange(h, m) },
                                        settings.morningNotifHour,
                                        settings.morningNotifMinute,
                                        false
                                    ).show()
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Text("تذكير أذكار الصباح", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = noor.goldBorder, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "الساعة ${NoorNotificationScheduler.formatTime24(settings.morningNotifHour, settings.morningNotifMinute)} (اضغط للتعديل)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.morningAdhkarNotifEnabled,
                            onCheckedChange = { enable ->
                                if (enable) runWithNotificationPermission { onToggleMorningNotif(true) }
                                else onToggleMorningNotif(false)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary),
                            modifier = Modifier.testTag("morning_notif_switch")
                        )
                    }

                    // Evening Adhkar notification + time picker
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    TimePickerDialog(
                                        context,
                                        { _, h, m -> onEveningTimeChange(h, m) },
                                        settings.eveningNotifHour,
                                        settings.eveningNotifMinute,
                                        false
                                    ).show()
                                }
                                .padding(vertical = 4.dp)
                        ) {
                            Text("تذكير أذكار المساء", style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, tint = noor.goldBorder, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "الساعة ${NoorNotificationScheduler.formatTime24(settings.eveningNotifHour, settings.eveningNotifMinute)} (اضغط للتعديل)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.eveningAdhkarNotifEnabled,
                            onCheckedChange = { enable ->
                                if (enable) runWithNotificationPermission { onToggleEveningNotif(true) }
                                else onToggleEveningNotif(false)
                            },
                            colors = SwitchDefaults.colors(checkedTrackColor = GoldPrimary),
                            modifier = Modifier.testTag("evening_notif_switch")
                        )
                    }

                    Button(
                        onClick = {
                            runWithNotificationPermission {
                                onTestNotification()
                                Toast.makeText(context, "تم إرسال إشعار تجريبي", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldPrimary,
                            contentColor = EmeraldDeep
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_notif_button")
                    ) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text("  إرسال إشعار تجريبي", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
