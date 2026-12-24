package com.example.speakit.viewmodel

import android.app.Application
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.speakit.R
import com.example.speakit.db.repo.UserPreferenceRepo
import com.example.speakit.model.Category
import com.example.speakit.model.Language
import com.example.speakit.network.RetrofitInstance
import com.example.speakit.network.SentenceCreateRequest
import com.example.speakit.network.SpeechRequest
import com.example.speakit.network.TranslateRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class HomeViewModel(application: Application) : AndroidViewModel(application) {


    sealed interface HomeUiState {
        data object Idle : HomeUiState
        data class Error(@StringRes val messageRes: Int) : HomeUiState
    }

    enum class SaveState {
        SAVING,
        SAVED,
        NOT_SAVED,

    }

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)

    val uiState: StateFlow<HomeUiState> = _uiState

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

    private val _transcript = MutableStateFlow<String?>(null)
    val transcript: StateFlow<String?> = _transcript

    private val _translation = MutableStateFlow<String?>(null)
    val translation: StateFlow<String?> = _translation

    private val _speechFile = MutableStateFlow<File?>(null)
    val speechFile: StateFlow<File?> = _speechFile

    private val _isSaveDialogOpen = MutableStateFlow(false)
    val isSaveDialogOpen: StateFlow<Boolean> = _isSaveDialogOpen

    private val _categoryChoice = MutableStateFlow(Category.GENERAL)
    val categoryChoice: StateFlow<Category> = _categoryChoice

    private val _saveState = MutableStateFlow(SaveState.NOT_SAVED)
    val saveState: StateFlow<SaveState> = _saveState

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null

    private var mediaplayer: MediaPlayer? = null

    private val repo = UserPreferenceRepo(application)
    val sourceLanguage: StateFlow<Language?> = repo.sourceLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val targetLanguage: StateFlow<Language?> = repo.targetLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun showSaveDialog(){
        _isSaveDialogOpen.value = true
    }
    fun closeSaveDialog(){
        _isSaveDialogOpen.value = false
        _categoryChoice.value = Category.GENERAL
    }

    fun changeCategory(category: Category) {
        _categoryChoice.value = category
    }

    fun saveSentence(){
        val text = _transcript.value
        val translation = _translation.value
        val source = sourceLanguage.value
        val target = targetLanguage.value
        if (text.isNullOrBlank() ||
            translation.isNullOrBlank() ||
            source == null ||
            target == null) {

            closeSaveDialog()
            _uiState.value = HomeUiState.Error(R.string.error_unknown)
            return
        }
        if (_saveState.value == SaveState.SAVING ||
            _saveState.value == SaveState.SAVED) return

        val category = categoryChoice.value
        _saveState.value = SaveState.SAVING

        viewModelScope.launch {
            _uiState.value = HomeUiState.Idle
            try {
                val request = SentenceCreateRequest(
                    spokenLanguage = source.code,
                    targetLanguage = target.code,
                    sentence = text,
                    translation = translation,
                    category = category.apiName)
                RetrofitInstance.api.saveSentence(request)
                _saveState.value = SaveState.SAVED

            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                _saveState.value = SaveState.NOT_SAVED
                _uiState.value = HomeUiState.Error(mapHttpError(e.code()))
            } catch (e: IOException) {
                _saveState.value = SaveState.NOT_SAVED
                _uiState.value = HomeUiState.Error(R.string.error_network)
            } catch (e: Exception) {
                _saveState.value = SaveState.NOT_SAVED
                _uiState.value = HomeUiState.Error(R.string.error_unknown)
            } finally {
                closeSaveDialog()
            }
        }



    }

    fun startRecording() {
        _uiState.value = HomeUiState.Idle
        _saveState.value = SaveState.NOT_SAVED
        _translation.value = null
        _transcript.value = null
        _speechFile.value = null
        val context = getApplication<Application>()
        val file = File(context.cacheDir, "recording_${System.currentTimeMillis()}.m4a")

        val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        newRecorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(file.absolutePath)
            setMaxDuration(15_000)
            setMaxFileSize(1_000_000)
            setOnInfoListener { _, what, _ ->
                if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED ||
                    what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_FILESIZE_REACHED)
                {
                    stopRecording()
                }
            }
            prepare()
            start()
        }

        recorder = newRecorder
        outputFile = file
        _isRecording.value = true
    }

    fun stopRecording() {
        recorder?.apply {
            stop()
            release()
        }
        recorder = null
        _isRecording.value = false

        uploadRecording()
    }

    private fun uploadRecording() {
        val file = outputFile ?: return
        val source = sourceLanguage.value ?: return

        viewModelScope.launch {
            _isUploading.value = true
            _uiState.value = HomeUiState.Idle
            try {
                val requestBody = file.asRequestBody("audio/mp4".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", file.name, requestBody)
                val language = source.code.toRequestBody("text/plain".toMediaTypeOrNull())

                val response = RetrofitInstance.api.uploadRecording(part, language)
                _transcript.value = response.text
                translateText()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                _uiState.value = HomeUiState.Error(mapHttpError(e.code()))
            } catch (e: IOException) {
                _uiState.value = HomeUiState.Error(R.string.error_network)
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(R.string.error_unknown)
            } finally {
                _isUploading.value = false
            }
        }
    }

    private fun translateText() {

        val text = _transcript.value
        if (text.isNullOrBlank()) {
            _uiState.value = HomeUiState.Error(R.string.home_errorNotCaught)
            return
        }
        val source = sourceLanguage.value ?: return
        val target = targetLanguage.value ?: return

        viewModelScope.launch {
            _uiState.value = HomeUiState.Idle
            try {
                val translate = TranslateRequest(text, source.displayName, target.displayName)
                val response = RetrofitInstance.api.translateText(translate)
                _translation.value = response.text
                fetchSpeech()

            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                _uiState.value = HomeUiState.Error(mapHttpError(e.code()))
            } catch (e: IOException) {
                _uiState.value = HomeUiState.Error(R.string.error_network)
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(R.string.error_unknown)
            }

        }

    }

    private fun fetchSpeech(){
        val text = _translation.value ?: return
        val context = getApplication<Application>()

        viewModelScope.launch {
            _uiState.value = HomeUiState.Idle
            try {
                val speechReq = SpeechRequest(text)
                val speechResponse = RetrofitInstance.api.getSpeech(speechReq)

                val file = File(context.cacheDir, "speech_${System.currentTimeMillis()}.mp3")
                withContext(Dispatchers.IO) {
                    speechResponse.byteStream().use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                _speechFile.value = file
                playSpeech()

            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                _uiState.value = HomeUiState.Error(mapHttpError(e.code()))
            } catch (e: IOException) {
                _uiState.value = HomeUiState.Error(R.string.error_network)
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(R.string.error_unknown)
            }
        }
    }

    private fun playSpeech(){
        val file = _speechFile.value ?: return

        mediaplayer?.release()
        mediaplayer = MediaPlayer()

        viewModelScope.launch {
            _uiState.value = HomeUiState.Idle
            try {
                val speed = repo.playbackSpeed.first()
                withContext(Dispatchers.IO) {
                    mediaplayer?.setDataSource(file.absolutePath)
                    mediaplayer?.prepare()
                }
                mediaplayer?.let { it.playbackParams = it.playbackParams.setSpeed(speed) }
                mediaplayer?.start()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(R.string.home_errorPlayback)
            }
        }
    }

    @StringRes
    private fun mapHttpError(code: Int): Int = when (code) {
        413 -> R.string.home_errorTooLong
        429 -> R.string.error_rateLimit
        else -> R.string.error_unknown // 422, 500 and anything else
    }

    override fun onCleared() {
        super.onCleared()
        recorder?.release()
        recorder = null
        mediaplayer?.release()
        mediaplayer = null
    }
}