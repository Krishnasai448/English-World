package com.example.data.content

import android.content.Context
import com.example.domain.models.AlphabetItem
import com.example.domain.models.AppLanguage
import com.example.domain.models.DestinationItem
import com.example.domain.models.GrammarItem
import com.example.domain.models.PronunciationDrill
import com.example.domain.models.PronunciationItem
import com.example.domain.models.RoleplayOption
import com.example.domain.models.RoleplayScenario
import com.example.domain.models.RoleplayStep
import com.example.domain.models.StoryPanel
import com.example.domain.models.StorySequence
import com.example.domain.models.TranslationEntry
import com.example.domain.models.TranslationMatchResult
import com.example.domain.models.VocabItem
import com.example.domain.models.WordBreakdown
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class OfflineCurriculum(
    val alphabet: List<AlphabetItem> = emptyList(),
    val vocabulary: List<VocabItem> = emptyList(),
    val translations: List<TranslationEntry> = emptyList(),
    val grammar: List<GrammarItem> = emptyList(),
    val roleplays: List<RoleplayScenario> = emptyList(),
    val stories: List<StorySequence> = emptyList(),
    val destinations: List<DestinationItem> = emptyList(),
    val pronunciationDrills: List<PronunciationDrill> = emptyList()
)

class ContentRepository(private val context: Context) {

    @Volatile
    private var cached: OfflineCurriculum? = null

    suspend fun loadCurriculum(): OfflineCurriculum = cached ?: withContext(Dispatchers.IO) {
        val loaded = OfflineCurriculum(
            alphabet = parseAlphabet(readAsset("content/alphabet.json")),
            vocabulary = parseVocabulary(readAsset("content/vocabulary.json")),
            translations = parseTranslations(readAsset("content/translation_library.json")),
            grammar = parseGrammar(readAsset("content/grammar.json")),
            roleplays = parseRoleplays(readAsset("content/roleplays.json")),
            stories = parseStories(readAsset("content/stories.json")),
            destinations = parseDestinations(readAsset("content/destinations.json")),
            pronunciationDrills = parsePronunciation(readAsset("content/pronunciation_drills.json"))
        )
        cached = loaded
        loaded
    }

    fun matchTranslation(
        query: String,
        language: AppLanguage,
        curriculum: OfflineCurriculum
    ): TranslationMatchResult {
        val cleaned = normalizeText(query)
        if (cleaned.isEmpty()) {
            return TranslationMatchResult.PartialSuggestions("", curriculum.translations.take(4), emptyList())
        }

        // 1. Exact regional or English sentence match
        val exact = curriculum.translations.firstOrNull { entry ->
            normalizeText(entry.regionalSentence(language)) == cleaned ||
                normalizeText(entry.english) == cleaned ||
                normalizeText(entry.informalEnglish) == cleaned ||
                normalizeText(entry.formalEnglish) == cleaned
        }
        if (exact != null) {
            return TranslationMatchResult.ExactOrCurated(exact, isApproximate = false)
        }

        // 2. Score-based keyword & token overlap match (transparently flagged as approximate)
        val tokens = cleaned.split(" ").filter { it.length >= 2 }
        val scored = curriculum.translations.map { entry ->
            var score = 0
            val regionalNorm = normalizeText(entry.regionalSentence(language))
            val englishNorm = normalizeText(entry.english)
            if (regionalNorm.contains(cleaned) || cleaned.contains(regionalNorm)) score += 6
            if (englishNorm.contains(cleaned) || cleaned.contains(englishNorm)) score += 6
            for (kw in entry.keywords) {
                val kwNorm = normalizeText(kw)
                if (cleaned.contains(kwNorm) || tokens.any { it.contains(kwNorm) || kwNorm.contains(it) }) {
                    score += 3
                }
            }
            for (t in tokens) {
                if (regionalNorm.contains(t) || englishNorm.contains(t)) score += 2
            }
            entry to score
        }.filter { it.second >= 3 }.sortedByDescending { it.second }

        if (scored.isNotEmpty() && scored.first().second >= 5) {
            return TranslationMatchResult.ExactOrCurated(scored.first().first, isApproximate = true)
        }

        // 3. Honest fallback with matching vocabulary & closest phrases — never hallucinate a translation!
        val vocabMatches = curriculum.vocabulary.filter { v ->
            val m = normalizeText(v.meaning(language))
            val w = normalizeText(v.word)
            tokens.any { t -> m.contains(t) || w.contains(t) } || cleaned.contains(w) || cleaned.contains(m)
        }.take(6)

        val closePhrases = scored.map { it.first }.ifEmpty { curriculum.translations.take(3) }.take(3)
        return TranslationMatchResult.PartialSuggestions(
            query = query.trim(),
            suggestions = closePhrases,
            matchedVocab = vocabMatches
        )
    }

    private fun normalizeText(input: String): String =
        input.lowercase()
            .replace(Regex("[.,!?।\"'’“”()\\-–—:/]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun readAsset(path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }

    private fun parseAlphabet(raw: String): List<AlphabetItem> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            AlphabetItem(
                letter = o.getString("letter"),
                lower = o.getString("lower"),
                sound = o.getString("sound"),
                word = o.getString("word"),
                wordTe = o.getString("wordTe"),
                wordTa = o.getString("wordTa"),
                wordHi = o.getString("wordHi"),
                pronTe = o.getString("pronTe"),
                pronTa = o.getString("pronTa"),
                pronHi = o.getString("pronHi"),
                sample = o.getString("sample"),
                sampleTe = o.getString("sampleTe"),
                sampleTa = o.getString("sampleTa"),
                sampleHi = o.getString("sampleHi")
            )
        }
    }

    private fun parseVocabulary(raw: String): List<VocabItem> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            VocabItem(
                id = o.getString("id"),
                word = o.getString("word"),
                category = o.getString("category"),
                level = o.getString("level"),
                icon = o.getString("icon"),
                te = o.getString("te"),
                ta = o.getString("ta"),
                hi = o.getString("hi"),
                pronTe = o.getString("pronTe"),
                pronTa = o.getString("pronTa"),
                pronHi = o.getString("pronHi"),
                example = o.getString("example"),
                usageTe = o.getString("usageTe"),
                usageTa = o.getString("usageTa"),
                usageHi = o.getString("usageHi")
            )
        }
    }

    private fun parseTranslations(raw: String): List<TranslationEntry> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val wordsArr = o.getJSONArray("words")
            val words = List(wordsArr.length()) { wi ->
                val wo = wordsArr.getJSONObject(wi)
                WordBreakdown(
                    en = wo.getString("en"),
                    te = wo.getString("te"),
                    ta = wo.getString("ta"),
                    hi = wo.getString("hi")
                )
            }
            TranslationEntry(
                id = o.getString("id"),
                category = o.getString("category"),
                level = o.getString("level"),
                english = o.getString("english"),
                directLiteral = o.getString("directLiteral"),
                formalEnglish = o.getString("formalEnglish"),
                informalEnglish = o.getString("informalEnglish"),
                inputTe = o.getString("inputTe"),
                inputTa = o.getString("inputTa"),
                inputHi = o.getString("inputHi"),
                pronTe = o.getString("pronTe"),
                pronTa = o.getString("pronTa"),
                pronHi = o.getString("pronHi"),
                usageTe = o.getString("usageTe"),
                usageTa = o.getString("usageTa"),
                usageHi = o.getString("usageHi"),
                grammarTe = o.getString("grammarTe"),
                grammarTa = o.getString("grammarTa"),
                grammarHi = o.getString("grammarHi"),
                words = words,
                similar = o.getJSONArray("similar").toStringList(),
                keywords = o.getJSONArray("keywords").toStringList()
            )
        }
    }

    private fun parseGrammar(raw: String): List<GrammarItem> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            GrammarItem(
                id = o.getString("id"),
                topic = o.getString("topic"),
                level = o.getString("level"),
                wrong = o.getString("wrong"),
                correct = o.getString("correct"),
                options = o.getJSONArray("options").toStringList(),
                rule = o.getString("rule"),
                expTe = o.getString("expTe"),
                expTa = o.getString("expTa"),
                expHi = o.getString("expHi")
            )
        }
    }

    private fun parseRoleplays(raw: String): List<RoleplayScenario> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val stepsArr = o.getJSONArray("steps")
            val steps = List(stepsArr.length()) { si ->
                val so = stepsArr.getJSONObject(si)
                val optsArr = so.getJSONArray("options")
                val opts = List(optsArr.length()) { oi ->
                    val oo = optsArr.getJSONObject(oi)
                    RoleplayOption(
                        text = oo.getString("text"),
                        reply = oo.getString("reply"),
                        isBest = oo.getBoolean("isBest"),
                        tip = oo.getString("tip")
                    )
                }
                RoleplayStep(
                    speaker = so.getString("speaker"),
                    line = so.getString("line"),
                    hintTe = so.getString("hintTe"),
                    hintTa = so.getString("hintTa"),
                    hintHi = so.getString("hintHi"),
                    options = opts
                )
            }
            RoleplayScenario(
                id = o.getString("id"),
                title = o.getString("title"),
                setting = o.getString("setting"),
                role = o.getString("role"),
                partner = o.getString("partner"),
                level = o.getString("level"),
                icon = o.getString("icon"),
                steps = steps
            )
        }
    }

    private fun parseStories(raw: String): List<StorySequence> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val pArr = o.getJSONArray("panels")
            val panels = List(pArr.length()) { pi ->
                val po = pArr.getJSONObject(pi)
                StoryPanel(
                    order = po.getInt("order"),
                    icon = po.getString("icon"),
                    label = po.getString("label"),
                    sentence = po.getString("sentence")
                )
            }
            StorySequence(
                id = o.getString("id"),
                title = o.getString("title"),
                panels = panels
            )
        }
    }

    private fun parseDestinations(raw: String): List<DestinationItem> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            DestinationItem(
                id = o.getString("id"),
                order = o.getInt("order"),
                title = o.getString("title"),
                subtitle = o.getString("subtitle"),
                cefr = o.getString("cefr"),
                requiredXp = o.getInt("requiredXp"),
                category = o.getString("category"),
                icon = o.getString("icon"),
                mapX = o.getDouble("mapX").toFloat(),
                mapY = o.getDouble("mapY").toFloat(),
                descTe = o.getString("descTe"),
                descTa = o.getString("descTa"),
                descHi = o.getString("descHi")
            )
        }
    }

    private fun parsePronunciation(raw: String): List<PronunciationDrill> {
        val arr = JSONArray(raw)
        return List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val itemsArr = o.getJSONArray("items")
            val items = List(itemsArr.length()) { ii ->
                val io: JSONObject = itemsArr.getJSONObject(ii)
                PronunciationItem(
                    word = io.getString("word"),
                    contrast = io.getString("contrast"),
                    sentence = io.getString("sentence")
                )
            }
            PronunciationDrill(
                id = o.getString("id"),
                title = o.getString("title"),
                pair = o.getString("pair"),
                tipTe = o.getString("tipTe"),
                tipTa = o.getString("tipTa"),
                tipHi = o.getString("tipHi"),
                items = items
            )
        }
    }

    private fun JSONArray.toStringList(): List<String> = List(length()) { getString(it) }
}
