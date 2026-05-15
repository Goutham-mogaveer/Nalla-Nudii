package com.example.nalla_nudii.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nalla_nudii.data.NallaNudiRepository
import com.example.nalla_nudii.data.Subject
import com.example.nalla_nudii.data.TermEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val query: String = "",
    val selectedSubject: Subject? = null,
    val wordOfTheDay: TermEntity? = null,
    val aiLoading: Boolean = false,
    val aiError: String? = null,
    val generatedTermId: Int? = null
)

class NallaNudiViewModel(private val repository: NallaNudiRepository) : ViewModel() {
    private val query = MutableStateFlow("")
    private val subject = MutableStateFlow<Subject?>(null)
    private val wordOfTheDay = MutableStateFlow<TermEntity?>(null)
    private val aiLoading = MutableStateFlow(false)
    private val aiError = MutableStateFlow<String?>(null)
    private val generatedTermId = MutableStateFlow<Int?>(null)

    private val baseUi = combine(query, subject, wordOfTheDay, aiLoading, aiError) { q, s, w, loading, error ->
        HomeUiState(q, s, w, loading, error, null)
    }

    val uiState: StateFlow<HomeUiState> = combine(baseUi, generatedTermId) { base, genId ->
        base.copy(generatedTermId = genId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    @OptIn(ExperimentalCoroutinesApi::class)
    val terms = combine(query, subject) { q, s -> q to s }
        .flatMapLatest { (q, s) -> repository.searchTerms(q, s) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeedData()
            wordOfTheDay.value = repository.getWordOfTheDay()
        }
    }

    fun onQueryChange(newQuery: String) {
        query.value = newQuery
    }

    fun onSubjectChange(newSubject: Subject?) {
        subject.value = if (subject.value == newSubject) null else newSubject
    }

    fun clearGeneratedTerm() {
        generatedTermId.value = null
        aiError.value = null
    }

    fun generateAiForCurrentQuery() {
        val term = query.value.trim()
        if (term.isBlank()) {
            aiError.value = "Enter a term first"
            return
        }
        viewModelScope.launch {
            aiLoading.value = true
            aiError.value = null
            generatedTermId.value = null
            val result = repository.getOrGenerateAiTerm(term)
            aiLoading.value = false
            result.onSuccess { generatedTermId.value = it.id }
                .onFailure { aiError.value = it.message ?: "Generation failed" }
        }
    }
}

class NallaNudiViewModelFactory(private val repository: NallaNudiRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NallaNudiViewModel(repository) as T
    }
}
