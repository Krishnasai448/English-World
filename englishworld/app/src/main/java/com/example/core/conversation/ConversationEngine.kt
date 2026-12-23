package com.example.core.conversation

import com.example.domain.models.RoleplayOption
import com.example.domain.models.RoleplayStep

data class CoachEvaluation(
    val reply: String,
    val feedbackTip: String,
    val isSupportedMatch: Boolean,
    val isStrongResponse: Boolean
)

/**
 * Replaceable interface so an optional free AI backend can be plugged in later
 * without rewriting the UI or ViewModels.
 */
interface ConversationEngine {
    fun evaluateResponse(userInput: String, step: RoleplayStep): CoachEvaluation
}

class RuleBasedConversationEngine : ConversationEngine {
    override fun evaluateResponse(userInput: String, step: RoleplayStep): CoachEvaluation {
        val cleaned = userInput.lowercase().replace(Regex("[^a-z0-9\\s]"), " ").trim()
        if (cleaned.isEmpty()) {
            return CoachEvaluation(
                reply = "Take your time! You can pick a suggested answer below, type your reply, or tap the mic.",
                feedbackTip = "No answer entered yet.",
                isSupportedMatch = false,
                isStrongResponse = false
            )
        }

        // Exact or high-overlap match with curated branch options
        val bestOption: Pair<RoleplayOption, Int>? = step.options.map { opt ->
            val optTokens = opt.text.lowercase().replace(Regex("[^a-z0-9\\s]"), " ").split(" ").filter { it.length > 2 }.toSet()
            val userTokens = cleaned.split(" ").filter { it.length > 2 }.toSet()
            val overlap = optTokens.intersect(userTokens).size
            opt to overlap
        }.maxByOrNull { it.second }

        if (bestOption != null && bestOption.second >= 2) {
            return CoachEvaluation(
                reply = bestOption.first.reply,
                feedbackTip = bestOption.first.tip,
                isSupportedMatch = true,
                isStrongResponse = bestOption.first.isBest
            )
        }

        // Transparent, honest fallback — never pretends to be unlimited generative AI
        val model = step.options.firstOrNull { it.isBest }?.text ?: step.options.firstOrNull()?.text.orEmpty()
        return CoachEvaluation(
            reply = "Good try! Here is a natural way to reply in this scene: \"$model\"",
            feedbackTip = "Offline rule-based coach checked your words against this scene's supported replies.",
            isSupportedMatch = false,
            isStrongResponse = false
        )
    }
}
