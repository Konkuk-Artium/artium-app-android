package com.konkuk.artium.data.repositoryImpl

import com.konkuk.artium.data.api.ArchiveService
import com.konkuk.artium.data.di.TokenManager
import com.konkuk.artium.data.dto.request.ArchiveRequestDto
import com.konkuk.artium.data.dto.response.ArchiveDetailResponseDto
import com.konkuk.artium.data.dto.response.BaseResponse
import com.konkuk.artium.data.dto.response.DiaryItemDto
import com.konkuk.artium.data.dto.response.MyArtworksResponseDto
import com.konkuk.artium.data.dto.response.RecentArtworkItemDto
import com.konkuk.artium.data.dto.response.SelectableWorkItemDto
import com.konkuk.artium.data.repository.ArchiveRepository
import javax.inject.Inject

// 2. UI Model 클래스 경로 (이번에 확인된 'viewmodel' 패키지 경로)
class ArchiveRepositoryImpl @Inject constructor(
    private val service: ArchiveService,
    private val tokenManager: TokenManager
) : ArchiveRepository {

    /**
     * ▣ 전체 리스트 조회
     * 서버에서 주는 data.list -> ArchiveItemDto 리스트
     * 각 아이템을 간단한 UI용 ArchiveResponseDto로 변환
     */
//    override suspend fun getArchiveList(): List<ArchiveResponseDto> {
//        val response = service.getArchiveList()
//
//        // ① list 꺼내기
//        val dtoList = response.data?.list ?: emptyList()
//
//        // ② 리스트 화면용 DTO로 변환
//        return dtoList.map { it.toUiModel() }
//    }
    override suspend fun getArchiveMain(): List<RecentArtworkItemDto> {
        val response = service.getArchiveMain()
        return response.data ?: emptyList()
    }
    override suspend fun getAllViewedDiaries(): List<DiaryItemDto> {
        val response = service.getAllViewedDiaries()
        return response.data?.items ?: emptyList()
    }


    /**
     * ▣ 상세 조회
     * 상세는 ArchiveDetailResponseDto 그대로 반환!
     * (이미지 리스트, 내용, 날짜, rating 다 들어있음)
     */
    override suspend fun getArchiveDetail(id: Int): ArchiveDetailResponseDto {
        val response = service.getArchiveDetail(id)
        return response.data ?: throw Exception("상세 데이터 없음")
    }

    override suspend fun getMyArtworks(page: Int, limit: Int): MyArtworksResponseDto {
        val response = service.getMyArtworks(page, limit)
        return response.data ?: MyArtworksResponseDto(emptyList(), 0, 1, limit, 1)
    }

    /**
     * ▣ 글 작성
     * 작성 성공 후 서버는 상세 정보를 돌려줌 → ArchiveDetailResponseDto
     */
    override suspend fun postArchive(body: ArchiveRequestDto): ArchiveDetailResponseDto {
        val token = tokenManager.getAccessToken()
            ?: throw Exception("토큰 없음")

        val auth = "Bearer $token"

        val response = service.postArchive(auth, body)
        return response.data ?: throw Exception("저장 성공했으나 데이터 없음")
    }

    override suspend fun deleteDiary(id: Int): BaseResponse<Any> {
        return service.deleteDiary(id)
    }


    /**
     * ▣ 선택 가능한 작품 목록 조회
     * 서버에서 받은 DTO 리스트를 UI 모델로 변환하여 반환
     */
    override suspend fun getSelectableWorks(): List<SelectableWorkItemDto> {
        val response = service.getSelectableWorks()
        return response.data?.list ?: emptyList()
    }

    /**
     * ▣ 글 수정 (PATCH)
     */
    override suspend fun updateArchive(id: Int, body: ArchiveRequestDto): ArchiveDetailResponseDto {

        val token = tokenManager.getAccessToken()
            ?: throw Exception("토큰 없음")
        val auth = "Bearer $token"

        val response = service.updateArchive(id, body)
        return response.data ?: throw Exception("수정 성공했으나 데이터 없음")
    }


}
