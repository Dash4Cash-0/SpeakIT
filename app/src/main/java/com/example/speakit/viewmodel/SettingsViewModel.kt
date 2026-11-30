package com.example.speakit.viewmodel

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.speakit.R
import com.example.speakit.db.repo.UserPreferenceRepo
import com.example.speakit.network.logoutUser
import com.example.speakit.viewmodel.LoginViewModel.LoginUiState
import io.github.jan.supabase.auth.exception.AuthErrorCode
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    sealed interface SettingsUiState {
        data object Idle : SettingsUiState
        data object Loading : SettingsUiState
        data object Success : SettingsUiState
        data class Error(@StringRes val messageRes: Int) : SettingsUiState
    }

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Idle)

    val uiState: StateFlow<SettingsUiState> = _uiState

    private val repo = UserPreferenceRepo(application)

    val playbackSpeed: StateFlow<Float> = repo.playbackSpeed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1f)
    val autoPlayTranslation: StateFlow<Boolean> = repo.autoPlayTranslation
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
    val autoSaveSentence: StateFlow<Boolean> = repo.autoSaveSentence
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val suggestForms: StateFlow<Boolean> = repo.suggestForms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    val dailyPracticeReminder: StateFlow<Boolean> = repo.dailyPracticeReminder
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun setPlaybackSpeed(speed: Float) {
        viewModelScope.launch {
            repo.setPlaybackSpeed(speed)
        }
    }

    fun setAutoPlayTranslation(enabled:  Boolean){
        viewModelScope.launch {
            repo.setAutoPlayTranslation(enabled)
        }
    }

    fun setAutoSaveSentence(enabled:  Boolean){
        viewModelScope.launch {
            repo.setAutoSaveSentence(enabled)
        }
    }
    fun setSuggestForms(enabled:  Boolean){
        viewModelScope.launch {
            repo.setSuggestForms(enabled)
        }
    }
    fun setDailyPracticeReminder(enabled:  Boolean){
        viewModelScope.launch {
            repo.setDailyPracticeReminder(enabled)
        }
    }


    val sourceLanguage: StateFlow<String?> = repo.sourceLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val targetLanguage: StateFlow<String?> = repo.targetLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setSourceLanguage(code: String) {
        viewModelScope.launch {
            repo.setSourceLanguage(code)
        }
    }

    fun setTargetLanguage(code: String) {
        viewModelScope.launch {
            repo.setTargetLanguage(code)
        }
    }

    fun signOutUser(onSuccess: () -> Unit){
        viewModelScope.launch {
            try {
                logoutUser()
                onSuccess()
                _uiState.value = SettingsUiState.Success
            }catch (e: CancellationException) {
                throw e
            } catch (e: RestException) {
                onSuccess()
            } catch (e: HttpRequestException) {
                _uiState.value = SettingsUiState.Error(R.string.error_network)
            } catch (e: Exception) {
                _uiState.value = SettingsUiState.Error(R.string.error_unknown)
            }
        }
    }

}