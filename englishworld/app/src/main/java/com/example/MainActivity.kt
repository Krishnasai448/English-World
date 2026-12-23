package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.models.ThemeMode
import com.example.ui.MainViewModel
import com.example.ui.screens.GamesHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSubScreen
import com.example.ui.screens.SpeakHubScreen
import com.example.ui.screens.SpeakSubScreen
import com.example.ui.theme.EnglishWorldTheme

enum class BottomTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Rounded.Home, Icons.Outlined.Home),
    LEARN("Learn", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    GAMES("Games", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports),
    SPEAK("Speak", Icons.Rounded.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    PROFILE("Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModel.Factory(application as EnglishWorldApp)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val coachResult by viewModel.coachResult.collectAsStateWithLifecycle()
            val audioStatus by viewModel.audioStatus.collectAsStateWithLifecycle()
            val speechState by viewModel.speechState.collectAsStateWithLifecycle()
            val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

            val darkTheme = when (state.prefs.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            EnglishWorldTheme(
                darkTheme = darkTheme,
                largeText = state.prefs.largeText,
                reducedMotion = state.prefs.reducedMotion
            ) {
                if (state.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!state.prefs.onboardingCompleted) {
                    OnboardingScreen(
                        onFinished = { lang, level, goal, mins, name ->
                            viewModel.completeOnboarding(lang, level, goal, mins, name)
                        }
                    )
                } else {
                    val snackbarHostState = remember { SnackbarHostState() }
                    LaunchedEffect(toastMessage) {
                        toastMessage?.let {
                            snackbarHostState.showSnackbar(it)
                            viewModel.clearToast()
                        }
                    }

                    var selectedTab by remember { mutableStateOf(BottomTab.HOME) }
                    var learnInitialTab by remember { mutableIntStateOf(0) }
                    var speakInitialSub by remember { mutableStateOf(SpeakSubScreen.HUB) }
                    var profileInitialSub by remember { mutableStateOf(ProfileSubScreen.HUB) }

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        bottomBar = {
                            NavigationBar(
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                BottomTab.entries.forEach { tab ->
                                    val selected = selectedTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            if (tab == BottomTab.SPEAK) speakInitialSub = SpeakSubScreen.HUB
                                            if (tab == BottomTab.PROFILE) profileInitialSub = ProfileSubScreen.HUB
                                            selectedTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (selectedTab) {
                                BottomTab.HOME -> HomeScreen(
                                    state = state,
                                    onNavigateLearn = { learnInitialTab = 2; selectedTab = BottomTab.LEARN },
                                    onNavigateSpeak = { speakInitialSub = SpeakSubScreen.HUB; selectedTab = BottomTab.SPEAK },
                                    onNavigateGames = { selectedTab = BottomTab.GAMES },
                                    onOpenCoach = { speakInitialSub = SpeakSubScreen.COACH; selectedTab = BottomTab.SPEAK },
                                    onOpenMap = { learnInitialTab = 0; selectedTab = BottomTab.LEARN },
                                    onOpenMissions = { profileInitialSub = ProfileSubScreen.MISSIONS; selectedTab = BottomTab.PROFILE },
                                    onOpenRevision = { profileInitialSub = ProfileSubScreen.REVISION; selectedTab = BottomTab.PROFILE },
                                    onSpeakWord = { viewModel.speakEnglish(it, false) }
                                )
                                BottomTab.LEARN -> LearnScreen(
                                    state = state,
                                    initialTab = learnInitialTab,
                                    onSpeak = { txt, slow -> viewModel.speakEnglish(txt, slow) },
                                    onVocabStudied = { viewModel.markVocabStudied(it, true) },
                                    onToggleSaveWord = { viewModel.toggleSaveWord(it) },
                                    onGrammarAnswer = { g, sel, ok -> viewModel.recordGrammar(g, sel, ok) },
                                    onCompleteDestination = { viewModel.completeDestinationLesson(it, 100) },
                                    onOpenRevision = { profileInitialSub = ProfileSubScreen.REVISION; selectedTab = BottomTab.PROFILE }
                                )
                                BottomTab.GAMES -> GamesHubScreen(
                                    state = state,
                                    speechState = speechState,
                                    onSpeak = { txt, slow -> viewModel.speakEnglish(txt, slow) },
                                    onStartSpeech = { viewModel.startSpeech(it) },
                                    onStopSpeech = { viewModel.stopSpeech() },
                                    onClearSpeech = { viewModel.clearSpeech() },
                                    onRecordSpeaking = { t, r -> viewModel.recordSpeaking(t, r) },
                                    onGrammarAnswer = { g, sel, ok -> viewModel.recordGrammar(g, sel, ok) },
                                    onCompleteGame = { type, sc, tot -> viewModel.completeGame(type, sc, tot) }
                                )
                                BottomTab.SPEAK -> SpeakHubScreen(
                                    state = state,
                                    initialSubScreen = speakInitialSub,
                                    coachResult = coachResult,
                                    speechState = speechState,
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onTranslate = { q, l -> viewModel.translateRegional(q, l) },
                                    onSelectCoachEntry = { viewModel.selectCoachEntry(it) },
                                    onSaveTranslation = { e, l -> viewModel.saveTranslation(e, l) },
                                    onSpeak = { txt, slow -> viewModel.speakEnglish(txt, slow) },
                                    onStartSpeech = { viewModel.startSpeech(it) },
                                    onStopSpeech = { viewModel.stopSpeech() },
                                    onClearSpeech = { viewModel.clearSpeech() },
                                    onRecordSpeaking = { t, r -> viewModel.recordSpeaking(t, r) },
                                    onEvaluateRoleplay = { input, step -> viewModel.evaluateRoleplay(input, step) },
                                    onCompleteRoleplay = { viewModel.completeRoleplay(it) }
                                )
                                BottomTab.PROFILE -> ProfileScreen(
                                    state = state,
                                    audioStatus = audioStatus,
                                    initialSubScreen = profileInitialSub,
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onNameChange = { viewModel.setDisplayName(it) },
                                    onDailyMinutesChange = { viewModel.setDailyMinutes(it) },
                                    onThemeModeChange = { viewModel.setThemeMode(it) },
                                    onLargeTextChange = { viewModel.setLargeText(it) },
                                    onReducedMotionChange = { viewModel.setReducedMotion(it) },
                                    onSimpleModeChange = { viewModel.setSimpleMode(it) },
                                    onMuteChange = { viewModel.setSoundMuted(it) },
                                    onSpeechRateChange = { viewModel.setSpeechRate(it) },
                                    onOpenVoiceInstaller = { viewModel.openVoicePackInstaller() },
                                    onSpeak = { viewModel.speakEnglish(it, false) },
                                    onDeleteSavedSentence = { viewModel.deleteSavedSentence(it) },
                                    onResolveMistake = { viewModel.resolveMistake(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            (application as EnglishWorldApp).audioManager.shutdown()
        }
    }
}
