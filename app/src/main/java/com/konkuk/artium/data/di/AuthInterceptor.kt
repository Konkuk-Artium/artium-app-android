package com.konkuk.artium.data.di

import android.util.Log
import okhttp3.Interceptor
import okhttp3.Response

// 토큰 저장소 인터페이스를 정의합니다.
interface TokenManager {
    fun getAccessToken(): String?
    fun saveAccessToken(token: String)
    fun getUserId(): String?
    fun saveUserId(userId: String)
    fun clearTokens()
}
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 저장소에서 유효한 토큰을 가져오는지 확인
        val token = tokenManager.getAccessToken()
        Log.d("TOKEN_CHECK", "Interceptor token = $token")
        if (token.isNullOrEmpty()) {
            return chain.proceed(originalRequest)
        }

        // 요청 헤더에 토큰 추가
        val newRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(newRequest)
    }
}