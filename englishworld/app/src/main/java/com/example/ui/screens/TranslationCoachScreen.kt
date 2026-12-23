package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.core.speech.SpeechState
import com.example.domain.models.AppLanguage
import com.example.domain.models.SpeechComparisonResult
import com.example.domain.models.TranslationEntry
import com.example.domain.models.TranslationMatchResult
import com.example.ui.AppUiState
import com.example.ui.components.ListenButton
import com.example.ui.components.ScreenTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslationCoachScreen(
    state: AppUiState,
    coachResult: TranslationMatchResult?,
    speechState: SpeechState,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onTranslate: (String, AppLanguage) -> Unit,
    onSelectEntry: (TranslationEntry) -> Unit,
    onSaveTranslation: (TranslationEntry, AppLanguage) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onRecordSpeaking: (String, String) -> SpeechComparisonResult
) {
    val context = LocalContext.current
    val lang = state.prefs.language
    var inputText by remember { mutableStateOf("") }
    var isEnglishPracticeMic by remember { mutableStateOf(false) }
    var speakingComparison by remember { mutableStateOf<SpeechComparisonResult?>(null) }

    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            onStartSpeech(if (isEnglishPracticeMic) "en-IN" else lang.speechLocaleTag)
        }
    }

    LaunchedEffect(speechState) {
        if (speechState is SpeechState.Result) {
            if (isEnglishPracticeMic && coachResult is TranslationMatchResult.ExactOrCurated) {
                speakingComparison = onRecordSpeaking(coachResult.entry.english, speechState.text)
            } else {
                inputText = speechState.text
                onTranslate(speechState.text, lang)
            }
            onClearSpeech()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = "My Language to English",
            subtitle = "Curated offline coach • No paid AI required",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Language Toggle Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(AppLanguage.entries, key = { it.code }) { option ->
                    FilterChip(
                        selected = option == lang,
                        onClick = { onLanguageChange(option) },
                        label = { Text(option.nativeName) },
                        modifier = Modifier.testTag("coach_lang_${option.code}")
                    )
                }
            }

            // Input & Voice Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Type or edit in ${lang.nativeName} (or English)") },
                        placeholder = { Text(state.curriculum.translations.firstOrNull()?.regionalSentence(lang) ?: "") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("coach_input_field")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = {
                                if (speechState is SpeechState.Listening) {
                                    onStopSpeech()
                                } else {
                                    isEnglishPracticeMic = false
                                    val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                                    if (ok) onStartSpeech(lang.speechLocaleTag)
                                    else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("coach_mic_button")
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (speechState is SpeechState.Listening && !isEnglishPracticeMic) "Stop" else "Speak ${lang.englishName}")
                        }
                        Button(
                            onClick = {
                                speakingComparison = null
                                onTranslate(inputText, lang)
                            },
                            enabled = inputText.isNotBlank(),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("coach_translate_button")
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Learn English")
                        }
                    }

                    if (speechState is SpeechState.Error) {
                        Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(12.dp)) {
                            Text(
                                speechState.message,
                                modifier = Modifier.padding(10.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Quick Sample Thoughts
            Text("Tap a common thought to try:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.curriculum.translations.take(8), key = { it.id }) { sample ->
                    AssistChip(
                        onClick = {
                            inputText = sample.regionalSentence(lang)
                            speakingComparison = null
                            onSelectEntry(sample)
                        },
                        label = { Text(sample.regionalSentence(lang), maxLines = 1) }
                    )
                }
            }

            // Results
            when (coachResult) {
                is TranslationMatchResult.ExactOrCurated -> {
                    val entry = coachResult.entry
                    TranslationDetailCard(
                        entry = entry,
                        lang = lang,
                        isApproximate = coachResult.isApproximate,
                        speakingComparison = speakingComparison,
                        onSpeak = onSpeak,
                        onSave = { onSaveTranslation(entry, lang) },
                        onPracticeSpeak = {
                            isEnglishPracticeMic = true
                            val ok = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (ok) onStartSpeech("en-IN")
                            else micLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        },
                        onSelectSimilar = { phrase ->
                            onSpeak(phrase, false)
                        }
                    )
                }
                is TranslationMatchResult.PartialSuggestions -> {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                if (coachResult.query.isBlank()) "Pick a sentence above to see full breakdown"
                                else "Not in offline library yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (coachResult.query.isNotBlank()) {
                                Text(
                                    "We do not invent unverified translations. Here are the closest curated phrases and words matching your thought:",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            if (coachResult.matchedVocab.isNotEmpty()) {
                                Text("Helpful words found:", style = MaterialTheme.typography.labelLarge)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    coachResult.matchedVocab.forEach { v ->
                                        AssistChip(
                                            onClick = { onSpeak(v.word, false) },
                                            label = { Text("${v.word} = ${v.meaning(lang)}") }
                                        )
                                    }
                                }
                            }
                            Text("Closest natural sentences:", style = MaterialTheme.typography.labelLarge)
                            coachResult.suggestions.forEach { s ->
                                OutlinedButton(
                                    onClick = {
                                        inputText = s.regionalSentence(lang)
                                        onSelectEntry(s)
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(s.english, style = MaterialTheme.typography.titleSmall)
                                        Text(s.regionalSentence(lang), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
                null -> Unit
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TranslationDetailCard(
    entry: TranslationEntry,
    lang: AppLanguage,
    isApproximate: Boolean,
    speakingComparison: SpeechComparisonResult?,
    onSpeak: (String, Boolean) -> Unit,
    onSave: () -> Unit,
    onPracticeSpeak: () -> Unit,
    onSelectSimilar: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().testTag("coach_result_card")
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isApproximate) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        if (isApproximate) "Closest Curated Match" else "Verified Natural English",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onSave, modifier = Modifier.testTag("coach_save_button")) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save to revision list", tint = MaterialTheme.colorScheme.primary)
                }
            }

            // Natural English hero
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    entry.english,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                ListenButton(
                    onPlay = { onSpeak(entry.english, false) },
                    onSlowPlay = { onSpeak(entry.english, true) }
                )
            }

            Text("${lang.nativeName} Meaning: ${entry.regionalSentence(lang)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Surface(color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Pronunciation in ${lang.nativeName} script:", style = MaterialTheme.typography.labelSmall)
                    Text(entry.pron(lang), style = MaterialTheme.typography.titleMedium)
                }
            }

            // Tone comparison
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Ways to say it:", style = MaterialTheme.typography.labelLarge)
                Text("• Formal: ${entry.formalEnglish}", style = MaterialTheme.typography.bodySmall)
                Text("• Informal: ${entry.informalEnglish}", style = MaterialTheme.typography.bodySmall)
                Text("• Literal (avoid): ${entry.directLiteral}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Word-by-word breakdown table
            Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Word-by-Word Breakdown", style = MaterialTheme.typography.labelLarge)
                    entry.words.forEach { w ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(w.en, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Text(w.meaning(lang), style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }

            // Grammar & Usage
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Simple Grammar Tip", style = MaterialTheme.typography.labelLarge)
                Text(entry.grammar(lang), style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(4.dp))
                Text("When to Use", style = MaterialTheme.typography.labelLarge)
                Text(entry.usage(lang), style = MaterialTheme.typography.bodySmall)
            }

            // Speaking practice CTA
            Button(
                onClick = onPracticeSpeak,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Practise Speaking This Sentence")
            }

            speakingComparison?.let { comp ->
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(comp.category.label, style = MaterialTheme.typography.titleSmall)
                        Text("Recognised: \"${comp.recognized}\"", style = MaterialTheme.typography.bodySmall)
                        Text(comp.category.encouragement, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Similar examples
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Similar Examples (tap to listen)", style = MaterialTheme.typography.labelLarge)
                entry.similar.forEach { sim ->
                    Surface(
                        onClick = { onSelectSimilar(sim) },
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(sim, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Listen", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}
