package com.vatra.content

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.vatra.data.CaseEnum
import com.vatra.data.Gender
import com.vatra.data.Lesson
import com.vatra.data.LessonType
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.Person
import com.vatra.data.Verb

data class LessonContent(
    val id: Long,
    val title: String,
    val description: String,
    val lessonType: LessonType,
    val wordIds: List<Long>,
    val cefrLevel: String?,
    val estimatedMinutes: Int?,
    val learningGoals: List<String>,
    val grammarSpotlights: List<String>,
    val microChecks: List<MicroCheckContent>
) {
    fun toEntity() = Lesson(id, title, description, lessonType, wordIds)
}

data class MicroCheckContent(
    val id: String,
    val prompt: String,
    val options: List<MicroCheckOption>,
    val correctOptionId: String,
    val explanation: String
)

data class MicroCheckOption(val id: String, val text: String)

data class NounContent(
    val id: Long,
    val lemma: String,
    val englishGloss: String?,
    val gender: Gender,
    val forms: Map<CaseEnum, Map<NumberEnum, String>>,
    val exampleSentences: List<String>
) {
    fun toEntity() = Noun(id, forms, gender, exampleSentences)
}

data class VerbContent(
    val id: Long,
    val infinitive: String,
    val englishGloss: String?,
    val presentIndicative: Map<Person, Map<NumberEnum, String>>,
    val exampleSentences: List<String>
) {
    fun toEntity() = Verb(id, infinitive, presentIndicative, exampleSentences)
}

class ContentMapper(private val gson: Gson = Gson()) {
    fun mapLessons(json: String): List<LessonContent> =
        parseList<LessonDto>(json).mapIndexed { index, dto ->
            LessonContent(
                id = requireId(dto.id, "lesson", index),
                title = requiredText(dto.title, "lesson[$index].title"),
                description = requiredText(dto.description, "lesson[$index].description"),
                lessonType = requireNotNull(dto.lessonType) { "lesson[$index].lessonType is required" },
                wordIds = dto.wordIds.orEmpty(),
                cefrLevel = dto.cefrLevel?.trim()?.takeIf(String::isNotEmpty),
                estimatedMinutes = dto.estimatedMinutes?.also {
                    require(it > 0) { "lesson[$index].estimatedMinutes must be positive" }
                },
                learningGoals = cleanOptionalText(dto.learningGoals),
                grammarSpotlights = cleanOptionalText(dto.grammarSpotlights),
                microChecks = dto.microChecks.orEmpty().mapIndexed { checkIndex, check ->
                    mapMicroCheck(check, index, checkIndex)
                }
            )
        }

    fun mapNouns(json: String): List<NounContent> =
        parseList<NounDto>(json).mapIndexed { index, dto ->
            val forms = cleanInflections(dto.forms)
            val lemma = dto.lemma?.trim()?.takeIf(String::isNotEmpty)
                ?: forms[CaseEnum.NOMINATIVE]?.get(NumberEnum.SINGULAR)
                ?: throw IllegalArgumentException("noun[$index] must have a nonblank lemma or nominative singular")
            val formsWithLemma = forms.toMutableMap().apply {
                put(
                    CaseEnum.NOMINATIVE,
                    (get(CaseEnum.NOMINATIVE).orEmpty() + (NumberEnum.SINGULAR to lemma))
                )
            }
            NounContent(
                id = requireId(dto.id, "noun", index),
                lemma = lemma,
                englishGloss = dto.englishGloss?.trim()?.takeIf(String::isNotEmpty),
                gender = requireNotNull(dto.gender) { "noun[$index].gender is required" },
                forms = formsWithLemma,
                exampleSentences = cleanOptionalText(dto.exampleSentences)
            )
        }

    fun mapVerbs(json: String): List<VerbContent> =
        parseList<VerbDto>(json).mapIndexed { index, dto ->
            VerbContent(
                id = requireId(dto.id, "verb", index),
                infinitive = requiredText(dto.infinitive, "verb[$index].infinitive"),
                englishGloss = dto.englishGloss?.trim()?.takeIf(String::isNotEmpty),
                presentIndicative = cleanInflections(dto.presentIndicative),
                exampleSentences = cleanOptionalText(dto.exampleSentences)
            )
        }

    private inline fun <reified T> parseList(json: String): List<T> {
        val type = TypeToken.getParameterized(List::class.java, T::class.java).type
        val items: List<T?>? = gson.fromJson(json, type)
        return items.orEmpty().mapIndexed { index, item ->
            requireNotNull(item) { "Content item at index $index must not be null" }
        }
    }

    private fun mapMicroCheck(dto: MicroCheckDto, lessonIndex: Int, checkIndex: Int): MicroCheckContent {
        val location = "lesson[$lessonIndex].microChecks[$checkIndex]"
        val options = dto.options.orEmpty().mapIndexed { optionIndex, option ->
            MicroCheckOption(
                id = requiredText(option.id, "$location.options[$optionIndex].id"),
                text = requiredText(option.text, "$location.options[$optionIndex].text")
            )
        }
        val optionIds = options.map(MicroCheckOption::id)
        require(options.size >= 2) { "$location must have at least two options" }
        require(optionIds.distinct().size == optionIds.size) { "$location option ids must be unique" }
        val correctOptionId = requiredText(dto.correctOptionId, "$location.correctOptionId")
        require(correctOptionId in optionIds) { "$location correctOptionId must reference an option" }
        return MicroCheckContent(
            id = requiredText(dto.id, "$location.id"),
            prompt = requiredText(dto.prompt, "$location.prompt"),
            options = options,
            correctOptionId = correctOptionId,
            explanation = requiredText(dto.explanation, "$location.explanation")
        )
    }

    private fun cleanOptionalText(values: List<String>?): List<String> =
        values.orEmpty().mapNotNull { it.trim().takeIf(String::isNotEmpty) }

    private fun <K1, K2> cleanInflections(
        values: Map<K1, Map<K2, String>>?
    ): Map<K1, Map<K2, String>> = values.orEmpty().mapNotNull { (outerKey, innerValues) ->
        val validValues = innerValues.mapNotNull { (innerKey, value) ->
            value.trim().takeIf(String::isNotEmpty)?.let { innerKey to it }
        }.toMap()
        validValues.takeIf(Map<K2, String>::isNotEmpty)?.let { outerKey to it }
    }.toMap()

    private fun requiredText(value: String?, field: String): String =
        value?.trim()?.takeIf(String::isNotEmpty)
            ?: throw IllegalArgumentException("$field is required and must not be blank")

    private fun requireId(id: Long?, kind: String, index: Int): Long =
        requireNotNull(id) { "$kind[$index].id is required" }.also {
            require(it > 0) { "$kind[$index].id must be positive" }
        }

    private data class LessonDto(
        val id: Long?,
        val title: String?,
        val description: String?,
        val lessonType: LessonType?,
        val wordIds: List<Long>?,
        val cefrLevel: String?,
        val estimatedMinutes: Int?,
        val learningGoals: List<String>?,
        val grammarSpotlights: List<String>?,
        val microChecks: List<MicroCheckDto>?
    )

    private data class MicroCheckDto(
        val id: String?,
        val prompt: String?,
        val options: List<MicroCheckOptionDto>?,
        val correctOptionId: String?,
        val explanation: String?
    )

    private data class MicroCheckOptionDto(val id: String?, val text: String?)

    private data class NounDto(
        val id: Long?,
        val lemma: String?,
        val englishGloss: String?,
        val gender: Gender?,
        val forms: Map<CaseEnum, Map<NumberEnum, String>>?,
        val exampleSentences: List<String>?
    )

    private data class VerbDto(
        val id: Long?,
        val infinitive: String?,
        val englishGloss: String?,
        val presentIndicative: Map<Person, Map<NumberEnum, String>>?,
        val exampleSentences: List<String>?
    )
}
