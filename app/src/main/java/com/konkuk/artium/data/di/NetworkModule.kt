package com.konkuk.artium.data.di

import com.konkuk.artium.BuildConfig
import com.konkuk.artium.data.api.ArchiveService
import com.konkuk.artium.data.api.CommunityService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 1. Data Network Retrofit 인스턴스 제공 (Qualifier 사용)
    @DataNetwork // ⚠️ Qualifier는 해당 Retrofit 인스턴스를 식별
    @Provides
    @Singleton
    fun provideDataRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.DATA_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 2. ArchiveService 제공 (중복 제거 및 Qualifier 사용)
    @Provides
    @Singleton
    fun provideArchiveService(
        // provideDataRetrofit이 제공하는 Retrofit 인스턴스를 요청합니다.
        @DataNetwork retrofit: Retrofit
    ): ArchiveService =
        retrofit.create(ArchiveService::class.java)

    // 3. CommunityService 제공
    @Provides
    @Singleton
    fun provideCommunityService(
        @DataNetwork retrofit: Retrofit
    ): CommunityService =
        retrofit.create(CommunityService::class.java)
}