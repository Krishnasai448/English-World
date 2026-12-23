package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.speech.SpeechState
import com.example.domain.models.GameType
import com.example.domain.models.GrammarItem
import com.example.domain.models.SpeechComparisonResult
import com.example.domain.models.SpeechFeedbackCategory
import com.example.ui.AppUiState
import com.example.ui.components.ListenButton
import com.example.ui.components.MiloAvatar
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.iconForKey
import kotlinx.coroutines.delay

@Composable
fun GameSessionScreen(
    gameType: GameType,
    state: AppUiState,
    speechState: SpeechState,
    onBack: () -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onRecordSpeaking: (String, String) -> SpeechComparisonResult,
    onGrammarAnswer: (GrammarItem, String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = gameType.title,
            subtitle = gameType.subtitle,
            onBack = onBack
        )
        when (gameType) {
            GameType.WORD_HUNTER, GameType.PICTURE_VOCAB, GameType.LISTEN_DETECTIVE ->
                VocabQuizGame(gameType, state, onSpeak, onFinish, onBack)
            GameType.GRAMMAR_DETECTIVE ->
                GrammarDetectiveGame(state, onSpeak, onGrammarAnswer, onFinish, onBack)
            GameType.MISSING_WORD ->
                MissingWordGame(state, onSpeak, onFinish, onBack)
            GameType.CONVERSATION_CHALLENGE ->
                ConversationChallengeGame(state, onSpeak, onFinish, onBack)
            GameType.SPEAK_AND_WIN ->
                SpeakAndWinGame(state, speechState, onSpeak, onStartSpeech, onStopSpeech, onClearSpeech, onRecordSpeaking, onFinish, onBack)
            GameType.SENTENCE_BUILDER ->
                SentenceBuilderGame(state, onSpeak, onFinish, onBack)
            GameType.MATCH_PAIRS ->
                MatchPairsGame(state, onSpeak, onFinish, onBack)
            GameType.FAST_FIVE ->
                FastFiveGame(state, onSpeak, onFinish, onBack)
            GameType.MEMORY_MASTER ->
                MemoryMasterGame(state, onSpeak, onFinish, onBack)
            GameType.STORY_BUILDER ->
                StoryBuilderGame(state, onSpeak, onFinish, onBack)
        }
    }
}

@Composable
fun GameSummaryView(
    title: String,
    score: Int,
    total: Int,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MiloAvatar(size = 96.dp)
        Spacer(Modifier.height(16.dp))
        Text("Well Done!", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(6.dp))
        Text(
            "You scored $score out of $total in $title.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Every attempt builds confidence. Your progress has been saved offline!",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onDone,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("game_done_button")
        ) {
            Text("Back to Games")
        }
    }
}

@Composable
private fun VocabQuizGame(
    gameType: GameType,
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    val questions = remember(state.curriculum.vocabulary, gameType) {
        state.curriculum.vocabulary.shuffled().take(5)
    }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember(index) { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }

    if (questions.isEmpty()) return
    if (finished) {
        GameSummaryView(gameType.title, score, questions.size, onBack)
        return
    }

    val current = questions[index]
    val options = remember(index, current.id) {
        val distractors = state.curriculum.vocabulary.filter { it.id != current.id }.shuffled().take(3)
        (distractors + current).shuffled()
    }

    LaunchedEffect(index, gameType) {
        if (gameType == GameType.LISTEN_DETECTIVE) {
            onSpeak(current.word, false)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        LinearProgressIndicator(
            progress = { (index + 1) / questions.size.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp)
        )
        Text("Question ${index + 1} of ${questions.size} • Score: $score", style = MaterialTheme.typography.labelLarge)

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (gameType) {
                    GameType.LISTEN_DETECTIVE -> {
                        Text("Listen and choose the meaning:", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(10.dp))
                        ListenButton(
                            onPlay = { onSpeak(current.word, false) },
                            onSlowPlay = { onSpeak(current.word, true) }
                        )
                    }
                    GameType.PICTURE_VOCAB -> {
                        Text("Which English word matches this picture clue?", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier.size(84.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(iconForKey(current.icon), contentDescription = current.category, tint = Color.White, modifier = Modifier.size(46.dp))
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Category: ${current.category}", style = MaterialTheme.typography.bodySmall)
                    }
                    else -> {
                        Text("What is the English word for:", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        Text(current.meaning(lang), style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
                        Text("Clue: ${current.example.replace(current.word, "____", ignoreCase = true)}", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        options.forEach { opt ->
            val label = if (gameType == GameType.LISTEN_DETECTIVE) opt.meaning(lang) else opt.word
            val isPicked = selected == opt.id
            val isRight = opt.id == current.id
            OutlinedButton(
                onClick = {
                    if (selected == null) {
                        selected = opt.id
                        if (isRight) score++
                        onSpeak(current.word, false)
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = when {
                        selected != null && isRight -> MaterialTheme.colorScheme.primaryContainer
                        isPicked && !isRight -> MaterialTheme.colorScheme.errorContainer
                        else -> Color.Transparent
                    }
                ),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium)
            }
        }

        if (selected != null) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        if (selected == current.id) "Correct! ${current.word} = ${current.meaning(lang)}"
                        else "Correct answer: ${current.word} (${current.meaning(lang)})",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (selected == current.id) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                    Text("Pronunciation: ${current.pron(lang)}", style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(
                onClick = {
                    if (index < questions.lastIndex) index++
                    else {
                        finished = true
                        onFinish(score, questions.size)
                    }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text(if (index < questions.lastIndex) "Next Question" else "Finish Game")
            }
        }
    }
}

@Composable
private fun GrammarDetectiveGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onGrammarAnswer: (GrammarItem, String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    val items = remember(state.curriculum.grammar) { state.curriculum.grammar.shuffled().take(5) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember(index) { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }

    if (items.isEmpty()) return
    if (finished) {
        GameSummaryView("Grammar Detective", score, items.size, onBack)
        return
    }
    val current = items[index]

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LinearProgressIndicator(progress = { (index + 1) / items.size.toFloat() }, modifier = Modifier.fillMaxWidth().height(8.dp))
        Text("Case ${index + 1}/${items.size} • ${current.topic}", style = MaterialTheme.typography.labelLarge)
        Surface(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text("Find the mistake and fix it:", style = MaterialTheme.typography.labelSmall)
                Spacer(Modifier.height(6.dp))
                Text(current.wrong, style = MaterialTheme.typography.headlineMedium)
            }
        }
        current.options.forEach { opt ->
            val isRight = opt == current.correct
            val isPicked = selected == opt
            OutlinedButton(
                onClick = {
                    if (selected == null) {
                        selected = opt
                        if (isRight) score++
                        onGrammarAnswer(current, opt, isRight)
                        onSpeak(current.correct, false)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = when {
                        selected != null && isRight -> MaterialTheme.colorScheme.primaryContainer
                        isPicked && !isRight -> MaterialTheme.colorScheme.errorContainer
                        else -> Color.Transparent
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(opt, modifier = Modifier.padding(vertical = 4.dp))
            }
        }
        if (selected != null) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(current.rule, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(4.dp))
                    Text(current.explanation(lang), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            Button(
                onClick = {
                    if (index < items.lastIndex) index++
                    else { finished = true; onFinish(score, items.size) }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (index < items.lastIndex) "Next Case" else "Finish Game") }
        }
    }
}

@Composable
private fun MissingWordGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    val items = remember(state.curriculum.vocabulary) {
        state.curriculum.vocabulary.filter { it.example.contains(it.word, ignoreCase = true) }.shuffled().take(5)
    }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selected by remember(index) { mutableStateOf<String?>(null) }
    var finished by remember { mutableStateOf(false) }

    if (items.isEmpty()) return
    if (finished) {
        GameSummaryView("Missing Word", score, items.size, onBack)
        return
    }
    val current = items[index]
    val blanked = current.example.replace(Regex(Regex.escape(current.word), RegexOption.IGNORE_CASE), "______")
    val options = remember(index) {
        (state.curriculum.vocabulary.filter { it.id != current.id }.shuffled().take(3).map { it.word } + current.word).shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        LinearProgressIndicator(progress = { (index + 1) / items.size.toFloat() }, modifier = Modifier.fillMaxWidth().height(8.dp))
        Text("Fill the missing word (${index + 1}/${items.size})", style = MaterialTheme.typography.labelLarge)
        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text(blanked, style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(6.dp))
                Text("Meaning hint: ${current.meaning(lang)}", style = MaterialTheme.typography.bodySmall)
            }
        }
        options.forEach { opt ->
            val isRight = opt == current.word
            OutlinedButton(
                onClick = {
                    if (selected == null) {
                        selected = opt
                        if (isRight) score++
                        onSpeak(current.example, false)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = when {
                        selected != null && isRight -> MaterialTheme.colorScheme.primaryContainer
                        selected == opt && !isRight -> MaterialTheme.colorScheme.errorContainer
                        else -> Color.Transparent
                    }
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(opt) }
        }
        if (selected != null) {
            Text("Complete sentence: ${current.example}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Button(
                onClick = {
                    if (index < items.lastIndex) index++
                    else { finished = true; onFinish(score, items.size) }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (index < items.lastIndex) "Next" else "Finish") }
        }
    }
}

@Composable
private fun ConversationChallengeGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    val steps = remember(state.curriculum.roleplays) {
        state.curriculum.roleplays.flatMap { sc -> sc.steps.map { sc.title to it } }.shuffled().take(5)
    }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var pickedIndex by remember(index) { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }

    if (steps.isEmpty()) return
    if (finished) {
        GameSummaryView("Conversation Challenge", score, steps.size, onBack)
        return
    }
    val (sceneTitle, step) = steps[index]

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Scene: $sceneTitle (${index + 1}/${steps.size})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("${step.speaker}:", style = MaterialTheme.typography.labelMedium)
                Text("\"${step.line}\"", style = MaterialTheme.typography.titleLarge)
                Text("Hint (${lang.nativeName}): ${step.hint(lang)}", style = MaterialTheme.typography.bodySmall)
                ListenButton(onPlay = { onSpeak(step.line, false) })
            }
        }
        step.options.forEachIndexed { i, opt ->
            val picked = pickedIndex == i
            OutlinedButton(
                onClick = {
                    if (pickedIndex == null) {
                        pickedIndex = i
                        if (opt.isBest) score++
                        onSpeak(opt.reply, false)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = when {
                        picked && opt.isBest -> MaterialTheme.colorScheme.primaryContainer
                        picked && !opt.isBest -> MaterialTheme.colorScheme.tertiaryContainer
                        else -> Color.Transparent
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) { Text(opt.text, modifier = Modifier.padding(vertical = 4.dp)) }
        }
        pickedIndex?.let { i ->
            val opt = step.options[i]
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("${step.speaker} replies: \"${opt.reply}\"", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(4.dp))
                    Text("Coach tip: ${opt.tip}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Button(
                onClick = {
                    if (index < steps.lastIndex) index++
                    else { finished = true; onFinish(score, steps.size) }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (index < steps.lastIndex) "Next Scene" else "Finish") }
        }
    }
}

@Composable
private fun SpeakAndWinGame(
    state: AppUiState,
    speechState: SpeechState,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onRecordSpeaking: (String, String) -> SpeechComparisonResult,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val items = remember(state.curriculum.translations) { state.curriculum.translations.shuffled().take(4) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var typedFallback by remember(index) { mutableStateOf("") }
    var result by remember(index) { mutableStateOf<SpeechComparisonResult?>(null) }
    var finished by remember { mutableStateOf(false) }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onStartSpeech("en-IN")
    }

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result) {
            val comp = onRecordSpeaking(items[index].english, speechState.text)
            result = comp
            if (comp.category == SpeechFeedbackCategory.UNDERSTOOD || comp.category == SpeechFeedbackCategory.PARTIAL) {
                score++
            }
            onClearSpeech()
        }
    }

    if (items.isEmpty()) return
    if (finished) {
        GameSummaryView("Speak and Win", score, items.size, onBack)
        return
    }
    val current = items[index]

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Challenge ${index + 1}/${items.size} • Speak out loud", style = MaterialTheme.typography.labelLarge)
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(current.english, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text(current.pron(state.prefs.language), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                ListenButton(onPlay = { onSpeak(current.english, false) }, onSlowPlay = { onSpeak(current.english, true) })
            }
        }
        Button(
            onClick = {
                if (speechState is SpeechState.Listening) {
                    onStopSpeech()
                } else {
                    val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (hasPerm) onStartSpeech("en-IN") else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Rounded.Mic, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (speechState is SpeechState.Listening) "Listening... Tap to Stop" else "Tap to Speak English")
        }
        if (speechState is SpeechState.Error) {
            Text(speechState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(
            value = typedFallback,
            onValueChange = { typedFallback = it },
            label = { Text("Or type the sentence here") },
            trailingIcon = {
                IconButton(onClick = {
                    if (typedFallback.isNotBlank()) {
                        val comp = onRecordSpeaking(current.english, typedFallback)
                        result = comp
                        if (comp.category == SpeechFeedbackCategory.UNDERSTOOD || comp.category == SpeechFeedbackCategory.PARTIAL) {
                            score++
                        }
                    }
                }) { Icon(Icons.Rounded.Check, contentDescription = "Check typed sentence") }
            },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        result?.let { r ->
            Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(r.category.label, style = MaterialTheme.typography.titleMedium)
                    Text("You said: \"${r.recognized}\"", style = MaterialTheme.typography.bodySmall)
                    Text(r.category.encouragement, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(
                onClick = {
                    if (index < items.lastIndex) index++
                    else { finished = true; onFinish(score, items.size) }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (index < items.lastIndex) "Next Sentence" else "Finish") }
        }
    }
}
