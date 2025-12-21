package com.konkuk.artium.data.di

import android.util.Log
import com.konkuk.artium.BuildConfig
import com.konkuk.artium.data.api.ArchiveService
import com.konkuk.artium.data.api.CommunityService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 1. Logging Interceptor 제공 (디버깅용)
    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        val interceptor = HttpLoggingInterceptor { message -> Log.d("OkHttp", message) }
        interceptor.level = HttpLoggingInterceptor.Level.BODY
        return interceptor
    }

    // 2. AuthInterceptor 제공 (TokenManager는 Hilt가 주입해줌)
    @Provides
    fun provideAuthInterceptor(tokenManager: TokenManager): AuthInterceptor {
        return AuthInterceptor(tokenManager)
    }

    // 3. OkHttpClient 제공 (인터셉터 등록)
    @DataNetwork // Data Network용 Qualifier
    @Provides
    @Singleton
    fun provideDataOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: AuthInterceptor // AuthInterceptor 주입
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .readTimeout(10, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor) // 토큰 인터셉터 추가
            .build()
    }


    // 4. Data Network Retrofit 인스턴스 제공
    @DataNetwork
    @Provides
    @Singleton
    fun provideDataRetrofit(
        // OkHttpClient를 주입받아 사용하도록 수정
        @DataNetwork okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.DATA_URL)
            .client(okHttpClient) // OkHttpClient 연결
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 5. ArchiveService 제공
    @Provides
    @Singleton
    fun provideArchiveService(@DataNetwork retrofit: Retrofit): ArchiveService =
        retrofit.create(ArchiveService::class.java)

    // 6. CommunityService 제공
    @Provides
    @Singleton
    fun provideCommunityService(@DataNetwork retrofit: Retrofit): CommunityService =
        retrofit.create(CommunityService::class.java)
}