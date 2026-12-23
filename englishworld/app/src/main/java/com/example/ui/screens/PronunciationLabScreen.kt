package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.speech.SpeechState
import com.example.domain.models.SpeechComparisonResult
import com.example.ui.AppUiState
import com.example.ui.components.ListenButton
import com.example.ui.components.ScreenTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PronunciationLabScreen(
    state: AppUiState,
    speechState: SpeechState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onRecordSpeaking: (String, String) -> SpeechComparisonResult
) {
    val context = LocalContext.current
    val lang = state.prefs.language
    val drills = state.curriculum.pronunciationDrills
    var selectedDrillIndex by remember { mutableIntStateOf(0) }
    var activeTarget by remember { mutableStateOf<String?>(null) }
    var comparison by remember { mutableStateOf<SpeechComparisonResult?>(null) }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onStartSpeech("en-IN")
    }

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result && activeTarget != null) {
            comparison = onRecordSpeaking(activeTarget!!, speechState.text)
            onClearSpeech()
        }
    }

    val currentDrill = drills.getOrNull(selectedDrillIndex)

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = "Pronunciation Lab",
            subtitle = "Supportive word checks — never mocks accents",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(drills.size) { i ->
                FilterChip(
                    selected = i == selectedDrillIndex,
                    onClick = { selectedDrillIndex = i; comparison = null },
                    label = { Text(drills[i].title) }
                )
            }
        }

        if (currentDrill != null) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Focus Pair: ${currentDrill.pair}", style = MaterialTheme.typography.titleLarge)
                            Text(currentDrill.tip(lang), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                comparison?.let { comp ->
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(comp.category.label, style = MaterialTheme.typography.titleMedium)
                                Text("Recognised: \"${comp.recognized}\"", style = MaterialTheme.typography.bodySmall)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    comp.wordDiffs.forEach { d ->
                                        Surface(
                                            color = if (d.matched) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                d.word,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                                Text(comp.category.encouragement, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                if (speechState is SpeechState.Error) {
                    item {
                        Text(speechState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }

                items(currentDrill.items) { item ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${item.word}  ↔  ${item.contrast}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text("Tap to hear slowly or repeat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                ListenButton(
                                    onPlay = { onSpeak(item.sentence, false) },
                                    onSlowPlay = { onSpeak(item.sentence, true) }
                                )
                            }
                            Text(item.sentence, style = MaterialTheme.typography.bodyMedium)
                            FilledTonalButton(
                                onClick = {
                                    if (speechState is SpeechState.Listening) {
                                        onStopSpeech()
                                    } else {
                                        activeTarget = item.sentence
                                        val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                        if (ok) onStartSpeech("en-IN") else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Mic, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(if (speechState is SpeechState.Listening && activeTarget == item.sentence) "Listening..." else "Repeat Sentence")
                            }
                        }
                    }
                }
            }
        }
    }
}
