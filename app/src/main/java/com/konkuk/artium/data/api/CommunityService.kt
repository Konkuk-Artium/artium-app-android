package com.konkuk.artium.data.api

import com.konkuk.artium.data.dto.request.CommentWriteRequestDto
import com.konkuk.artium.data.dto.request.CommunityEditRequestDto
import com.konkuk.artium.data.dto.request.CommunityPostRequestDto
import com.konkuk.artium.data.dto.response.BaseResponse
import com.konkuk.artium.data.dto.response.CommentDeleteResponse
import com.konkuk.artium.data.dto.response.CommentWriteResponse
import com.konkuk.artium.data.dto.response.CommunityDashboardResponseDto
import com.konkuk.artium.data.dto.response.CommunityDetailResponseDto
import com.konkuk.artium.data.dto.response.CommunityListResponseDto
import com.konkuk.artium.data.dto.response.ExploreArchiveResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CommunityService {

    // 커뮤니티 메인대시보드
    @GET("community/main/dashboard")
    suspend fun getCommunityDashboard(): BaseResponse<CommunityDashboardResponseDto>

    // 커뮤니티 아카이브 둘러보기
    @GET("/community/explore/archives")
    suspend fun getExploreArchives(): ExploreArchiveResponse
    //글쓰기
    @POST("community") // POST /community 경로로 가정
    suspend fun write(
        @Body body: CommunityPostRequestDto
    ): BaseResponse<CommunityDetailResponseDto>

    // getList도 BaseResponse를 사용한다고 가정
    @GET("community")
    suspend fun getList(): BaseResponse<CommunityListResponseDto>

    // getCommunityList의 반환 타입을 BaseResponse로 감싸서 Repository의 로직과 일치
    @GET("community")
    suspend fun getCommunityList(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
        @Query("category") category: String
    ): BaseResponse<CommunityListResponseDto>

    @GET("community/{id}")
    suspend fun getPostDetail(
        @Path("id") id: Int
    ): BaseResponse<CommunityDetailResponseDto>

    @PATCH("community/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body body: CommunityEditRequestDto
    ): BaseResponse<CommunityDetailResponseDto>

    @DELETE("community/{id}")
    suspend fun delete(
        @Path("id") id: Int
    ): BaseResponse<Unit>

    // 댓글 작성
    @POST("community/{id}/comment")
    suspend fun writeComment(
        @Path("id") postId: Long,
        @Body body: CommentWriteRequestDto
    ): CommentWriteResponse


    @DELETE("community/comment/{commentId}")
    suspend fun deleteComment(
        @Path("commentId") commentId: Long
    ): BaseResponse<CommentDeleteResponse>

}
