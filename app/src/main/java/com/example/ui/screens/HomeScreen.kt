package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.MushafPagesData
import com.example.data.model.DailyAyah
import com.example.data.model.DhikrCategory
import com.example.ui.AppScreen
import com.example.ui.components.EmeraldGoldFeatureCard
import com.example.ui.components.GoldAmbientParticles
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.bounceClickScale
import com.example.ui.components.goldGlowBorder
import com.example.ui.components.goldShimmer
import com.example.ui.components.goldTitleBrush
import com.example.ui.components.staggeredFadeSlideIn
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldVoid
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldRich
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.RoseFavorite

@Composable
fun HomeScreen(
    dailyAyah: DailyAyah,
    isDailyAyahFavorite: Boolean,
    onToggleDailyFavorite: () -> Unit,
    onNextDailyAyah: () -> Unit,
    onNavigate: (AppScreen) -> Unit
) {
    val noor = LocalNoorColors.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (noor.isDark) {
                    Brush.verticalGradient(listOf(EmeraldVoid, EmeraldDeep, EmeraldVoid))
                } else {
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                }
            )
    ) {
        // Low-power ambient twinkling golden stars & drifting dust
        GoldAmbientParticles(
            modifier = Modifier.fillMaxSize(),
            isDark = noor.isDark,
            particleCount = 20
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 18.dp)
        ) {
            // 1. Luxury Islamic Hero Header (Mosque, Crescent, Minarets, Title & Settings)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(238.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_mosque),
                        contentDescription = "زخرفة إسلامية لمسجد وهلال",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle bottom gradient fade to blend cleanly into screen background
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x33021A0E),
                                        Color.Transparent,
                                        Color(0xCC042C18)
                                    )
                                )
                            )
                    )

                    // Settings gear button at top start (RTL right side)
                    IconButton(
                        onClick = { onNavigate(AppScreen.Settings) },
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .statusBarsPadding()
                            .padding(8.dp)
                            .testTag("settings_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x55042C18))
                                .border(1.2.dp, GoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "الإعدادات",
                                tint = GoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Global Search button at top end (RTL left side)
                    IconButton(
                        onClick = { onNavigate(AppScreen.GlobalSearch) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .statusBarsPadding()
                            .padding(8.dp)
                            .testTag("home_search_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(0x55042C18))
                                .border(1.2.dp, GoldBright, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "البحث الشامل",
                                tint = GoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Title + Subtitle + Ornamental Divider centered in emerald arch
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .statusBarsPadding()
                            .padding(top = 18.dp, start = 20.dp, end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "نور الإسلام",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = AmiriFontFamily,
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                brush = goldTitleBrush(isDark = true),
                                shadow = Shadow(
                                    color = Color(0xCC000000),
                                    offset = Offset(0f, 4f),
                                    blurRadius = 14f
                                )
                            ),
                            maxLines = 1,
                            modifier = Modifier.goldShimmer(durationMs = 3000)
                        )
                        Text(
                            text = "رحلتك اليومية إلى الطمأنينة",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = CreamWhite,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                shadow = Shadow(
                                    color = Color(0xAA000000),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 8f
                                )
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        GoldOrnamentalDivider()
                    }
                }
            }

            // 2. Ayah of the Day Parchment Featured Card (overlaps hero slightly!)
            item {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn(tween(300))
                ) {
                    AyahOfTheDayCard(
                        dailyAyah = dailyAyah,
                        isFavorite = isDailyAyahFavorite,
                        onToggleFavorite = onToggleDailyFavorite,
                        onNextAyah = onNextDailyAyah,
                        onOpenSurah = {
                            onNavigate(
                                AppScreen.QuranReader(
                                    surahNumber = dailyAyah.surahNumber,
                                    initialPage = MushafPagesData.estimatePageForAyah(
                                        dailyAyah.surahNumber,
                                        dailyAyah.ayahNumber
                                    )
                                )
                            )
                        },
                        modifier = Modifier
                            .padding(horizontal = 14.dp)
                            .offset(y = (-14).dp)
                    )
                }
            }

            // 3. Two-Column Feature Grid (10 Cards matching screenshot exactly!)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Row 1
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.staggeredFadeSlideIn(index = 0)
                    ) {
                        EmeraldGoldFeatureCard(
                            title = "القرآن الكريم",
                            subtitle = "قراءة - تفسير - حفظ",
                            icon = Icons.Filled.MenuBook,
                            onClick = { onNavigate(AppScreen.QuranList) },
                            testTag = "card_quran",
                            modifier = Modifier.weight(1f)
                        )
                        EmeraldGoldFeatureCard(
                            title = "الأحاديث النبوية",
                            subtitle = "أحاديث صحيحة بالتخريج",
                            icon = Icons.Filled.FormatQuote,
                            onClick = { onNavigate(AppScreen.Hadiths) },
                            testTag = "card_hadiths",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.staggeredFadeSlideIn(index = 1)
                    ) {
                        EmeraldGoldFeatureCard(
                            title = "أذكار الصباح",
                            subtitle = "للبداية المباركة",
                            icon = Icons.Filled.WbSunny,
                            onClick = { onNavigate(AppScreen.Adhkar(DhikrCategory.MORNING)) },
                            testTag = "card_morning_adhkar",
                            modifier = Modifier.weight(1f)
                        )
                        EmeraldGoldFeatureCard(
                            title = "أذكار المساء",
                            subtitle = "لراحة القلب",
                            icon = Icons.Filled.NightsStay,
                            onClick = { onNavigate(AppScreen.Adhkar(DhikrCategory.EVENING)) },
                            testTag = "card_evening_adhkar",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 3
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.staggeredFadeSlideIn(index = 2)
                    ) {
                        EmeraldGoldFeatureCard(
                            title = "المسبحة الإلكترونية",
                            subtitle = "اذكر واحسب",
                            icon = Icons.Filled.AutoAwesome,
                            onClick = { onNavigate(AppScreen.Tasbih) },
                            testTag = "card_tasbih",
                            modifier = Modifier.weight(1f)
                        )
                        EmeraldGoldFeatureCard(
                            title = "مواقيت الصلاة",
                            subtitle = "مع اتجاه القبلة",
                            icon = Icons.Filled.Mosque,
                            onClick = { onNavigate(AppScreen.PrayerTimes) },
                            testTag = "card_prayer_times",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 4
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.staggeredFadeSlideIn(index = 3)
                    ) {
                        EmeraldGoldFeatureCard(
                            title = "الأدعية",
                            subtitle = "لكل حال وحاجة",
                            icon = Icons.Filled.VolunteerActivism,
                            onClick = { onNavigate(AppScreen.Duas) },
                            testTag = "card_duas",
                            modifier = Modifier.weight(1f)
                        )
                        EmeraldGoldFeatureCard(
                            title = "اختبر معلوماتك",
                            subtitle = "20 اختباراً • 200 سؤال",
                            icon = Icons.Filled.Quiz,
                            onClick = { onNavigate(AppScreen.QuizHub) },
                            testTag = "card_quiz",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 5
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.staggeredFadeSlideIn(index = 4)
                    ) {
                        EmeraldGoldFeatureCard(
                            title = "قصص الأنبياء",
                            subtitle = "20 قصة نبي ودروس وعبر",
                            icon = Icons.Filled.AutoStories,
                            onClick = { onNavigate(AppScreen.Stories) },
                            testTag = "card_stories",
                            modifier = Modifier.weight(1f)
                        )
                        EmeraldGoldFeatureCard(
                            title = "المفضلة",
                            subtitle = "احفظ ما تحب",
                            icon = Icons.Filled.Favorite,
                            onClick = { onNavigate(AppScreen.Favorites) },
                            testTag = "card_favorites",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Extra quick banner: Offline Islamic Card Designer (1K / 2K / 4K) + Sleep/After-prayer adhkar shortcut
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.staggeredFadeSlideIn(index = 5)
                    ) {
                        EmeraldGoldFeatureCard(
                            title = "أذكار النوم",
                            subtitle = "لسكينة الليل",
                            icon = Icons.Filled.Bedtime,
                            onClick = { onNavigate(AppScreen.Adhkar(DhikrCategory.SLEEP)) },
                            testTag = "card_sleep_adhkar",
                            modifier = Modifier.weight(1f)
                        )
                        EmeraldGoldFeatureCard(
                            title = "مصمم البطاقات",
                            subtitle = "صور بدقة 1K / 2K / 4K",
                            icon = Icons.Filled.Palette,
                            onClick = { onNavigate(AppScreen.CardStudio) },
                            testTag = "card_studio",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahOfTheDayCard(
    dailyAyah: DailyAyah,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onNextAyah: () -> Unit,
    onOpenSurah: () -> Unit,
    modifier: Modifier = Modifier
) {
    val noor = LocalNoorColors.current
    val cardShape = RoundedCornerShape(22.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp)
                .goldGlowBorder(
                    cornerRadius = 22.dp,
                    glowAlpha = if (noor.isDark) 0.30f else 0.18f,
                    glowStroke = 7.dp
                )
                .shadow(8.dp, cardShape)
                .clip(cardShape)
                .background(
                    Brush.linearGradient(
                        listOf(noor.parchmentStart, noor.parchmentEnd)
                    )
                )
                .border(2.2.dp, GoldPrimary, cardShape)
                .padding(3.dp)
                .border(0.9.dp, GoldRich.copy(alpha = 0.55f), RoundedCornerShape(19.dp))
                .bounceClickScale(0.985f, glowCornerRadius = 22.dp)
                .clickable(onClick = onOpenSurah)
                .testTag("daily_ayah_card")
                .padding(start = 10.dp, end = 10.dp, top = 20.dp, bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedContent(
                        targetState = dailyAyah,
                        transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(180)) },
                        label = "daily_ayah_anim"
                    ) { ayah ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "﴿ ${ayah.text} ﴾",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp,
                                    lineHeight = 32.sp,
                                    color = ParchmentInk
                                ),
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${ayah.surahName} - الآية ${ayah.ayahNumber}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = ParchmentInk.copy(alpha = 0.8f),
                                    fontSize = 12.5.sp
                                ),
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("daily_ayah_fav_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                                tint = if (isFavorite) RoseFavorite else ParchmentInk.copy(alpha = 0.72f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = onNextAyah,
                            modifier = Modifier.testTag("daily_ayah_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "آية أخرى",
                                tint = ParchmentInk.copy(alpha = 0.72f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Open Quran on wooden rehal illustration
                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 96.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_quran_rehal),
                        contentDescription = "مصحف مفتوح على حامل خشبي",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        // Top-center floating badge "آية اليوم"
        Surface(
            color = EmeraldDeep,
            shape = RoundedCornerShape(50),
            border = androidx.compose.foundation.BorderStroke(1.6.dp, GoldLight),
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clip(RoundedCornerShape(50))
                .goldShimmer()
        ) {
            Text(
                text = "آية اليوم",
                color = GoldBright,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
            )
        }
    }
}
