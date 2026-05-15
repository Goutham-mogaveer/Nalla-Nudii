package com.example.nalla_nudii.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nalla_nudii.data.NallaNudiRepository
import com.example.nalla_nudii.data.TermEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TermDetailViewModel(private val repository: NallaNudiRepository) : ViewModel() {
    private val _term = MutableStateFlow<TermEntity?>(null)
    val term: StateFlow<TermEntity?> = _term

    fun loadTerm(termId: Int) {
        viewModelScope.launch {
            _term.value = repository.getTermById(termId)
        }
    }
}

class TermDetailViewModelFactory(private val repository: NallaNudiRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return TermDetailViewModel(repository) as T
    }
}
