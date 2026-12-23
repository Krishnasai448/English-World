package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.audio.AudioManager
import com.example.core.audio.AudioStatus
import com.example.core.conversation.CoachEvaluation
import com.example.core.conversation.ConversationEngine
import com.example.core.speech.SpeechInputManager
import com.example.core.speech.SpeechState
import com.example.data.content.ContentRepository
import com.example.data.content.OfflineCurriculum
import com.example.data.local.AchievementEntity
import com.example.data.local.DailyMissionProgressEntity
import com.example.data.local.GameResultEntity
import com.example.data.local.LessonProgressEntity
import com.example.data.local.MistakeEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SavedSentenceEntity
import com.example.data.local.SpeakingAttemptEntity
import com.example.data.local.UserPreferences
import com.example.data.local.VocabularyProgressEntity
import com.example.data.repository.LearningRepository
import com.example.domain.models.AppLanguage
import com.example.domain.models.GameType
import com.example.domain.models.GrammarItem
import com.example.domain.models.RoleplayStep
import com.example.domain.models.SpeechComparisonResult
import com.example.domain.models.ThemeMode
import com.example.domain.models.TranslationEntry
import com.example.domain.models.TranslationMatchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val isLoading: Boolean = true,
    val prefs: UserPreferences = UserPreferences(),
    val curriculum: OfflineCurriculum = OfflineCurriculum(),
    val totalXp: Int = 0,
    val lessons: List<LessonProgressEntity> = emptyList(),
    val gameResults: List<GameResultEntity> = emptyList(),
    val totalGames: Int = 0,
    val vocabProgress: List<VocabularyProgressEntity> = emptyList(),
    val savedSentences: List<SavedSentenceEntity> = emptyList(),
    val mistakes: List<MistakeEntity> = emptyList(),
    val speakingAttempts: List<SpeakingAttemptEntity> = emptyList(),
    val totalSpeakingAttempts: Int = 0,
    val achievements: List<AchievementEntity> = emptyList(),
    val todayMissions: List<DailyMissionProgressEntity> = emptyList(),
    val pendingSyncCount: Int = 0
)

class MainViewModel(
    private val prefsRepo: PreferencesRepository,
    private val contentRepo: ContentRepository,
    private val learningRepo: LearningRepository,
    val audioManager: AudioManager,
    val speechInputManager: SpeechInputManager,
    private val conversationEngine: ConversationEngine
) : ViewModel() {

    private val _curriculum = MutableStateFlow(OfflineCurriculum())
    private val _isLoading = MutableStateFlow(true)
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val audioStatus: StateFlow<AudioStatus> = audioManager.status
    val speechState: StateFlow<SpeechState> = speechInputManager.state

    private val _coachResult = MutableStateFlow<TranslationMatchResult?>(null)
    val coachResult: StateFlow<TranslationMatchResult?> = _coachResult.asStateFlow()

    private val coreFlow = combine(
        _isLoading,
        prefsRepo.preferences,
        _curriculum,
        learningRepo.totalXp,
        learningRepo.lessons
    ) { loading, prefs, curr, xp, lessons ->
        CoreSlice(loading, prefs, curr, xp, lessons)
    }

    private val progressFlow = combine(
        learningRepo.gameResults,
        learningRepo.totalGames,
        learningRepo.vocabProgress,
        learningRepo.savedSentences,
        learningRepo.mistakes
    ) { games, gCount, vocab, saved, mistakes ->
        ProgressSlice(games, gCount, vocab, saved, mistakes)
    }

    private val engagementFlow = combine(
        learningRepo.speakingAttempts,
        learningRepo.totalSpeakingAttempts,
        learningRepo.achievements,
        learningRepo.observeTodayMissions(),
        learningRepo.pendingSyncCount
    ) { speak, sCount, ach, missions, sync ->
        EngagementSlice(speak, sCount, ach, missions, sync)
    }

    val uiState: StateFlow<AppUiState> = combine(coreFlow, progressFlow, engagementFlow) { core, prog, eng ->
        AppUiState(
            isLoading = core.loading,
            prefs = core.prefs,
            curriculum = core.curriculum,
            totalXp = core.xp,
            lessons = core.lessons,
            gameResults = prog.games,
            totalGames = prog.totalGames,
            vocabProgress = prog.vocab,
            savedSentences = prog.saved,
            mistakes = prog.mistakes,
            speakingAttempts = eng.speaking,
            totalSpeakingAttempts = eng.totalSpeaking,
            achievements = eng.achievements,
            todayMissions = eng.missions,
            pendingSyncCount = eng.pendingSync
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppUiState())

    init {
        viewModelScope.launch {
            val loaded = contentRepo.loadCurriculum()
            _curriculum.value = loaded
            _isLoading.value = false
        }
        viewModelScope.launch {
            prefsRepo.preferences.collect { p ->
                audioManager.setMuted(p.soundMuted)
                audioManager.setSpeechRate(p.speechRate)
            }
        }
        viewModelScope.launch {
            combine(learningRepo.totalXp, learningRepo.vocabProgress) { xp, vp ->
                xp to vp.size
            }.collect { (xp, count) ->
                learningRepo.syncAchievementsForTotals(xp, count)
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // Onboarding & Preferences
    fun completeOnboarding(lang: AppLanguage, level: String, goal: String, minutes: Int, name: String) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(lang, level, goal, minutes, name)
            showToast("Welcome to EnglishWorld! Your offline path is ready.")
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch { prefsRepo.setLanguage(lang) }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch { prefsRepo.setDisplayName(name) }
    }

    fun setLevel(level: String) {
        viewModelScope.launch { prefsRepo.setLearningLevel(level) }
    }

    fun setGoal(goal: String) {
        viewModelScope.launch { prefsRepo.setLearningGoal(goal) }
    }

    fun setDailyMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepo.setDailyGoalMinutes(minutes) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setLargeText(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLargeText(enabled) }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setReducedMotion(enabled) }
    }

    fun setSimpleMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSimpleMode(enabled) }
    }

    fun setSoundMuted(muted: Boolean) {
        viewModelScope.launch { prefsRepo.setSoundMuted(muted) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { prefsRepo.setSpeechRate(rate) }
    }

    fun setReminderTime(time: String) {
        viewModelScope.launch { prefsRepo.setReminderTime(time) }
    }

    // Audio & Speech
    fun speakEnglish(text: String, slow: Boolean = false) {
        audioManager.speak(text, slow)
    }

    fun openVoicePackInstaller() {
        val opened = audioManager.openVoicePackInstaller()
        if (!opened) showToast("Open device Settings → Accessibility → Text-to-speech to install voice packs.")
    }

    fun startSpeech(localeTag: String) {
        speechInputManager.startListening(localeTag)
    }

    fun stopSpeech() {
        speechInputManager.stop()
    }

    fun clearSpeech() {
        speechInputManager.clearState()
    }

    // Regional Translation Coach
    fun translateRegional(query: String, language: AppLanguage) {
        val result = contentRepo.matchTranslation(query, language, _curriculum.value)
        _coachResult.value = result
        if (query.isNotBlank()) {
            viewModelScope.launch {
                val xp = learningRepo.recordTranslationCoachUsed(query.trim())
                if (xp > 0) showToast("+$xp XP for exploring a sentence!")
            }
        }
    }

    fun selectCoachEntry(entry: TranslationEntry) {
        _coachResult.value = TranslationMatchResult.ExactOrCurated(entry, isApproximate = false)
    }

    fun saveTranslation(entry: TranslationEntry, language: AppLanguage) {
        viewModelScope.launch {
            learningRepo.saveTranslationEntry(entry, language)
            showToast("Saved to your personal revision list!")
        }
    }

    fun deleteSavedSentence(id: String) {
        viewModelScope.launch { learningRepo.deleteSavedSentence(id) }
    }

    // Learning Actions
    fun markVocabStudied(wordId: String, correct: Boolean = true) {
        viewModelScope.launch {
            val xp = learningRepo.recordVocabularyStudied(wordId, correct)
            if (xp > 0) showToast("+$xp XP! Keep going!")
        }
    }

    fun toggleSaveWord(wordId: String) {
        viewModelScope.launch {
            learningRepo.toggleSaveWord(wordId)
        }
    }

    fun recordGrammar(item: GrammarItem, selected: String, isCorrect: Boolean) {
        viewModelScope.launch {
            val xp = learningRepo.recordGrammarAnswer(item, selected, isCorrect)
            if (isCorrect && xp > 0) showToast("+$xp XP! Grammar mastered!")
        }
    }

    fun recordSpeaking(target: String, recognized: String): SpeechComparisonResult {
        val comparison = SpeechInputManager.compareSentence(target, recognized)
        viewModelScope.launch {
            val xp = learningRepo.recordSpeakingAttempt(target, recognized, comparison.category.label)
            if (xp > 0) showToast("+$xp XP for speaking practice!")
        }
        return comparison
    }

    fun evaluateRoleplay(input: String, step: RoleplayStep): CoachEvaluation =
        conversationEngine.evaluateResponse(input, step)

    fun completeRoleplay(scenarioId: String) {
        viewModelScope.launch {
            val xp = learningRepo.recordRoleplayCompleted(scenarioId)
            if (xp > 0) showToast("Roleplay finished! +$xp XP")
        }
    }

    fun completeGame(gameType: GameType, score: Int, total: Int) {
        viewModelScope.launch {
            val xp = learningRepo.recordGameResult(gameType, score, total)
            if (xp > 0) showToast("${gameType.title} complete! +$xp XP")
        }
    }

    fun completeDestinationLesson(destinationId: String, score: Int) {
        viewModelScope.launch {
            val xp = learningRepo.markDestinationLessonComplete(destinationId, score)
            if (xp > 0) showToast("Destination cleared! +$xp XP")
        }
    }

    fun resolveMistake(id: String) {
        viewModelScope.launch {
            learningRepo.resolveMistake(id)
            showToast("Marked as reviewed!")
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechInputManager.stop()
    }

    private data class CoreSlice(
        val loading: Boolean,
        val prefs: UserPreferences,
        val curriculum: OfflineCurriculum,
        val xp: Int,
        val lessons: List<LessonProgressEntity>
    )

    private data class ProgressSlice(
        val games: List<GameResultEntity>,
        val totalGames: Int,
        val vocab: List<VocabularyProgressEntity>,
        val saved: List<SavedSentenceEntity>,
        val mistakes: List<MistakeEntity>
    )

    private data class EngagementSlice(
        val speaking: List<SpeakingAttemptEntity>,
        val totalSpeaking: Int,
        val achievements: List<AchievementEntity>,
        val missions: List<DailyMissionProgressEntity>,
        val pendingSync: Int
    )

    class Factory(private val app: com.example.EnglishWorldApp) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(
                prefsRepo = app.preferencesRepository,
                contentRepo = app.contentRepository,
                learningRepo = app.learningRepository,
                audioManager = app.audioManager,
                speechInputManager = app.speechInputManager,
                conversationEngine = app.conversationEngine
            ) as T
        }
    }
}
