package com.example

import android.app.Application
import com.example.core.audio.AudioManager
import com.example.core.conversation.ConversationEngine
import com.example.core.conversation.RuleBasedConversationEngine
import com.example.core.speech.SpeechInputManager
import com.example.data.content.ContentRepository
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.repository.LearningRepository

class EnglishWorldApp : Application() {
    lateinit var database: AppDatabase
        private set
    lateinit var preferencesRepository: PreferencesRepository
        private set
    lateinit var contentRepository: ContentRepository
        private set
    lateinit var learningRepository: LearningRepository
        private set
    lateinit var audioManager: AudioManager
        private set
    lateinit var speechInputManager: SpeechInputManager
        private set
    lateinit var conversationEngine: ConversationEngine
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        preferencesRepository = PreferencesRepository(this)
        contentRepository = ContentRepository(this)
        learningRepository = LearningRepository(database, preferencesRepository)
        audioManager = AudioManager(this)
        speechInputManager = SpeechInputManager(this)
        conversationEngine = RuleBasedConversationEngine()
    }
}
