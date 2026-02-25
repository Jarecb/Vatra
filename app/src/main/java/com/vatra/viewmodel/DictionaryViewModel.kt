package com.vatra.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vatra.data.repository.NounRepository
import com.vatra.data.repository.VerbRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest

@OptIn(ExperimentalCoroutinesApi::class)
class DictionaryViewModel(
    private val nounRepository: NounRepository,
    private val verbRepository: VerbRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")

    val searchResults: Flow<List<Any>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            MutableStateFlow(emptyList())
        } else {
            combine(nounRepository.searchNouns(query), verbRepository.searchVerbs(query)) { nouns, verbs ->
                nouns + verbs
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    companion object {
        fun getFactory(nounRepository: NounRepository, verbRepository: VerbRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DictionaryViewModel(nounRepository, verbRepository) as T
                }
            }
        }
    }
}
