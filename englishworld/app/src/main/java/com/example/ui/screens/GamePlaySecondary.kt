package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.AppUiState
import com.example.ui.components.ListenButton
import com.example.ui.components.iconForKey
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentenceBuilderGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    val entries = remember(state.curriculum.translations) { state.curriculum.translations.shuffled().take(4) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    if (entries.isEmpty()) return
    if (finished) {
        GameSummaryView("Sentence Builder", score, entries.size, onBack)
        return
    }
    val current = entries[index]
    val targetWords = remember(index) { current.english.split(" ") }
    var bank by remember(index) { mutableStateOf(targetWords.shuffled()) }
    var chosen by remember(index) { mutableStateOf(listOf<String>()) }
    var checked by remember(index) { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Round ${index + 1}/${entries.size} • Build the English sentence", style = MaterialTheme.typography.labelLarge)
        Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text(current.regionalSentence(lang), style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text(current.grammar(lang), style = MaterialTheme.typography.bodySmall)
            }
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 72.dp)
        ) {
            FlowRow(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (chosen.isEmpty()) {
                    Text("Tap words below in the right order...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                chosen.forEachIndexed { ci, word ->
                    AssistChip(
                        onClick = {
                            if (checked == null) {
                                val nextChosen = chosen.toMutableList().apply { removeAt(ci) }
                                chosen = nextChosen
                                bank = bank + word
                            }
                        },
                        label = { Text(word) }
                    )
                }
            }
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            bank.forEachIndexed { bi, word ->
                ElevatedAssistChip(
                    onClick = {
                        if (checked == null) {
                            val nextBank = bank.toMutableList().apply { removeAt(bi) }
                            bank = nextBank
                            chosen = chosen + word
                        }
                    },
                    label = { Text(word) }
                )
            }
        }
        if (checked == null) {
            Button(
                onClick = {
                    val ok = chosen.joinToString(" ").equals(current.english, ignoreCase = true)
                    checked = ok
                    if (ok) score++
                    onSpeak(current.english, false)
                },
                enabled = chosen.size == targetWords.size,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Check Sentence") }
        } else {
            Surface(
                color = if (checked == true) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (checked == true) "Perfect order! \"${current.english}\""
                        else "Correct order: \"${current.english}\"",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    ListenButton(onPlay = { onSpeak(current.english, false) })
                }
            }
            Button(
                onClick = {
                    if (index < entries.lastIndex) index++
                    else { finished = true; onFinish(score, entries.size) }
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (index < entries.lastIndex) "Next Sentence" else "Finish") }
        }
    }
}

@Composable
fun MatchPairsGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    val items = remember(state.curriculum.vocabulary) { state.curriculum.vocabulary.shuffled().take(5) }
    val rightList = remember(items) { items.shuffled() }
    var selectedLeft by remember { mutableStateOf<String?>(null) }
    var matched by remember { mutableStateOf(setOf<String>()) }
    var mistakes by remember { mutableIntStateOf(0) }

    if (items.isEmpty()) return
    if (matched.size == items.size) {
        val score = (items.size - mistakes).coerceAtLeast(1)
        LaunchedEffect(Unit) { onFinish(score, items.size) }
        GameSummaryView("Match the Pairs", score, items.size, onBack)
        return
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tap an English word, then its ${lang.nativeName} meaning (${matched.size}/${items.size})", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items.forEach { item ->
                    val isMatched = matched.contains(item.id)
                    val isSelected = selectedLeft == item.id
                    Surface(
                        onClick = {
                            if (!isMatched) {
                                selectedLeft = item.id
                                onSpeak(item.word, false)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isMatched -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        modifier = Modifier.fillMaxWidth().height(58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(
                                item.word,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                rightList.forEach { item ->
                    val isMatched = matched.contains(item.id)
                    Surface(
                        onClick = {
                            val left = selectedLeft
                            if (!isMatched && left != null) {
                                if (left == item.id) {
                                    matched = matched + item.id
                                    selectedLeft = null
                                } else {
                                    mistakes++
                                    selectedLeft = null
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isMatched) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth().height(58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Text(item.meaning(lang), style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FastFiveGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    var untimedMode by remember { mutableStateOf(false) }
    val items = remember(state.curriculum.vocabulary) { state.curriculum.vocabulary.shuffled().take(5) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember(index, untimedMode) { mutableIntStateOf(15) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(index, untimedMode, finished) {
        if (!untimedMode && !finished) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            if (index < items.lastIndex) index++
            else { finished = true; onFinish(score, items.size) }
        }
    }

    if (items.isEmpty()) return
    if (finished) {
        GameSummaryView("Fast Five", score, items.size, onBack)
        return
    }
    val current = items[index]
    val options = remember(index) {
        (state.curriculum.vocabulary.filter { it.id != current.id }.shuffled().take(3) + current).shuffled()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(if (untimedMode) "Calm Mode • ${index + 1}/5" else "⏱ ${timeLeft}s • ${index + 1}/5", style = MaterialTheme.typography.titleMedium)
            FilterChip(selected = untimedMode, onClick = { untimedMode = !untimedMode }, label = { Text("Untimed") })
        }
        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(current.word, style = MaterialTheme.typography.displayMedium)
                ListenButton(onPlay = { onSpeak(current.word, false) })
            }
        }
        options.forEach { opt ->
            Button(
                onClick = {
                    if (opt.id == current.id) score++
                    if (index < items.lastIndex) index++
                    else { finished = true; onFinish(score, items.size) }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) { Text(opt.meaning(lang)) }
        }
    }
}

@Composable
fun MemoryMasterGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val lang = state.prefs.language
    data class CardItem(val uid: String, val pairId: String, val text: String, val isEnglish: Boolean)
    val base = remember(state.curriculum.vocabulary) { state.curriculum.vocabulary.shuffled().take(4) }
    val deck = remember(base) {
        base.flatMap {
            listOf(
                CardItem("${it.id}_en", it.id, it.word, true),
                CardItem("${it.id}_rg", it.id, it.meaning(lang), false)
            )
        }.shuffled()
    }
    var flipped by remember { mutableStateOf(listOf<CardItem>()) }
    var matchedIds by remember { mutableStateOf(setOf<String>()) }
    var moves by remember { mutableIntStateOf(0) }

    LaunchedEffect(flipped) {
        if (flipped.size == 2) {
            delay(650)
            if (flipped[0].pairId == flipped[1].pairId) {
                matchedIds = matchedIds + flipped[0].pairId
            }
            flipped = emptyList()
        }
    }

    if (matchedIds.size == base.size && base.isNotEmpty()) {
        val score = base.size
        LaunchedEffect(Unit) { onFinish(score, base.size) }
        GameSummaryView("Memory Master ($moves moves)", score, base.size, onBack)
        return
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Flip cards to match pairs (${matchedIds.size}/${base.size}) • Moves: $moves", style = MaterialTheme.typography.labelLarge)
        deck.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                row.forEach { card ->
                    val isMatched = matchedIds.contains(card.pairId)
                    val isUp = isMatched || flipped.any { it.uid == card.uid }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = when {
                            isMatched -> MaterialTheme.colorScheme.primaryContainer
                            isUp -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(92.dp)
                            .clickable(enabled = !isUp && flipped.size < 2) {
                                moves++
                                flipped = flipped + card
                                if (card.isEnglish) onSpeak(card.text, false)
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                            if (isUp) {
                                Text(card.text, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Rounded.HelpOutline, contentDescription = "Hidden card", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoryBuilderGame(
    state: AppUiState,
    onSpeak: (String, Boolean) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val story = remember(state.curriculum.stories) { state.curriculum.stories.randomOrNull() } ?: return
    var shuffled by remember(story.id) { mutableStateOf(story.panels.shuffled()) }
    var chosen by remember(story.id) { mutableStateOf(listOf<com.example.domain.models.StoryPanel>()) }
    var checked by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Story: ${story.title}", style = MaterialTheme.typography.headlineMedium)
        Text("Tap the scenes in order from first (1) to last (4):", style = MaterialTheme.typography.bodySmall)

        if (chosen.isNotEmpty()) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Your Story Order:", style = MaterialTheme.typography.labelLarge)
                    chosen.forEachIndexed { i, p ->
                        Text("${i + 1}. ${p.label}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        shuffled.forEach { panel ->
            Surface(
                onClick = {
                    if (!checked) {
                        chosen = chosen + panel
                        shuffled = shuffled.filter { it.order != panel.order }
                    }
                },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).background(MaterialTheme.colorScheme.tertiaryContainer, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        Icon(iconForKey(panel.icon), contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(panel.label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        if (chosen.size == story.panels.size && !checked) {
            Button(
                onClick = {
                    checked = true
                    val correct = chosen.zip(story.panels).count { (a, b) -> a.order == b.order }
                    val fullStory = story.panels.joinToString(" ") { it.sentence }
                    onSpeak(fullStory, false)
                    onFinish(correct, story.panels.size)
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Check & Hear Story") }
        }

        if (checked) {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Model Story:", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    story.panels.forEach { p ->
                        Text("${p.order}. ${p.sentence}", style = MaterialTheme.typography.bodyMedium)
                    }
                    ListenButton(onPlay = { onSpeak(story.panels.joinToString(" ") { it.sentence }, false) })
                }
            }
            Button(onClick = onBack, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Back to Games")
            }
        }
    }
}
