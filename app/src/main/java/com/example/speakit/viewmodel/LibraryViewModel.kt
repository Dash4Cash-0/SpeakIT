package com.example.speakit.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.speakit.R
import com.example.speakit.db.repo.UserPreferenceRepo
import com.example.speakit.network.SentenceResponse
import com.example.speakit.viewmodel.HomeViewModel.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    sealed interface LibraryUiState{

        data object Idle: LibraryUiState
        data object Loading: LibraryUiState
        data class Error (@StringRes val messageRes: Int) : LibraryUiState

    }
    private val repo = UserPreferenceRepo(application)

    private val _uiState = MutableStateFlow<LibraryUiState>(LibraryUiState.Idle)

    val uiState: StateFlow<LibraryUiState> = _uiState

    private val _sentenceList = MutableStateFlow<List<SentenceResponse>>(emptyList())
    val sentenceList: StateFlow<List<SentenceResponse>> = _sentenceList

    val categoryChoice: StateFlow<String> = repo.categoryChoice
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "All")

    fun setCategoryChoice(category: String){
        viewModelScope.launch {
            repo.setCategoryChoice(category)
        }
    }

    fun loadSentences(){

    }
    @StringRes
    private fun mapHttpError(code: Int): Int = when (code) {
        429 -> R.string.error_rateLimit
        else -> R.string.error_unknown // 422, 500 and anything else
    }
}

