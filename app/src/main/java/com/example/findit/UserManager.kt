package com.example.findit

import android.content.Context
import android.content.SharedPreferences

object UserManager {

    private const val PREF_NAME = "findit_user_pref"
    private const val KEY_IS_LOGGED_IN = "is_logged_in"
    private const val KEY_NAME = "user_name"
    private const val KEY_EMAIL = "user_email"
    private const val KEY_ROLE = "user_role"

    private fun getPref(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun isLoggedIn(context: Context): Boolean {
        return getPref(context).getBoolean(KEY_IS_LOGGED_IN, false)
    }

    fun saveUser(context: Context, name: String, email: String, role: String) {
        getPref(context).edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putString(KEY_NAME, name)
            putString(KEY_EMAIL, email)
            putString(KEY_ROLE, role)
            apply()
        }
    }

    fun getUserName(context: Context): String {
        return getPref(context).getString(KEY_NAME, "Budi Santoso") ?: "Budi Santoso"
    }

    fun getUserEmail(context: Context): String {
        return getPref(context).getString(KEY_EMAIL, "budi.santoso@mail.ugm.ac.id") ?: "budi.santoso@mail.ugm.ac.id"
    }

    fun getUserRole(context: Context): String {
        return getPref(context).getString(KEY_ROLE, "Mahasiswa SV UGM - D4 SIG") ?: "Mahasiswa SV UGM - D4 SIG"
    }

    fun logout(context: Context) {
        getPref(context).edit().clear().apply()
    }
}