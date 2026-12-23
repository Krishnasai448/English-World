package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.content.ContentRepository
import com.example.domain.models.AppLanguage
import com.example.domain.models.TranslationMatchResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ContentLoadingRobolectricTest {

    @Test
    fun `bundled offline curriculum loads all packs cleanly`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ContentRepository(context)
        val curriculum = repo.loadCurriculum()

        assertEquals(26, curriculum.alphabet.size)
        assertEquals(12, curriculum.destinations.size)
        assertTrue(curriculum.vocabulary.size >= 90)
        assertTrue(curriculum.translations.size >= 16)
        assertTrue(curriculum.grammar.size >= 16)
        assertEquals(15, curriculum.roleplays.size)
        assertEquals(4, curriculum.stories.size)
        assertTrue(curriculum.pronunciationDrills.size >= 7)
    }

    @Test
    fun `telugu tamil and hindi core example matches curated natural english`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ContentRepository(context)
        val curriculum = repo.loadCurriculum()

        val teRes = repo.matchTranslation("నాకు ఇంగ్లీష్ మాట్లాడటం నేర్చుకోవాలి.", AppLanguage.TELUGU, curriculum)
        assertTrue(teRes is TranslationMatchResult.ExactOrCurated)
        assertEquals("I want to learn to speak English.", (teRes as TranslationMatchResult.ExactOrCurated).entry.english)

        val taRes = repo.matchTranslation("எனக்கு ஆங்கிலம் பேச கற்றுக்கொள்ள வேண்டும்.", AppLanguage.TAMIL, curriculum)
        assertTrue(taRes is TranslationMatchResult.ExactOrCurated)

        val hiRes = repo.matchTranslation("मुझे अंग्रेज़ी बोलना सीखना है।", AppLanguage.HINDI, curriculum)
        assertTrue(hiRes is TranslationMatchResult.ExactOrCurated)

        val enRes = repo.matchTranslation("I want to learn to speak English.", AppLanguage.ENGLISH, curriculum)
        assertTrue(enRes is TranslationMatchResult.ExactOrCurated)
        assertEquals("I want to learn to speak English.", (enRes as TranslationMatchResult.ExactOrCurated).entry.regionalSentence(AppLanguage.ENGLISH))
    }

    @Test
    fun `unknown query returns transparent partial suggestions instead of inventing translation`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = ContentRepository(context)
        val curriculum = repo.loadCurriculum()

        val res = repo.matchTranslation("zzzzqwertynonexistent", AppLanguage.TELUGU, curriculum)
        assertTrue(res is TranslationMatchResult.PartialSuggestions)
    }
}
