package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.conversation.CoachEvaluation
import com.example.core.speech.SpeechState
import com.example.domain.models.AppLanguage
import com.example.domain.models.RoleplayStep
import com.example.domain.models.SpeechComparisonResult
import com.example.domain.models.TranslationEntry
import com.example.domain.models.TranslationMatchResult
import com.example.ui.AppUiState
import com.example.ui.components.ScreenTopBar

enum class SpeakSubScreen { HUB, COACH, PRONUNCIATION, ROLEPLAY }

@Composable
fun SpeakHubScreen(
    state: AppUiState,
    initialSubScreen: SpeakSubScreen = SpeakSubScreen.HUB,
    coachResult: TranslationMatchResult?,
    speechState: SpeechState,
    onLanguageChange: (AppLanguage) -> Unit,
    onTranslate: (String, AppLanguage) -> Unit,
    onSelectCoachEntry: (TranslationEntry) -> Unit,
    onSaveTranslation: (TranslationEntry, AppLanguage) -> Unit,
    onSpeak: (String, Boolean) -> Unit,
    onStartSpeech: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onClearSpeech: () -> Unit,
    onRecordSpeaking: (String, String) -> SpeechComparisonResult,
    onEvaluateRoleplay: (String, RoleplayStep) -> CoachEvaluation,
    onCompleteRoleplay: (String) -> Unit
) {
    var current by remember(initialSubScreen) { mutableStateOf(initialSubScreen) }

    if (current != SpeakSubScreen.HUB) {
        BackHandler {
            onStopSpeech()
            onClearSpeech()
            current = SpeakSubScreen.HUB
        }
    }

    when (current) {
        SpeakSubScreen.COACH -> TranslationCoachScreen(
            state = state,
            coachResult = coachResult,
            speechState = speechState,
            onBack = { onStopSpeech(); onClearSpeech(); current = SpeakSubScreen.HUB },
            onLanguageChange = onLanguageChange,
            onTranslate = onTranslate,
            onSelectEntry = onSelectCoachEntry,
            onSaveTranslation = onSaveTranslation,
            onSpeak = onSpeak,
            onStartSpeech = onStartSpeech,
            onStopSpeech = onStopSpeech,
            onClearSpeech = onClearSpeech,
            onRecordSpeaking = onRecordSpeaking
        )
        SpeakSubScreen.PRONUNCIATION -> PronunciationLabScreen(
            state = state,
            speechState = speechState,
            onBack = { onStopSpeech(); onClearSpeech(); current = SpeakSubScreen.HUB },
            onSpeak = onSpeak,
            onStartSpeech = onStartSpeech,
            onStopSpeech = onStopSpeech,
            onClearSpeech = onClearSpeech,
            onRecordSpeaking = onRecordSpeaking
        )
        SpeakSubScreen.ROLEPLAY -> RoleplayScreen(
            state = state,
            speechState = speechState,
            onBack = { onStopSpeech(); onClearSpeech(); current = SpeakSubScreen.HUB },
            onSpeak = onSpeak,
            onStartSpeech = onStartSpeech,
            onStopSpeech = onStopSpeech,
            onClearSpeech = onClearSpeech,
            onEvaluate = onEvaluateRoleplay,
            onCompleteRoleplay = onCompleteRoleplay
        )
        SpeakSubScreen.HUB -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                ScreenTopBar(
                    title = "Speak English",
                    subtitle = "${state.totalSpeakingAttempts} speaking attempts saved locally"
                )
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Flagship Coach Hero Card
                    Surface(
                        onClick = { current = SpeakSubScreen.COACH },
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_coach_card")
                    ) {
                        Column(Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(56.dp).background(MaterialTheme.colorScheme.secondary, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Translate, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("CORE FEATURE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                    Text("My Language to English", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Speak or type in ${state.prefs.language.nativeName} (Telugu, Tamil, Hindi, or English). Get natural English, pronunciation guide, word breakdown, and grammar tip!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }

                    // Roleplay Hero Card with generated cafe illustration
                    Card(
                        onClick = { current = SpeakSubScreen.ROLEPLAY },
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_roleplay_card")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(164.dp)) {
                            Image(
                                painter = painterResource(R.drawable.img_roleplay_banner),
                                contentDescription = "Real-life cafe and market conversation scene",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xFF0A2E2B).copy(alpha = 0.9f))
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)
                            ) {
                                Text("15 SCENARIOS", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE4A3), fontWeight = FontWeight.Bold)
                                Text("Real-Life Roleplay", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                                Text(
                                    "Shopping, restaurant, bus, airport, hospital, office & job interviews",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    // Pronunciation Lab Card
                    Surface(
                        onClick = { current = SpeakSubScreen.PRONUNCIATION },
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_pronunciation_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(52.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = Color.White)
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Pronunciation Lab", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                Text(
                                    "Practise V/W, P/F, TH, R/L, S/SH, vowels & rhythm with friendly word-level checks.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                )
                            }
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }

                    // Honest privacy & free-first note
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                "Private & free-first: microphone audio is never uploaded to any EnglishWorld server. Typing fallback always works offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}
