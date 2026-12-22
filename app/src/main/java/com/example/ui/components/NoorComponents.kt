package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.AppScreen
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CreamSoft
import com.example.ui.theme.CreamWhite
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors

@Composable
fun GoldOrnamentalDivider(
    modifier: Modifier = Modifier,
    color: Color = GoldLight
) {
    Canvas(
        modifier = modifier
            .height(14.dp)
            .fillMaxWidth(0.55f)
    ) {
        val midY = size.height / 2f
        val midX = size.width / 2f

        // Left & right lines
        drawLine(
            color = color.copy(alpha = 0.85f),
            start = Offset(0f, midY),
            end = Offset(midX - 24f, midY),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = color.copy(alpha = 0.85f),
            start = Offset(midX + 24f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 2.2f,
            cap = StrokeCap.Round
        )

        // Center diamond ornament
        val diamond = Path().apply {
            moveTo(midX, midY - 7f)
            lineTo(midX + 10f, midY)
            lineTo(midX, midY + 7f)
            lineTo(midX - 10f, midY)
            close()
        }
        drawPath(diamond, color = color, style = Stroke(width = 2.2f))
        drawCircle(color = color, radius = 3.2f, center = Offset(midX, midY))
        drawCircle(color = color.copy(alpha = 0.85f), radius = 2.5f, center = Offset(midX - 20f, midY))
        drawCircle(color = color.copy(alpha = 0.85f), radius = 2.5f, center = Offset(midX + 20f, midY))
    }
}

@Composable
fun EmeraldGoldFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    iconTint: Color = GoldBright
) {
    val noor = LocalNoorColors.current
    val shape = RoundedCornerShape(18.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .goldGlowBorder(
                cornerRadius = 18.dp,
                glowAlpha = if (noor.isDark) 0.24f else 0.14f,
                glowStroke = 5.dp
            )
            .bounceClickScale(0.965f, glowCornerRadius = 18.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(noor.cardGradientStart, noor.cardGradientEnd)
                )
            )
            .border(
                width = 1.6.dp,
                brush = Brush.linearGradient(listOf(GoldBright, GoldPrimary, GoldLight)),
                shape = shape
            )
            .padding(2.5.dp)
            .border(
                width = 0.6.dp,
                color = GoldBright.copy(alpha = 0.45f),
                shape = RoundedCornerShape(15.5.dp)
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Right icon badge (in RTL this is start side)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                GoldBright.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = CreamWhite,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        lineHeight = 17.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    color = CreamSoft.copy(alpha = 0.9f),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = GoldBright.copy(alpha = 0.85f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun NoorSubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {}
) {
    val noor = LocalNoorColors.current
    Surface(
        color = noor.headerBg,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = GoldBright
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            brush = goldTitleBrush(isDark = true)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = CreamSoft.copy(alpha = 0.88f),
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                trailing()
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                GoldPrimary,
                                GoldBright,
                                GoldPrimary,
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}

private data class BottomNavTab(
    val screen: AppScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun NoorBottomBar(
    currentScreen: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    val noor = LocalNoorColors.current
    val tabs = listOf(
        BottomNavTab(AppScreen.Home, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        BottomNavTab(AppScreen.Favorites, "المفضلة", Icons.Filled.Star, Icons.Outlined.StarOutline, "nav_favorites"),
        BottomNavTab(AppScreen.History, "السجل", Icons.Filled.History, Icons.Outlined.History, "nav_history"),
        BottomNavTab(AppScreen.About, "حول التطبيق", Icons.Filled.Info, Icons.Outlined.Info, "nav_about")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(noor.bottomBarBg)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.5.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            GoldPrimary.copy(alpha = 0.4f),
                            GoldBright,
                            GoldPrimary,
                            GoldBright,
                            GoldPrimary.copy(alpha = 0.4f)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, tab ->
                val isSelected = currentScreen == tab.screen
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "nav_icon_scale"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable { onSelect(tab.screen) }
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) GoldPrimary.copy(alpha = 0.22f)
                                    else Color.Transparent
                                )
                                .then(if (isSelected) Modifier.goldShimmer(durationMs = 2800) else Modifier)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (isSelected) GoldBright else CreamSoft.copy(alpha = 0.72f),
                                modifier = Modifier
                                    .size(24.dp)
                                    .scale(iconScale)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            color = if (isSelected) GoldBright else CreamSoft.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (index < tabs.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(GoldPrimary.copy(alpha = 0.35f))
                    )
                }
            }
        }
    }
}

@Composable
fun LuxurySectionCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val noor = LocalNoorColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (noor.isDark) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.2.dp, noor.goldBorder.copy(alpha = 0.6f)),
        shadowElevation = 2.dp
    ) {
        content()
    }
}
