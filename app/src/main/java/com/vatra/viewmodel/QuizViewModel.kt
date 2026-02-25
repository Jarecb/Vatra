package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vatra.data.CaseEnum
import com.vatra.data.LessonType
import com.vatra.data.Noun
import com.vatra.data.NumberEnum
import com.vatra.data.Verb
import com.vatra.data.WordProgress
import com.vatra.data.repository.NounRepository
import com.vatra.data.repository.VerbRepository
import com.vatra.data.repository.WordProgressRepository
import com.vatra.srs.SrsAlgorithm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class QuizViewModel(
    private val nounRepository: NounRepository,
    private val verbRepository: VerbRepository,
    private val wordProgressRepository: WordProgressRepository,
    private val srsAlgorithm: SrsAlgorithm,
    private val lessonType: LessonType,
    private val wordIds: List<Long>,
    private val userId: Long = 0 // Default user ID
) : ViewModel() {

    private val _questions = MutableStateFlow<List<Any>>(emptyList())
    val questions: StateFlow<List<Any>> = _questions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    val options: StateFlow<List<String>> = combine(questions, currentQuestionIndex) { questions, index ->
        if (questions.isNotEmpty()) {
            val currentWord = questions[index]
            if (currentWord is Noun) {
                val correctForm = currentWord.forms[CaseEnum.GENITIVE]?.get(NumberEnum.SINGULAR) ?: ""
                val incorrectForms = currentWord.forms.values
                    .flatMap { it.values }
                    .filter { it != correctForm }
                    .shuffled()
                    .take(3)
                (incorrectForms + correctForm).shuffled()
            } else if (currentWord is Verb) {
                val correctForm = currentWord.presentIndicative.values.first().values.first()
                val incorrectForms = currentWord.presentIndicative.values
                    .flatMap { it.values }
                    .filter { it != correctForm }
                    .shuffled()
                    .take(3)
                (incorrectForms + correctForm).shuffled()
            } else {
                emptyList()
            }
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        loadQuestions()
    }

    private fun loadQuestions() {
        viewModelScope.launch {
            _questions.value = if (lessonType == LessonType.NOUN) {
                nounRepository.getNouns(wordIds).first()
            } else {
                verbRepository.getVerbs(wordIds).first()
            }
        }
    }

    fun answerQuestion(selectedOption: String) {
        viewModelScope.launch {
            val currentWord = questions.value[currentQuestionIndex.value]
            val isCorrect = if (currentWord is Noun) {
                val correctForm = currentWord.forms[CaseEnum.GENITIVE]?.get(NumberEnum.SINGULAR)
                selectedOption == correctForm
            } else if (currentWord is Verb) {
                val correctForm = currentWord.presentIndicative.values.first().values.first()
                selectedOption == correctForm
            } else {
                false
            }

            if (isCorrect) {
                _score.value++
            }

            val wordId = if (currentWord is Noun) currentWord.id else (currentWord as Verb).id
            val progress = wordProgressRepository.getProgressForUser(userId).first()
                .find { it.nounId == wordId } ?: WordProgress(userId, wordId)

            val newProgress = srsAlgorithm.updateWordProgress(progress, isCorrect)
            wordProgressRepository.upsert(newProgress)

            if (_currentQuestionIndex.value < _questions.value.size - 1) {
                _currentQuestionIndex.value++
            } else {
                // End of quiz
            }
        }
    }

    companion object {
        fun getFactory(
            nounRepository: NounRepository,
            verbRepository: VerbRepository,
            wordProgressRepository: WordProgressRepository,
            srsAlgorithm: SrsAlgorithm,
            lessonType: LessonType,
            wordIds: List<Long>
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return QuizViewModel(nounRepository, verbRepository, wordProgressRepository, srsAlgorithm, lessonType, wordIds) as T
                }
            }
        }
    }
}
