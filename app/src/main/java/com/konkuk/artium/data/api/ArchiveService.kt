package com.konkuk.artium.data.api

import com.konkuk.artium.data.dto.request.ArchiveRequestDto
import com.konkuk.artium.data.dto.response.ArchiveDetailResponseDto
import com.konkuk.artium.data.dto.response.ArchiveListResponse
import com.konkuk.artium.data.dto.response.ArchiveMainResponseDto
import com.konkuk.artium.data.dto.response.BaseResponse
import com.konkuk.artium.data.dto.response.DiaryAllResponseDto
import com.konkuk.artium.data.dto.response.MyArtworksResponseDto
import com.konkuk.artium.data.dto.response.SelectableWorksResponseDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ArchiveService {

    // 1. 아카이브 메인 화면 (최근 본 작품 + My Artworks)
    @GET("archive/main")
    suspend fun getArchiveMain(): ArchiveMainResponseDto

    // 2. My Artworks 목록 전체 조회 (페이지네이션 적용)
    @GET("archive/my")
    suspend fun getMyArtworks(
        @retrofit2.http.Query("page") page: Int,
        @retrofit2.http.Query("limit") limit: Int = 10
    ): BaseResponse<MyArtworksResponseDto>// My Artworks는 리스트를 반환

    // 목록 조회
    @GET("diary")
    suspend fun getArchiveList(): BaseResponse<ArchiveListResponse>
    // 목록 조회
    @GET("/diary/all")
    suspend fun getAllViewedDiaries(): BaseResponse<DiaryAllResponseDto>

    // 상세 조회
    @GET("diary/{id}")
    suspend fun getArchiveDetail(
        @Path("id") id: Int
    ): BaseResponse<ArchiveDetailResponseDto>

    // 글 쓰기
    @POST("diary")
    suspend fun postArchive(
        @Header("Authorization") auth: String,
        @Body body: ArchiveRequestDto
    ): BaseResponse<ArchiveDetailResponseDto>

    // 글 수정 API
    @PATCH("diary/{id}")
    suspend fun updateArchive(
        @Path("id") id: Int,
        @Body body: ArchiveRequestDto
    ): BaseResponse<ArchiveDetailResponseDto>

    // 관람일기 삭제 API
    @DELETE("diary/{id}")
    suspend fun deleteDiary(
        @Path("id") id: Int
    ): BaseResponse<Any>


    @GET("archive/selectable-works")
    suspend fun getSelectableWorks(): BaseResponse<SelectableWorksResponseDto>

}