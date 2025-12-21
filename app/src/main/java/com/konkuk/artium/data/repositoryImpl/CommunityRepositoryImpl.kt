package com.konkuk.artium.data.repositoryImpl

import android.util.Log
import com.konkuk.artium.data.api.CommunityService
import com.konkuk.artium.data.di.TokenManager
import com.konkuk.artium.data.dto.mapper.toDashboardUiModel
import com.konkuk.artium.data.dto.mapper.toUiModel
import com.konkuk.artium.data.dto.request.CommentWriteRequestDto
import com.konkuk.artium.data.dto.request.CommunityEditRequestDto
import com.konkuk.artium.data.dto.request.CommunityPostRequestDto
import com.konkuk.artium.data.dto.response.CommentWriteData
import com.konkuk.artium.data.dto.response.CommunityDetailResponseDto
import com.konkuk.artium.data.dto.response.CommunityItemDto
import com.konkuk.artium.data.dto.response.CommunityListResponseDto
import com.konkuk.artium.data.repository.CommunityRepository
import com.konkuk.artium.ui.feature.community.viewmodel.CommunityDashboardUiModel
import com.konkuk.artium.ui.feature.community.viewmodel.ExploreArchiveItem
import javax.inject.Inject

//CommunityRepositoryImpl
class CommunityRepositoryImpl @Inject constructor(
    private val service: CommunityService,
    private val tokenManager: TokenManager
) : CommunityRepository {

    // 대시보드 데이터 조회 구현
    override suspend fun getCommunityDashboard(): CommunityDashboardUiModel {
        val response = service.getCommunityDashboard()
        val data = response.data ?: throw Exception("Community dashboard data is null.")

        // DTO 리스트를 UI Model 리스트로 변환
        val popular = data.popular.map { it.toDashboardUiModel() }
        val qna = data.qna.map { it.toDashboardUiModel() }
        val free = data.free.map { it.toDashboardUiModel() }


        return CommunityDashboardUiModel(
            popularList = popular,
            qnaList = qna,
            freeList = free
        )
    }
    override suspend fun getExploreArchives(): List<ExploreArchiveItem> {
        val response = service.getExploreArchives()
        Log.d("API_CHECK", "API result: ${response.data}")
        return response.data.map {
            Log.d("MAP_CALL", "Mapping: $it")
            it.toUiModel() }
    }

    // Q&A 목록 구현
    override suspend fun getQnaList(page: Int, limit: Int): CommunityListResponseDto {
        val response = service.getCommunityList(page, limit, "Q&A")
        return response.data ?: throw Exception("Q&A List data is null.")
    }

    // 자유게시판 목록 구현
    override suspend fun getFreeList(page: Int, limit: Int): CommunityListResponseDto {
        val response = service.getCommunityList(page, limit, "자유게시판")
        return response.data ?: throw Exception("Free List data is null.")
    }


    // 글쓰기 기능 구현
    override suspend fun write(dto: CommunityPostRequestDto): CommunityDetailResponseDto {
        val response = service.write(dto)

        // 데이터가 없거나 서버 응답이 실패하면 예외 발생
        return response.data ?: throw Exception(response.message ?: "작성 실패")
    }

    override suspend fun getList(): List<CommunityItemDto> {
        val response = service.getList()
        return response.data?.list ?: emptyList()
    }

    override suspend fun getDetail(id: Int): CommunityDetailResponseDto {
        return service.getPostDetail(id).data ?: throw Exception("No data")
    }

    override suspend fun update(id: Int, dto: CommunityEditRequestDto): CommunityDetailResponseDto {
        val response = service.update(id, dto)
        return response.data ?: throw Exception("수정 실패")
    }

    override suspend fun delete(id: Int) {
        service.delete(id)
    }

    override suspend fun writeComment(id: Long, content: String): CommentWriteData {
        val response = service.writeComment(
            id,
            CommentWriteRequestDto(content)
        )

        return response.data
    }

    override suspend fun deleteComment(commentId: Long) {
        val response = service.deleteComment(commentId)

        if (response.success.not()) {
            throw Exception(response.error ?: "댓글 삭제 실패")
        }

        Log.d("COMMENT_DELETE", "삭제 성공: ${response.data?.message}")
    }

    override fun getTokenManager(): TokenManager = tokenManager
}