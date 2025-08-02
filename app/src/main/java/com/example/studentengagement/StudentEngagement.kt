package com.example.studentengagement

import android.app.Application
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class StudentEngagement : Application() {

    override fun onCreate() {
        super.onCreate()
        val masterKey = MasterKey.Builder(this)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        userPref = EncryptedSharedPreferences.create(
            this,
            "stmt_cred",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )

        uid = userPref.getInt("uid", 0)
    }

    companion object {
        lateinit var userPref: SharedPreferences

        var uid: Int? = null
            private set

        fun setUser(uid: Int) {
            userPref.edit().putInt("uid", uid).apply()
            this.uid = uid
        }

    }
}