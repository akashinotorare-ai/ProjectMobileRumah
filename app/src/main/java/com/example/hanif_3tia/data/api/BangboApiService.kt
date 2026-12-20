package com.example.hanif_3tia.data.api

import com.example.hanif_3tia.data.model.LearningModuleDto
import com.example.hanif_3tia.data.model.ProfileDto
import com.example.hanif_3tia.data.model.QuizQuestionDto
import com.example.hanif_3tia.data.model.StudyNoteDto
import com.example.hanif_3tia.data.model.UserVocabProgressDto
import com.example.hanif_3tia.data.model.VocabularyItemDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface BangboApiService {

    @Headers("Accept-Profile: mobile")
    @GET("profiles")
    suspend fun getProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("id") idFilter: String,
        @Query("select") select: String = "*"
    ): List<ProfileDto>

    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @POST("profiles")
    suspend fun createProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<ProfileDto>>

    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @PATCH("profiles")
    suspend fun updateProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<List<ProfileDto>>

    @Headers("Accept-Profile: mobile")
    @GET("learning_modules")
    suspend fun getLearningModules(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "node_index.asc"
    ): List<LearningModuleDto>

    @Headers("Accept-Profile: mobile")
    @GET("vocabulary_items")
    suspend fun getVocabularyItems(
        @Header("apikey") apiKey: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "word.asc"
    ): List<VocabularyItemDto>

    @Headers("Accept-Profile: mobile")
    @GET("user_vocabulary_progress")
    suspend fun getUserVocabProgress(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("user_id") userIdFilter: String,
        @Query("select") select: String = "*"
    ): List<UserVocabProgressDto>

    @Headers("Content-Profile: mobile", "Prefer: resolution=merge-duplicates")
    @POST("user_vocabulary_progress")
    suspend fun markVocabMemorized(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Body body: Map<String, @JvmSuppressWildcards Any>
    ): Response<Unit>

    @Headers("Accept-Profile: mobile")
    @GET("study_notes")
    suspend fun getStudyNotes(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("user_id") userIdFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<StudyNoteDto>

    @Headers("Content-Profile: mobile")
    @POST("study_notes")
    suspend fun addStudyNote(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("study_notes")
    suspend fun editStudyNote(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("study_notes")
    suspend fun deleteStudyNote(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    @Headers("Accept-Profile: mobile")
    @GET("quiz_questions")
    suspend fun getQuizQuestions(
        @Header("apikey") apiKey: String,
        @Query("topic") topicFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "sort_order.asc"
    ): List<QuizQuestionDto>
}
