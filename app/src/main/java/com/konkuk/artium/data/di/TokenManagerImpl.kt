package com.konkuk.artium.data.di

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

// SharedPreferences를 사용하여 토큰을 관리하는 구현체
@Singleton
class TokenManagerImpl @Inject constructor(
    @ApplicationContext context: Context
) : TokenManager {

    // 실제 운영 환경에서는 EncryptedSharedPreferences 사용
    private val prefs: SharedPreferences =
        context.getSharedPreferences("AUTH_PREFS", Context.MODE_PRIVATE)

    companion object {
        private const val ACCESS_TOKEN_KEY = "access_token"
        private const val USER_ID_KEY = "user_id"
    }

    override fun getAccessToken(): String? {
        // SharedPreferences에서 토큰을 불러옵니다.
        return prefs.getString(ACCESS_TOKEN_KEY, null)
    }

    override fun saveAccessToken(token: String) {
        // 토큰을 저장합니다. (로그인 성공 시 호출되어야 합니다.)
        prefs.edit().putString(ACCESS_TOKEN_KEY, token).apply()
    }

    // getUserId 구현 추가
    override fun getUserId(): String? {
        // SharedPreferences에서 사용자 ID를 불러옵니다.
        return prefs.getString(USER_ID_KEY, null)
    }

    // saveUserId 구현 추가
    override fun saveUserId(userId: String) {
        // 사용자 ID를 저장합니다. (로그인 성공 시 호출되어야 합니다.)
        prefs.edit().putString(USER_ID_KEY, userId).apply()
    }

    override fun clearTokens() {
        // 토큰을 삭제합니다. (로그아웃 시 호출되어야 합니다.)
        prefs.edit()
            .remove(ACCESS_TOKEN_KEY)
            .remove(USER_ID_KEY) // ID 삭제 로직 추가
            .apply()
    }
}