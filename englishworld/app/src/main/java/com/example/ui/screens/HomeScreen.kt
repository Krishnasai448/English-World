package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.models.StaticCatalogs
import com.example.ui.AppUiState
import com.example.ui.components.ListenButton
import com.example.ui.components.MiloAvatar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatPill
import com.example.ui.components.iconForKey

@Composable
fun HomeScreen(
    state: AppUiState,
    onNavigateLearn: () -> Unit,
    onNavigateSpeak: () -> Unit,
    onNavigateGames: () -> Unit,
    onOpenCoach: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenMissions: () -> Unit,
    onOpenRevision: () -> Unit,
    onSpeakWord: (String) -> Unit
) {
    val lang = state.prefs.language
    val level = StaticCatalogs.levelFromXp(state.totalXp)
    val xpInLevel = StaticCatalogs.xpIntoLevel(state.totalXp)
    val dailyTargetXp = state.prefs.dailyGoalMinutes * 5
    val dailyProgress = (state.prefs.dailyXpToday / dailyTargetXp.toFloat()).coerceIn(0f, 1f)
    val recentWords = state.curriculum.vocabulary.take(6)

    val completedMissionsCount = state.todayMissions.count { it.completed }
    val nextDest = state.curriculum.destinations.lastOrNull { state.totalXp >= it.requiredXp }
        ?: state.curriculum.destinations.firstOrNull()

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Greeting + Brand + Stats Header
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                MiloAvatar(size = 56.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "${lang.sampleGreeting} ${state.prefs.displayName}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "Level $level • ${lang.nativeName} → English",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                StatPill(
                    icon = Icons.Rounded.Star,
                    label = "${state.totalXp} XP",
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                )
                StatPill(
                    icon = Icons.Rounded.LocalFireDepartment,
                    label = "${state.prefs.streakCount} day streak",
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
                StatPill(
                    icon = Icons.Rounded.WifiOff,
                    label = "Offline",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // Hero Banner with Continue Learning & Daily Progress
        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenMap)
                    .testTag("home_hero_card")
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(178.dp)) {
                    Image(
                        painter = painterResource(R.drawable.img_home_hero),
                        contentDescription = "EnglishWorld floating island",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.08f),
                                        Color(0xFF063B37).copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = "CONTINUE JOURNEY • ${nextDest?.cefr ?: "A1"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFE4A3),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = nextDest?.title ?: "Welcome Village",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LinearProgressIndicator(
                                progress = { dailyProgress },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = Color(0xFFF59E0B),
                                trackColor = Color.White.copy(alpha = 0.3f)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${state.prefs.dailyXpToday}/$dailyTargetXp XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Flagship Microphone Entry Point: My Language to English
        item {
            Surface(
                onClick = onOpenCoach,
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_coach_mic_card")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .background(MaterialTheme.colorScheme.secondary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Mic,
                            contentDescription = "Speak in your language",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "My Language to English",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            "Speak or type in ${lang.nativeName} — learn natural English!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        // The 3 Most Prominent Actions
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PrimaryActionTile(
                    title = "Learn\nEnglish",
                    icon = Icons.Rounded.MenuBook,
                    bg = MaterialTheme.colorScheme.primaryContainer,
                    fg = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onNavigateLearn,
                    modifier = Modifier.weight(1f).testTag("action_learn_english")
                )
                PrimaryActionTile(
                    title = "Speak\nEnglish",
                    icon = Icons.Rounded.RecordVoiceOver,
                    bg = MaterialTheme.colorScheme.tertiaryContainer,
                    fg = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = onNavigateSpeak,
                    modifier = Modifier.weight(1f).testTag("action_speak_english")
                )
                PrimaryActionTile(
                    title = "Play\nGames",
                    icon = Icons.Rounded.SportsEsports,
                    bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    fg = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onNavigateGames,
                    modifier = Modifier.weight(1f).testTag("action_play_games")
                )
            }
        }

        // Today's Missions & Revision Reminder side-by-side
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    onClick = onOpenMissions,
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.weight(1f).testTag("home_missions_card")
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Flag, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(6.dp))
                            Text("Missions", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "$completedMissionsCount / ${StaticCatalogs.dailyMissions.size} done",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Level progress: $xpInLevel/100 XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    onClick = onOpenRevision,
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.weight(1f).testTag("home_revision_card")
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Replay, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(6.dp))
                            Text("Revision", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${state.mistakes.size} to review",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            "${state.savedSentences.size} saved sentences",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Words Carousel
        item {
            SectionHeader("Start With Easy Words", "See All", onNavigateLearn)
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recentWords, key = { it.id }) { word ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 1.dp,
                        modifier = Modifier.width(180.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        iconForKey(word.icon),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                ListenButton(onPlay = { onSpeakWord(word.word) })
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(word.word, style = MaterialTheme.typography.titleLarge)
                            Text(
                                word.meaning(lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                word.pron(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun PrimaryActionTile(
    title: String,
    icon: ImageVector,
    bg: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = bg,
        contentColor = fg,
        modifier = modifier.height(112.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}
