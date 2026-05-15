package com.example.nalla_nudii.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.nalla_nudii.data.NallaNudiRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedTermsViewModel(private val repository: NallaNudiRepository) : ViewModel() {
    val savedTerms = repository.getSavedTerms().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateStatus(termId: Int, known: Boolean) {
        viewModelScope.launch {
            repository.updateFlashcardStatus(termId, known)
        }
    }
}

class SavedTermsViewModelFactory(private val repository: NallaNudiRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SavedTermsViewModel(repository) as T
    }
}
