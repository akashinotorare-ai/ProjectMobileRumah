package com.example.hanif_3tia.data.model

import com.google.gson.annotations.SerializedName

data class AuthSignUpRequest(
    val email: String,
    val password: String,
    val data: Map<String, String> = emptyMap()
)

data class AuthLoginRequest(
    val email: String,
    val password: String
)

data class AuthUser(
    val id: String,
    val email: String? = null,
    @SerializedName("user_metadata")
    val userMetadata: Map<String, Any>? = null
)

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String? = null,
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
    val user: AuthUser? = null,
    val id: String? = null,
    val email: String? = null
)

data class ProfileDto(
    val id: String,
    val username: String,
    @SerializedName("english_level")
    val englishLevel: String = "Beginner",
    @SerializedName("user_xp")
    val userXp: Int = 0,
    @SerializedName("completed_level")
    val completedLevel: Int = 0,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class LearningModuleDto(
    val id: Long,
    @SerializedName("node_index")
    val nodeIndex: Int,
    @SerializedName("chapter_number")
    val chapterNumber: Int = 1,
    @SerializedName("module_name")
    val moduleName: String,
    @SerializedName("quiz_topic")
    val quizTopic: String,
    val summary: String,
    val syllabus: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class VocabularyItemDto(
    val id: Long,
    val word: String,
    val phonetic: String,
    val meaning: String,
    val example: String,
    @SerializedName("part_of_speech")
    val partOfSpeech: String,
    val category: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class UserVocabProgressDto(
    val id: String? = null,
    @SerializedName("user_id")
    val userId: String,
    @SerializedName("vocabulary_id")
    val vocabularyId: Long,
    @SerializedName("is_memorized")
    val isMemorized: Boolean = true,
    @SerializedName("memorized_at")
    val memorizedAt: String? = null
)

data class StudyNoteDto(
    val id: Long? = null,
    @SerializedName("user_id")
    val userId: String,
    val title: String,
    val content: String,
    val category: String,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("updated_at")
    val updatedAt: String? = null
)

data class QuizQuestionDto(
    val id: Long,
    val topic: String,
    val prompt: String,
    val word: String,
    val options: List<String>,
    @SerializedName("correct_index")
    val correctIndex: Int,
    val explanation: String,
    @SerializedName("sort_order")
    val sortOrder: Int = 0
)
