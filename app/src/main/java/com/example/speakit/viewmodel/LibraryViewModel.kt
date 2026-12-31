package com.example.speakit.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.speakit.R
import com.example.speakit.db.repo.UserPreferenceRepo
import com.example.speakit.model.CATEGORY_ALL
import com.example.speakit.network.RetrofitInstance
import com.example.speakit.network.SentenceResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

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
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CATEGORY_ALL)

    fun setCategoryChoice(category: String){
        viewModelScope.launch {
            repo.setCategoryChoice(category)
        }
    }

    fun loadSentences(){
        if (sentenceList.value.isEmpty()){
            _uiState.value = LibraryUiState.Loading
        }
        viewModelScope.launch {
            try {
                _sentenceList.value = RetrofitInstance.api.getSentences()
                _uiState.value = LibraryUiState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException){
                _uiState.value = LibraryUiState.Error(mapHttpError(e.code()))
            } catch (e: IOException){
                _uiState.value = LibraryUiState.Error(R.string.error_network)
            } catch (e: Exception){
                _uiState.value = LibraryUiState.Error(R.string.error_unknown)
            }
        }
    }
    @StringRes
    private fun mapHttpError(code: Int): Int = when (code) {
        429 -> R.string.error_rateLimit
        else -> R.string.error_unknown // 422, 500 and anything else
    }
}

