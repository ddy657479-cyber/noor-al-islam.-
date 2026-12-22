package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.StoriesData
import com.example.data.model.FavoriteTypes
import com.example.data.model.StoryCategory
import com.example.data.model.StoryItem
import com.example.ui.components.LuxurySectionCard
import com.example.ui.components.NoorSubScreenTopBar
import com.example.ui.components.bounceClickScale
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalNoorColors
import com.example.ui.theme.RoseFavorite
import com.example.ui.theme.SuccessGreen

@Composable
fun StoriesScreen(
    favoriteIds: Set<String>,
    onToggleFavorite: (String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf<StoryCategory?>(null) }
    var activeStory by remember { mutableStateOf<StoryItem?>(null) }

    BackHandler {
        if (activeStory != null) activeStory = null else onBack()
    }

    val noor = LocalNoorColors.current

    AnimatedContent(
        targetState = activeStory,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(tween(240)) + scaleIn(tween(240), initialScale = 0.94f)) togetherWith
                    (fadeOut(tween(170)) + scaleOut(tween(170), targetScale = 1.03f))
            } else {
                (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 1.03f)) togetherWith
                    (fadeOut(tween(170)) + scaleOut(tween(170), targetScale = 0.95f))
            }
        },
        label = "story_shared_transition"
    ) { storyOrNull ->
        if (storyOrNull != null) {
            val story = storyOrNull
            val favId = "story_${story.id}"
            val isFav = favoriteIds.contains(favId)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
            NoorSubScreenTopBar(
                title = story.title,
                subtitle = "${story.category.titleArabic} • ${story.readTimeMinutes} دقائق قراءة",
                onBack = { activeStory = null },
                trailing = {
                    IconButton(
                        onClick = {
                            onToggleFavorite(favId, FavoriteTypes.STORY, story.title, story.summary, story.category.titleArabic)
                        }
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "حفظ القصة",
                            tint = if (isFav) RoseFavorite else GoldBright
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LuxurySectionCard {
                    Text(
                        text = story.body,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = AmiriFontFamily,
                            fontSize = 21.sp,
                            lineHeight = 38.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(18.dp)
                    )
                }

                LuxurySectionCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "دروس وعبر من القصة",
                            style = MaterialTheme.typography.titleMedium,
                            color = noor.goldBorder
                        )
                        story.lessons.forEach { lesson ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp)
                                )
                                Text(
                                    text = lesson,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
            }
        } else {
            val stories = remember(selectedCategory) { StoriesData.byCategory(selectedCategory) }

            Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        NoorSubScreenTopBar(
            title = "قصص الأنبياء والسيرة",
            subtitle = "مواقف خالدة ودروس وعبر",
            onBack = onBack
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("الكل", fontSize = 11.5.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GoldPrimary,
                    selectedLabelColor = EmeraldDeep
                )
            )
            StoryCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.titleArabic.removePrefix("قصص ").removePrefix("مواقف "), fontSize = 11.5.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = EmeraldDeep
                    ),
                    modifier = Modifier.testTag("story_tab_${cat.name}")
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
            items(stories, key = { it.id }) { story ->
                LuxurySectionCard(
                    modifier = Modifier
                        .bounceClickScale(0.97f)
                        .clickable { activeStory = story }
                        .testTag("story_card_${story.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                color = GoldPrimary.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(0.7.dp, noor.goldBorder.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "${story.category.titleArabic} • ${story.readTimeMinutes} دقائق",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = noor.goldBorder,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = story.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 20.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = story.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = noor.goldBorder
                        )
                    }
                }
            }
        }
        }
        }
    }
}
