package com.example.speakit.network

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query
import retrofit2.http.Streaming

data class TextResponse(val text: String)
data class TranslateRequest(
    val transcribedText: String,
    val sourceLanguage: String,
    val targetLanguage: String
    )

data class SpeechRequest(val text: String)

data class SentenceCreateRequest(
    val spokenLanguage: String,
    val targetLanguage: String,
    val sentence: String,
    val translation: String,
    val category: String
)

data class SentenceResponse(
    val id: String,
    val spokenLanguage: String,
    val targetLanguage: String,
    val sentence: String,
    val translation: String,
    val category: String,
    val createdAt: String
)

interface ApiService {
    @Multipart
    @POST("transcribe")
    suspend fun uploadRecording(
        @Part file: MultipartBody.Part,
        @Part("language") language: RequestBody
    ): TextResponse

    @POST("translate")
    suspend fun translateText(
        @Body request: TranslateRequest

    ): TextResponse

    @Streaming
    @POST("speech")
    suspend fun getSpeech(@Body request: SpeechRequest): ResponseBody

    @POST("sentences")
    suspend fun saveSentence(
        @Body request: SentenceCreateRequest
    ): SentenceResponse

    @GET("sentences")
    suspend fun getSentences(
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0
    ): List<SentenceResponse>
}
