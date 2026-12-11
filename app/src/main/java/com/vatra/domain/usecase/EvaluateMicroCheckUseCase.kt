package com.vatra.domain.usecase

data class MicroCheckPrompt(
    val question: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val explanation: String
)

data class MicroCheckEvaluation(
    val isSelectionValid: Boolean,
    val isCorrect: Boolean,
    val explanation: String?
)

class EvaluateMicroCheckUseCase {
    operator fun invoke(
        prompt: MicroCheckPrompt,
        selectedOptionIndex: Int?
    ): MicroCheckEvaluation {
        val selectionIsValid = selectedOptionIndex in prompt.options.indices &&
            prompt.correctOptionIndex in prompt.options.indices
        if (!selectionIsValid) return MicroCheckEvaluation(false, false, null)

        return MicroCheckEvaluation(
            isSelectionValid = true,
            isCorrect = selectedOptionIndex == prompt.correctOptionIndex,
            explanation = prompt.explanation
        )
    }
}
