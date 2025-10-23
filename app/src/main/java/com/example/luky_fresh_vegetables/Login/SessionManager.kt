package com.example.luky_fresh_vegetables.Login

import android.content.Context
import android.content.SharedPreferences
import com.example.luky_fresh_vegetables.Data.Entity.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = prefs.edit()

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAME = "name"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_PHONE = "phone"
        private const val KEY_PHOTO_URI = "photo_uri"
    }

    fun saveLogin(user: User) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, user.id)
        editor.putString(KEY_NAME, user.name)
        editor.putString(KEY_USERNAME, user.username)
        editor.putString(KEY_EMAIL, user.email)
        editor.putString(KEY_PHONE, user.phone)
        editor.putString(KEY_PHOTO_URI, user.photoUri)
        editor.apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)
    fun getName(): String? = prefs.getString(KEY_NAME, null)
    fun getUsername(): String? = prefs.getString(KEY_USERNAME, null)
    fun getEmail(): String? = prefs.getString(KEY_EMAIL, null)
    fun getPhone(): String? = prefs.getString(KEY_PHONE, null)
    fun getPhotoUri(): String? = prefs.getString(KEY_PHOTO_URI, null)

    fun updateProfile(name: String, phone: String?, photoUri: String?) {
        editor.putString(KEY_NAME, name)
        editor.putString(KEY_PHONE, phone)
        editor.putString(KEY_PHOTO_URI, photoUri)
        editor.apply()
    }

    fun logout() {
        // jangan clear semua, cukup tandai logout
        editor.putBoolean(KEY_IS_LOGGED_IN, false)
        editor.apply()
    }
}
