package com.vatra.domain.usecase

data class LessonDetailInput(
    val title: String,
    val description: String,
    val items: List<LessonItemInput>
)

data class LessonItemInput(
    val label: String,
    val inflectionKeys: List<String>,
    val inflections: Map<String, String?>,
    val exampleSentences: List<String>
)

data class LessonDetail(
    val title: String,
    val description: String,
    val items: List<LessonItemDetail>
)

data class LessonItemDetail(
    val label: String,
    val inflections: List<InflectionDetail>,
    val exampleSentences: List<String>
)

data class InflectionDetail(
    val key: String,
    val value: String
)

class GetLessonDetailUseCase {
    operator fun invoke(input: LessonDetailInput): LessonDetail =
        LessonDetail(
            title = input.title,
            description = input.description,
            items = input.items.map(::toLessonItemDetail)
        )

    private fun toLessonItemDetail(item: LessonItemInput): LessonItemDetail =
        LessonItemDetail(
            label = item.label,
            inflections = item.inflectionKeys.map { key ->
                InflectionDetail(key, item.inflections[key].orEmpty().ifBlank { "N/A" })
            },
            exampleSentences = item.exampleSentences
        )
}
