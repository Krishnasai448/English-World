package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.speech.SpeechState
import com.example.domain.models.GameType
import com.example.domain.models.GrammarItem
import com.example.domain.models.SpeechComparisonResult
import com.example.ui.AppUiState
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.iconForKey

@Composable
fun GamesHubScreen(
    state: AppUiState,
    speechState: SpeechState,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onRecordSpeaking: (String, String) -> SpeechComparisonResult,
    onGrammarAnswer: (GrammarItem, String, Boolean) -> Unit,
    onCompleteGame: (GameType, Int, Int) -> Unit
) {
    var activeGame by remember { mutableStateOf<GameType?>(null) }

    if (activeGame != null) {
        BackHandler {
            onStopSpeech()
            onClearSpeech()
            activeGame = null
        }
        GameSessionScreen(
            gameType = activeGame!!,
            state = state,
            speechState = speechState,
            onBack = {
                onStopSpeech()
                onClearSpeech()
                activeGame = null
            },
            onSpeak = onSpeak,
            onStartSpeech = onStartSpeech,
            onStopSpeech = onStopSpeech,
            onClearSpeech = onClearSpeech,
            onRecordSpeaking = onRecordSpeaking,
            onGrammarAnswer = onGrammarAnswer,
            onFinish = { score, total ->
                onCompleteGame(activeGame!!, score, total)
            }
        )
        return
    }

    val playedSet = remember(state.gameResults) { state.gameResults.map { it.gameType }.toSet() }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = "Learning Games",
            subtitle = "12 playable games • ${state.totalGames} sessions played"
        )
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.SportsEsports,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Play Offline, Earn Real XP", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${playedSet.size} of 12 games explored • Explanations in ${state.prefs.language.nativeName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(GameType.entries) { game ->
                val bg = when (game.accentIndex) {
                    0 -> MaterialTheme.colorScheme.primaryContainer
                    1 -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.secondaryContainer
                }
                val fg = when (game.accentIndex) {
                    0 -> MaterialTheme.colorScheme.onPrimaryContainer
                    1 -> MaterialTheme.colorScheme.onTertiaryContainer
                    else -> MaterialTheme.colorScheme.onSecondaryContainer
                }
                val played = playedSet.contains(game.name)
                Surface(
                    onClick = { activeGame = game },
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .testTag("game_card_${game.name.lowercase()}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(bg, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(iconForKey(game.icon), contentDescription = null, tint = fg)
                            }
                            if (played) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Played",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(game.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                game.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}
