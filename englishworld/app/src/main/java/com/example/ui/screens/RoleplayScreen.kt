package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.conversation.CoachEvaluation
import com.example.core.speech.SpeechState
import com.example.domain.models.RoleplayScenario
import com.example.domain.models.RoleplayStep
import com.example.ui.AppUiState
import com.example.ui.components.ListenButton
import com.example.ui.components.MiloAvatar
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.iconForKey

@Composable
fun RoleplayScreen(
    state: AppUiState,
    speechState: SpeechState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onEvaluate: (String, RoleplayStep) -> CoachEvaluation,
    onCompleteRoleplay: (String) -> Unit
) {
    var activeScenario by remember { mutableStateOf<RoleplayScenario?>(null) }

    if (activeScenario != null) {
        BackHandler { activeScenario = null }
        RoleplaySessionView(
            scenario = activeScenario!!,
            state = state,
            speechState = speechState,
            onBack = { activeScenario = null },
            onSpeak = onSpeak,
            onStartSpeech = onStartSpeech,
            onStopSpeech = onStopSpeech,
            onClearSpeech = onClearSpeech,
            onEvaluate = onEvaluate,
            onCompleted = { onCompleteRoleplay(activeScenario!!.id) }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = "Real-Life Roleplay",
            subtitle = "15 branching conversations • Rule-based offline coach",
            onBack = onBack
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(state.curriculum.roleplays, key = { it.id }) { sc ->
                val done = state.lessons.any { it.lessonId == "rp_${sc.id}" && it.completed }
                Surface(
                    onClick = { activeScenario = sc },
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(iconForKey(sc.icon), contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(sc.title, style = MaterialTheme.typography.titleMedium)
                            Text("${sc.setting} • You play ${sc.role} • ${sc.level}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (done) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleplaySessionView(
    scenario: RoleplayScenario,
    state: AppUiState,
    speechState: SpeechState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onEvaluate: (String, RoleplayStep) -> CoachEvaluation,
    onCompleted: () -> Unit
) {
    val context = LocalContext.current
    val lang = state.prefs.language
    var stepIndex by remember { mutableIntStateOf(0) }
    var freeInput by remember(stepIndex) { mutableStateOf("") }
    var lastEvaluation by remember(stepIndex) { mutableStateOf<CoachEvaluation?>(null) }
    var finished by remember { mutableStateOf(false) }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onStartSpeech("en-IN")
    }

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result && !finished) {
            val step = scenario.steps[stepIndex]
            freeInput = speechState.text
            lastEvaluation = onEvaluate(speechState.text, step)
            onSpeak(lastEvaluation!!.reply, false)
            onClearSpeech()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = scenario.title,
            subtitle = "You: ${scenario.role} • Partner: ${scenario.partner}",
            onBack = onBack
        )

        if (finished) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MiloAvatar(size = 88.dp)
                Spacer(Modifier.height(14.dp))
                Text("Conversation Complete!", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text("You completed \"${scenario.title}\" with confidence.", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(20.dp))
                Button(onClick = onBack, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    Text("Explore More Scenarios")
                }
            }
            return
        }

        val step = scenario.steps[stepIndex]
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Turn ${stepIndex + 1} of ${scenario.steps.size}", style = MaterialTheme.typography.labelLarge)

            // Partner message bubble
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(step.speaker, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                        ListenButton(onPlay = { onSpeak(step.line, false) }, onSlowPlay = { onSpeak(step.line, true) })
                    }
                    Text("\"${step.line}\"", style = MaterialTheme.typography.titleLarge)
                    Text("Hint (${lang.nativeName}): ${step.hint(lang)}", style = MaterialTheme.typography.bodySmall)
                }
            }

            Text("Suggested responses:", style = MaterialTheme.typography.labelLarge)
            step.options.forEach { opt ->
                OutlinedButton(
                    onClick = {
                        freeInput = opt.text
                        lastEvaluation = CoachEvaluation(opt.reply, opt.tip, isSupportedMatch = true, isStrongResponse = opt.isBest)
                        onSpeak(opt.reply, false)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(opt.text, modifier = Modifier.padding(vertical = 4.dp))
                }
            }

            // Type or Speak free response
            OutlinedTextField(
                value = freeInput,
                onValueChange = { freeInput = it },
                label = { Text("Or type your own English reply") },
                trailingIcon = {
                    Row {
                        IconButton(onClick = {
                            if (speechState is SpeechState.Listening) onStopSpeech()
                            else {
                                val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                if (ok) onStartSpeech("en-IN") else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }) {
                            Icon(Icons.Rounded.Mic, contentDescription = "Speak reply")
                        }
                        IconButton(onClick = {
                            if (freeInput.isNotBlank()) {
                                val ev = onEvaluate(freeInput, step)
                                lastEvaluation = ev
                                onSpeak(ev.reply, false)
                            }
                        }) {
                            Icon(Icons.Rounded.Send, contentDescription = "Send reply")
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            lastEvaluation?.let { ev ->
                Surface(
                    color = if (ev.isStrongResponse) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${step.speaker}: \"${ev.reply}\"", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Coach Milo: ${ev.feedbackTip}", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Button(
                    onClick = {
                        if (stepIndex < scenario.steps.lastIndex) stepIndex++
                        else { finished = true; onCompleted() }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text(if (stepIndex < scenario.steps.lastIndex) "Next Turn" else "Finish Roleplay")
                }
            }
        }
    }
}
