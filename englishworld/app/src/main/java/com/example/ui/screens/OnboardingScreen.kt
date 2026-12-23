package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.models.AppLanguage

@Composable
fun OnboardingScreen(
    onFinished: (AppLanguage, String, String, Int, String) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var selectedLang by remember { mutableStateOf(AppLanguage.TELUGU) }
    var selectedLevel by remember { mutableStateOf("I know no English") }
    var selectedGoal by remember { mutableStateOf("Daily conversations") }
    var selectedMinutes by remember { mutableIntStateOf(10) }
    var assessmentAnswer by remember { mutableStateOf<String?>(null) }

    val totalSteps = 7

    BackHandler(enabled = step > 0) { step-- }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top bar with Back + Progress
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (step > 0) {
                    IconButton(onClick = { step-- }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                LinearProgressIndicator(
                    progress = { (step + 1) / totalSteps.toFloat() },
                    modifier = Modifier
                        .weight(1f)
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "${step + 1}/$totalSteps",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(16.dp))

            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "onboarding_step"
            ) { current ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (current) {
                        0 -> WelcomeStep(name = name, onNameChange = { name = it })
                        1 -> LanguageStep(selected = selectedLang, onSelect = { selectedLang = it })
                        2 -> LevelStep(selected = selectedLevel, onSelect = { selectedLevel = it })
                        3 -> GoalStep(selected = selectedGoal, onSelect = { selectedGoal = it })
                        4 -> DailyTimeStep(selected = selectedMinutes, onSelect = { selectedMinutes = it })
                        5 -> AssessmentStep(
                            selectedAnswer = assessmentAnswer,
                            onSelect = { answer ->
                                assessmentAnswer = answer
                                if (answer == "How are you?" && selectedLevel == "I know no English") {
                                    selectedLevel = "I know some English words"
                                }
                            }
                        )
                        else -> PersonalizedPathStep(
                            name = name.ifBlank { "Friend" },
                            lang = selectedLang,
                            level = selectedLevel,
                            goal = selectedGoal,
                            minutes = selectedMinutes
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    if (step < totalSteps - 1) step++
                    else onFinished(selectedLang, selectedLevel, selectedGoal, selectedMinutes, name)
                },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(
                    if (step == totalSteps - 1) "Start Learning Free" else "Continue",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    if (step == totalSteps - 1) Icons.Rounded.RocketLaunch else Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null
                )
            }
            if (step == 0) {
                TextButton(
                    onClick = {
                        onFinished(selectedLang, selectedLevel, selectedGoal, selectedMinutes, name)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("onboarding_skip_button")
                ) {
                    Text("Skip setup & explore offline lessons")
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep(name: String, onNameChange: (String) -> Unit) {
    Image(
        painter = painterResource(R.drawable.img_milo_mascot),
        contentDescription = "Milo the EnglishWorld owl mascot",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(180.dp)
            .clip(RoundedCornerShape(36.dp))
    )
    Spacer(Modifier.height(20.dp))
    Text(
        "Welcome to EnglishWorld",
        style = MaterialTheme.typography.displayMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(8.dp))
    Text(
        "Think in Your Language.\nSpeak Confidently in English.",
        style = MaterialTheme.typography.titleMedium,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(16.dp))
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                "No account, no paid API, no ads. Works offline from your very first tap.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
    Spacer(Modifier.height(20.dp))
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text("What should Milo call you? (Optional)") },
        singleLine = true,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("onboarding_name_input")
    )
}

@Composable
private fun LanguageStep(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    Text(
        "Choose your explanation language",
        style = MaterialTheme.typography.headlineLarge,
        textAlign = TextAlign.Center
    )
    Spacer(Modifier.height(6.dp))
    Text(
        "You can change this anytime in Settings.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(24.dp))
    AppLanguage.entries.forEach { lang ->
        val isSel = lang == selected
        OptionCard(
            title = "${lang.nativeName}  (${lang.englishName})",
            subtitle = "${lang.sampleGreeting} Learn English with clear ${lang.englishName} meanings.",
            selected = isSel,
            icon = Icons.Rounded.Translate,
            onClick = { onSelect(lang) },
            testTag = "lang_option_${lang.code}"
        )
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun LevelStep(selected: String, onSelect: (String) -> Unit) {
    val levels = listOf(
        "I know no English" to "Start from ABC, greetings, and simple words.",
        "I know some English words" to "Build easy everyday sentences quickly.",
        "I can understand English but cannot speak" to "Focus on speaking practice & roleplay.",
        "I can speak but want to improve" to "Master grammar, interviews & fluency."
    )
    Text("Where are you today?", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(6.dp))
    Text("No pressure — mistakes help you learn!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(20.dp))
    levels.forEach { (title, sub) ->
        OptionCard(title, sub, selected == title, Icons.Rounded.Stairs, { onSelect(title) })
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun GoalStep(selected: String, onSelect: (String) -> Unit) {
    val goals = listOf(
        "Daily conversations" to "Talk with friends, neighbours & shops",
        "School or college" to "Read, write & answer in class",
        "Job interviews" to "Introduce yourself with confidence",
        "Office communication" to "Meetings, updates & polite emails",
        "Better pronunciation" to "Speak clearly with easy sound drills",
        "General fluency" to "Think & speak naturally in English"
    )
    Text("What is your main goal?", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(18.dp))
    goals.forEach { (title, sub) ->
        OptionCard(title, sub, selected == title, Icons.Rounded.Flag, { onSelect(title) })
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun DailyTimeStep(selected: Int, onSelect: (Int) -> Unit) {
    val times = listOf(
        5 to "Gentle start — 5 minutes a day",
        10 to "Balanced habit — 10 minutes a day",
        15 to "Fast progress — 15 minutes a day",
        20 to "Deep practice — 20 minutes a day"
    )
    Text("Pick your daily rhythm", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(6.dp))
    Text("Even 5 minutes builds real confidence.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(20.dp))
    times.forEach { (mins, desc) ->
        OptionCard("$mins minutes / day", desc, selected == mins, Icons.Rounded.Schedule, { onSelect(mins) })
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun AssessmentStep(selectedAnswer: String?, onSelect: (String) -> Unit) {
    Text("Quick warm-up check", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    Text(
        "Which English sentence politely asks how someone is doing?",
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(20.dp))
    listOf("How are you?", "Where you going?", "Name what your?").forEach { opt ->
        OptionCard(opt, "", selectedAnswer == opt, Icons.Rounded.Quiz, { onSelect(opt) })
        Spacer(Modifier.height(10.dp))
    }
    if (selectedAnswer != null) {
        Spacer(Modifier.height(12.dp))
        Surface(
            color = if (selectedAnswer == "How are you?") MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (selectedAnswer == "How are you?") "Nice! \"How are you?\" is warm and natural."
                else "No worries! The natural polite phrase is \"How are you?\" — we'll practise this together.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun PersonalizedPathStep(
    name: String,
    lang: AppLanguage,
    level: String,
    goal: String,
    minutes: Int
) {
    Image(
        painter = painterResource(R.drawable.img_home_hero),
        contentDescription = "EnglishWorld adventure island",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(24.dp))
    )
    Spacer(Modifier.height(20.dp))
    Text("Ready, $name!", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(6.dp))
    Text("Your personal offline path starts at Welcome Village.", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(16.dp))
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PathRow("Language", "${lang.nativeName} (${lang.englishName})")
            PathRow("Starting Level", level)
            PathRow("Focus Goal", goal)
            PathRow("Daily Goal", "$minutes min / day")
            PathRow("Privacy", "100% local & offline-ready")
        }
    }
}

@Composable
private fun PathRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun OptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
