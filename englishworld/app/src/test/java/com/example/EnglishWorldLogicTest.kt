package com.example

import com.example.core.conversation.RuleBasedConversationEngine
import com.example.core.speech.SpeechInputManager
import com.example.domain.models.RoleplayOption
import com.example.domain.models.RoleplayStep
import com.example.domain.models.SpeechFeedbackCategory
import com.example.domain.models.StaticCatalogs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EnglishWorldLogicTest {

    @Test
    fun `speech comparison recognizes full match accurately`() {
        val result = SpeechInputManager.compareSentence(
            expected = "I want to learn English.",
            recognized = "i want to learn english"
        )
        assertEquals(SpeechFeedbackCategory.UNDERSTOOD, result.category)
        assertTrue(result.wordDiffs.all { it.matched })
    }

    @Test
    fun `speech comparison flags partial match without fake percentages`() {
        val result = SpeechInputManager.compareSentence(
            expected = "I want to learn to speak English",
            recognized = "I want learn English"
        )
        assertEquals(SpeechFeedbackCategory.PARTIAL, result.category)
        assertTrue(result.wordDiffs.any { !it.matched })
    }

    @Test
    fun `speech comparison handles empty input gracefully`() {
        val result = SpeechInputManager.compareSentence("Hello friend", "")
        assertEquals(SpeechFeedbackCategory.TRY_AGAIN, result.category)
    }

    @Test
    fun `rule-based conversation engine matches supported reply and gives honest fallback`() {
        val engine = RuleBasedConversationEngine()
        val step = RoleplayStep(
            speaker = "Shopkeeper",
            line = "How can I help you?",
            hintTe = "",
            hintTa = "",
            hintHi = "",
            options = listOf(
                RoleplayOption("I want to buy a blue shirt.", "Great choice!", true, "Polite and clear!")
            )
        )
        val matched = engine.evaluateResponse("I want to buy a blue shirt", step)
        assertTrue(matched.isSupportedMatch)
        assertTrue(matched.isStrongResponse)

        val unknown = engine.evaluateResponse("xyz quantum spaceship", step)
        assertFalse(unknown.isSupportedMatch)
    }

    @Test
    fun `level calculation scales cleanly with xp`() {
        assertEquals(1, StaticCatalogs.levelFromXp(0))
        assertEquals(1, StaticCatalogs.levelFromXp(99))
        assertEquals(2, StaticCatalogs.levelFromXp(100))
        assertEquals(8, StaticCatalogs.levelFromXp(750))
        assertEquals(50, StaticCatalogs.xpIntoLevel(250))
    }
}
