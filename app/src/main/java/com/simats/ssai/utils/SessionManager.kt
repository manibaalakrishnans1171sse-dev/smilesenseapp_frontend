package com.simats.ssai.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "ssai_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_CLINIC_NAME = "clinic_name"
        private const val KEY_PROFILE_PIC = "profile_pic"
        private const val KEY_PUSH_NOTIFICATIONS = "push_notifications"
        private const val KEY_ANALYSIS_REMINDERS = "analysis_reminders"
    }

    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun fetchAuthToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }

    fun saveUser(name: String, email: String, clinicName: String, profilePic: String? = null) {
        prefs.edit().apply {
            putString(KEY_USER_NAME, name)
            putString(KEY_USER_EMAIL, email)
            putString(KEY_CLINIC_NAME, clinicName)
            if (profilePic != null) putString(KEY_PROFILE_PIC, profilePic)
            apply()
        }
    }

    fun getProfilePic(): String? {
        return prefs.getString(KEY_PROFILE_PIC, null)
    }

    fun getUserName(): String? {
        return prefs.getString(KEY_USER_NAME, "Clinician")
    }

    fun getClinicName(): String? {
        return prefs.getString(KEY_CLINIC_NAME, "SmileSense AI Clinic")
    }

    fun getUserEmail(): String? {
        return prefs.getString(KEY_USER_EMAIL, null)
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun savePushNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PUSH_NOTIFICATIONS, enabled).apply()
    }

    fun getPushNotificationsEnabled(): Boolean {
        return prefs.getBoolean(KEY_PUSH_NOTIFICATIONS, true)
    }

    fun saveAnalysisRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ANALYSIS_REMINDERS, enabled).apply()
    }

    fun getAnalysisRemindersEnabled(): Boolean {
        return prefs.getBoolean(KEY_ANALYSIS_REMINDERS, true)
    }
}
