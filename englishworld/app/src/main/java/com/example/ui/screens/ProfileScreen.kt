package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.audio.AudioStatus
import com.example.domain.models.AppLanguage
import com.example.domain.models.StaticCatalogs
import com.example.domain.models.ThemeMode
import com.example.ui.AppUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ListenButton
import com.example.ui.components.MiloAvatar
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.iconForKey

enum class ProfileSubScreen { HUB, MISSIONS, REVISION, ACHIEVEMENTS, SETTINGS }

@Composable
fun ProfileScreen(
    state: AppUiState,
    audioStatus: AudioStatus,
    initialSubScreen: ProfileSubScreen = ProfileSubScreen.HUB,
    onLanguageChange: (AppLanguage) -> Unit,
    onNameChange: (String) -> Unit,
    onDailyMinutesChange: (Int) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onSimpleModeChange: (Boolean) -> Unit,
    onMuteChange: (Boolean) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onOpenVoiceInstaller: () -> Unit,
    onSpeak: (String) -> Unit,
    onDeleteSavedSentence: (String) -> Unit,
    onResolveMistake: (String) -> Unit
) {
    var current by remember(initialSubScreen) { mutableStateOf(initialSubScreen) }

    if (current != ProfileSubScreen.HUB) {
        BackHandler { current = ProfileSubScreen.HUB }
    }

    when (current) {
        ProfileSubScreen.MISSIONS -> DailyMissionsView(state, onBack = { current = ProfileSubScreen.HUB })
        ProfileSubScreen.REVISION -> RevisionHubView(
            state = state,
            onBack = { current = ProfileSubScreen.HUB },
            onSpeak = onSpeak,
            onDeleteSentence = onDeleteSavedSentence,
            onResolveMistake = onResolveMistake
        )
        ProfileSubScreen.ACHIEVEMENTS -> AchievementsView(state, onBack = { current = ProfileSubScreen.HUB })
        ProfileSubScreen.SETTINGS -> SettingsView(
            state = state,
            audioStatus = audioStatus,
            onBack = { current = ProfileSubScreen.HUB },
            onLanguageChange = onLanguageChange,
            onNameChange = onNameChange,
            onDailyMinutesChange = onDailyMinutesChange,
            onThemeModeChange = onThemeModeChange,
            onLargeTextChange = onLargeTextChange,
            onReducedMotionChange = onReducedMotionChange,
            onSimpleModeChange = onSimpleModeChange,
            onMuteChange = onMuteChange,
            onSpeechRateChange = onSpeechRateChange,
            onOpenVoiceInstaller = onOpenVoiceInstaller
        )
        ProfileSubScreen.HUB -> {
            val level = StaticCatalogs.levelFromXp(state.totalXp)
            val unlockedBadges = state.achievements.size
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    ScreenTopBar(
                        title = "Your Profile",
                        subtitle = "Offline local-first account • No login required"
                    )
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            MiloAvatar(size = 70.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(state.prefs.displayName, style = MaterialTheme.typography.headlineMedium)
                                Text("Level $level • ${state.prefs.language.nativeName} Learner", style = MaterialTheme.typography.bodyMedium)
                                Text("${state.totalXp} XP • ${state.prefs.streakCount}-day streak", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        MiniStatCard("Words", "${state.vocabProgress.size}", Modifier.weight(1f))
                        MiniStatCard("Games", "${state.totalGames}", Modifier.weight(1f))
                        MiniStatCard("Spoke", "${state.totalSpeakingAttempts}", Modifier.weight(1f))
                        MiniStatCard("Badges", "$unlockedBadges", Modifier.weight(1f))
                    }
                }
                item {
                    ProfileNavRow("Daily Missions", "Track today's gentle goals & XP", Icons.Rounded.Flag, { current = ProfileSubScreen.MISSIONS }, "profile_missions")
                    Spacer(Modifier.height(10.dp))
                    ProfileNavRow("Smart Revision Hub", "${state.mistakes.size} mistakes • ${state.savedSentences.size} saved sentences", Icons.Rounded.Replay, { current = ProfileSubScreen.REVISION }, "profile_revision")
                    Spacer(Modifier.height(10.dp))
                    ProfileNavRow("Achievements", "$unlockedBadges / ${StaticCatalogs.achievements.size} badges unlocked", Icons.Rounded.EmojiEvents, { current = ProfileSubScreen.ACHIEVEMENTS }, "profile_achievements")
                    Spacer(Modifier.height(10.dp))
                    ProfileNavRow("Settings & Accessibility", "Language, theme, text size, audio speed & voice packs", Icons.Rounded.Settings, { current = ProfileSubScreen.SETTINGS }, "profile_settings")
                }
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Sync Status: Offline Local Storage", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "${state.pendingSyncCount} learning events queued safely in Room. Optional Supabase cloud backup SQL migrations are bundled in the source repository.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Note: Curriculum aligns broadly with CEFR A1–C1 outcomes and does not grant an official CEFR certificate.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(18.dp), modifier = modifier) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileNavRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().testTag(testTag)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
        }
    }
}

@Composable
private fun DailyMissionsView(state: AppUiState, onBack: () -> Unit) {
    val map = remember(state.todayMissions) { state.todayMissions.associateBy { it.missionKey } }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Daily Missions", "Gentle daily goals • Streak: ${state.prefs.streakCount} days", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(StaticCatalogs.dailyMissions, key = { it.key }) { def ->
                val prog = map[def.key]
                val count = prog?.progressCount ?: 0
                val done = prog?.completed == true
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(iconForKey(def.icon), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(def.title, style = MaterialTheme.typography.titleMedium)
                                Text(def.description, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(if (done) "DONE" else "+${def.xpReward} XP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        LinearProgressIndicator(
                            progress = { (count / def.targetCount.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50))
                        )
                        Text("$count / ${def.targetCount}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun RevisionHubView(
    state: AppUiState,
    onBack: () -> Unit,
    onSpeak: (String) -> Unit,
    onDeleteSentence: (String) -> Unit,
    onResolveMistake: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val lang = state.prefs.language
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Smart Revision", "Spaced repetition offline — no AI needed", onBack)
        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Mistakes (${state.mistakes.size})") })
            FilterChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Saved (${state.savedSentences.size})") })
            FilterChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text("Words (${state.vocabProgress.count { it.isSaved }})") })
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (tab) {
                0 -> {
                    if (state.mistakes.isEmpty()) {
                        item { EmptyStateCard(Icons.Rounded.Verified, "No mistakes waiting!", "Great job! Any grammar error you make will appear here for gentle revision.") }
                    } else {
                        items(state.mistakes, key = { it.id }) { m ->
                            val exp = when (lang) {
                                AppLanguage.TELUGU -> m.explanationTe
                                AppLanguage.TAMIL -> m.explanationTa
                                AppLanguage.HINDI -> m.explanationHi
                                AppLanguage.ENGLISH -> "Remember to use: \"${m.correctAnswer}\""
                            }
                            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(m.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                    Text("Incorrect: ${m.prompt}", style = MaterialTheme.typography.bodyMedium)
                                    Text("Correct: ${m.correctAnswer}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                    Text(exp, style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ListenButton(onPlay = { onSpeak(m.correctAnswer) })
                                        TextButton(onClick = { onResolveMistake(m.id) }) { Text("Mark Reviewed") }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (state.savedSentences.isEmpty()) {
                        item { EmptyStateCard(Icons.Rounded.BookmarkBorder, "No saved sentences", "Save sentences from My Language to English to revise them anytime offline.") }
                    } else {
                        items(state.savedSentences, key = { it.id }) { s ->
                            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(s.english, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        ListenButton(onPlay = { onSpeak(s.english) })
                                        IconButton(onClick = { onDeleteSentence(s.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove saved sentence")
                                        }
                                    }
                                    Text(s.regionalText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(s.pronunciation, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                else -> {
                    val savedIds = state.vocabProgress.filter { it.isSaved }.map { it.wordId }.toSet()
                    val savedWords = state.curriculum.vocabulary.filter { savedIds.contains(it.id) }
                    if (savedWords.isEmpty()) {
                        item { EmptyStateCard(Icons.Rounded.BookmarkBorder, "No bookmarked words", "Tap the bookmark icon on any vocabulary card to save it here.") }
                    } else {
                        items(savedWords, key = { it.id }) { w ->
                            Surface(color = MaterialTheme.colorScheme.surfaceContainerLow, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(w.word, style = MaterialTheme.typography.titleMedium)
                                        Text("${w.meaning(lang)} • ${w.pron(lang)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                    ListenButton(onPlay = { onSpeak(w.word) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsView(state: AppUiState, onBack: () -> Unit) {
    val unlockedSet = remember(state.achievements) { state.achievements.map { it.id }.toSet() }
    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Achievements", "${unlockedSet.size} of ${StaticCatalogs.achievements.size} earned", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(StaticCatalogs.achievements, key = { it.id }) { ach ->
                val unlocked = unlockedSet.contains(ach.id)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (unlocked) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).background(
                                if (unlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant,
                                CircleShape
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                iconForKey(ach.icon),
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ach.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(
                            if (unlocked) Icons.Rounded.Verified else Icons.Rounded.Lock,
                            contentDescription = if (unlocked) "Unlocked" else "Locked",
                            tint = if (unlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsView(
    state: AppUiState,
    audioStatus: AudioStatus,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onNameChange: (String) -> Unit,
    onDailyMinutesChange: (Int) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLargeTextChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onSimpleModeChange: (Boolean) -> Unit,
    onMuteChange: (Boolean) -> Unit,
    onSpeechRateChange: (Float) -> Unit,
    onOpenVoiceInstaller: () -> Unit
) {
    var nameDraft by remember(state.prefs.displayName) { mutableStateOf(state.prefs.displayName) }

    Column(Modifier.fillMaxSize()) {
        ScreenTopBar("Settings", "Customize learning & accessibility", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Text("Learner Name", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { onNameChange(nameDraft) }) {
                            Icon(Icons.Rounded.Check, contentDescription = "Save name")
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text("Explanation Language", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AppLanguage.entries) { l ->
                        FilterChip(
                            selected = state.prefs.language == l,
                            onClick = { onLanguageChange(l) },
                            label = { Text(l.nativeName) }
                        )
                    }
                }
            }
            item {
                Text("Daily Learning Goal", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 20).forEach { m ->
                        FilterChip(
                            selected = state.prefs.dailyGoalMinutes == m,
                            onClick = { onDailyMinutesChange(m) },
                            label = { Text("${m}m") }
                        )
                    }
                }
            }
            item {
                Text("Theme", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = state.prefs.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }
            }
            item {
                ToggleRow("Large readable text", "Increases font sizes across the app", state.prefs.largeText, onLargeTextChange)
                ToggleRow("Simple mode", "Default Adventure Map to easy List View", state.prefs.simpleMode, onSimpleModeChange)
                ToggleRow("Reduced animations", "Calmer transitions for comfort", state.prefs.reducedMotion, onReducedMotionChange)
                ToggleRow("Mute speech audio", "Silence Text-to-Speech playback", state.prefs.soundMuted, onMuteChange)
            }
            item {
                Text("Audio Playback Speed: ${"%.2f".format(state.prefs.speechRate)}x", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = state.prefs.speechRate,
                    onValueChange = onSpeechRateChange,
                    valueRange = 0.6f..1.25f
                )
                if (audioStatus is AudioStatus.Unavailable) {
                    Text(audioStatus.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
                OutlinedButton(
                    onClick = onOpenVoiceInstaller,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Download Device TTS Voice Packs")
                }
            }
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
