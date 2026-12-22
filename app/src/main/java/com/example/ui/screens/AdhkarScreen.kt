package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AdhkarData
import com.example.data.model.DhikrCategory
import com.example.data.model.DhikrItem
import com.example.data.model.FavoriteTypes
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.RoseFavorite
import com.example.ui.theme.SuccessGreen

@Composable
fun AdhkarScreen(
    initialCategory: DhikrCategory,
    favoriteIds: Set<String>,
    onToggleFavorite: (String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    var selectedCategory by remember { mutableStateOf(initialCategory) }
    val counts = remember { mutableStateMapOf<String, Int>() }
    val items = remember(selectedCategory) { AdhkarData.byCategory(selectedCategory) }
    val noor = LocalNoorColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = selectedCategory.titleArabic,
            subtitle = selectedCategory.subtitle,
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { items.forEach { counts[it.id] = 0 } },
                    modifier = Modifier.testTag("adhkar_reset_all")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = "إعادة تعيين العدادات", tint = GoldBright)
                }
            }
        )

        // Category scrollable chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DhikrCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(category.titleArabic) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = EmeraldDeep
                    ),
                    modifier = Modifier.testTag("adhkar_tab_${category.name}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.id }) { dhikr ->
                val done = counts[dhikr.id] ?: 0
                val isComplete = done >= dhikr.targetCount
                val favId = "dhikr_${dhikr.id}"
                DhikrCard(
                    dhikr = dhikr,
                    currentCount = done,
                    isComplete = isComplete,
                    isFavorite = favoriteIds.contains(favId),
                    onTapCount = {
                        if (done < dhikr.targetCount) {
                            counts[dhikr.id] = done + 1
                        }
                    },
                    onReset = { counts[dhikr.id] = 0 },
                    onToggleFavorite = {
                        onToggleFavorite(
                            favId,
                            FavoriteTypes.DHIKR,
                            dhikr.category.titleArabic,
                            dhikr.text,
                            dhikr.reference
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun DhikrCard(
    dhikr: DhikrItem,
    currentCount: Int,
    isComplete: Boolean,
    isFavorite: Boolean,
    onTapCount: () -> Unit,
    onReset: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val noor = LocalNoorColors.current
    val progress = (currentCount.toFloat() / dhikr.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f)

    LuxurySectionCard(
        modifier = Modifier
            .clickable(onClick = onTapCount)
            .testTag("dhikr_card_${dhikr.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isComplete) SuccessGreen.copy(alpha = 0.2f) else GoldPrimary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, if (isComplete) SuccessGreen else noor.goldBorder.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isComplete) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(15.dp))
                        }
                        Text(
                            text = dhikr.reference,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isComplete) SuccessGreen else noor.goldBorder
                        )
                    }
                }

                Row {
                    IconButton(onClick = onReset) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "إعادة العداد",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "إضافة للمفضلة",
                            tint = if (isFavorite) RoseFavorite else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = dhikr.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = AmiriFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 34.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = dhikr.virtue,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (isComplete) SuccessGreen else GoldPrimary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isComplete) "تم الذكر بحمد الله ✓" else "اضغط على البطاقة للعد",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isComplete) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isComplete) SuccessGreen else GoldPrimary)
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$currentCount / ${dhikr.targetCount}",
                        color = EmeraldDeep,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
