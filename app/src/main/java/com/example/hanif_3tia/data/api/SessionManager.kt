package com.example.hanif_3tia.data.api

import android.content.Context
import android.content.Context.MODE_PRIVATE

object SessionManager {
    private const val PREF_NAME = "user_pref"

    fun getPrefs(context: Context) = context.getSharedPreferences(PREF_NAME, MODE_PRIVATE)

    fun saveAuthSession(
        context: Context,
        accessToken: String,
        userId: String,
        email: String,
        username: String
    ) {
        getPrefs(context).edit()
            .putBoolean("isLogin", true)
            .putString("access_token", accessToken)
            .putString("user_id", userId)
            .putString("email", email)
            .putString("username", username)
            .apply()
    }

    fun saveProfileCache(
        context: Context,
        username: String,
        englishLevel: String,
        userXp: Int,
        completedLevel: Int
    ) {
        getPrefs(context).edit()
            .putString("username", username)
            .putString("selected_language", "English")
            .putString("english_level", englishLevel)
            .putInt("user_xp", userXp)
            .putInt("completed_level", completedLevel)
            .apply()
    }

    fun getAccessToken(context: Context): String? =
        getPrefs(context).getString("access_token", null)

    fun getBearerToken(context: Context): String? {
        val token = getAccessToken(context) ?: return null
        return "Bearer $token"
    }

    fun getUserId(context: Context): String? =
        getPrefs(context).getString("user_id", null)

    fun getUsername(context: Context): String =
        getPrefs(context).getString("username", "Pengguna") ?: "Pengguna"

    fun getEmail(context: Context): String =
        getPrefs(context).getString("email", "") ?: ""

    fun getEnglishLevel(context: Context): String =
        getPrefs(context).getString("english_level", "Beginner") ?: "Beginner"

    fun getUserXp(context: Context): Int =
        getPrefs(context).getInt("user_xp", 0)

    fun getCompletedLevel(context: Context): Int =
        getPrefs(context).getInt("completed_level", 0)

    fun clearSession(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
