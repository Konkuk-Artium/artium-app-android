package com.konkuk.artium.data.repository

import com.konkuk.artium.data.di.TokenManager
import com.konkuk.artium.data.dto.request.CommunityEditRequestDto
import com.konkuk.artium.data.dto.request.CommunityPostRequestDto
import com.konkuk.artium.data.dto.response.CommentResponseDto
import com.konkuk.artium.data.dto.response.CommunityDetailResponseDto
import com.konkuk.artium.data.dto.response.CommunityItemDto
import com.konkuk.artium.data.dto.response.CommunityListResponseDto
import com.konkuk.artium.ui.feature.community.viewmodel.CommunityDashboardUiModel
import com.konkuk.artium.ui.feature.community.viewmodel.ExploreArchiveItem

//CommunityRepository
interface CommunityRepository {
    // 커뮤니티 대시보드 데이터 조회
    suspend fun getCommunityDashboard(): CommunityDashboardUiModel
    suspend fun getExploreArchives(): List<ExploreArchiveItem>
    suspend fun write(dto: CommunityPostRequestDto): CommunityDetailResponseDto
    suspend fun getList(): List<CommunityItemDto>
    suspend fun getDetail(id: Int): CommunityDetailResponseDto
    suspend fun update(id: Int, dto: CommunityEditRequestDto): CommunityDetailResponseDto
    suspend fun delete(id: Int)
    fun getTokenManager(): TokenManager
    // Q&A 목록 조회 (이제 구현체에서 구현됨)
    suspend fun getQnaList(page: Int = 1, limit: Int = 20): CommunityListResponseDto

    // 자유게시판 목록 조회
    suspend fun getFreeList(page: Int = 1, limit: Int = 20): CommunityListResponseDto
    suspend fun writeComment(id: Long, content: String): CommentResponseDto
    suspend fun deleteComment(commentId: Long)
}

