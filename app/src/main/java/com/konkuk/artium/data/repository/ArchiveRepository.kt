package com.konkuk.artium.data.repository

import com.konkuk.artium.data.dto.request.ArchiveRequestDto
import com.konkuk.artium.data.dto.response.ArchiveDetailResponseDto
import com.konkuk.artium.data.dto.response.BaseResponse
import com.konkuk.artium.data.dto.response.DiaryItemDto
import com.konkuk.artium.data.dto.response.MyArtworksResponseDto
import com.konkuk.artium.data.dto.response.RecentArtworkItemDto
import com.konkuk.artium.data.dto.response.SelectableWorkItemDto

interface ArchiveRepository {
    /**
     * 글쓰기 화면에서 드롭다운에 표시할 작품 목록을 가져옵니다.
     * DTO를 UI 모델로 변환하여 반환합니다.
     */
  //  suspend fun getSelectableWorks(): List<SelectableWorkUiModel>
    suspend fun getArchiveMain(): List<RecentArtworkItemDto>


    // /archive/my (페이징 내 작품 목록)
    suspend fun getMyArtworks(page: Int = 1, limit: Int = 3): MyArtworksResponseDto

    suspend fun getArchiveDetail(id: Int): ArchiveDetailResponseDto

    suspend fun postArchive(body: ArchiveRequestDto): ArchiveDetailResponseDto

    // 글 수정 함수 추가
    suspend fun updateArchive(id: Int, body: ArchiveRequestDto): ArchiveDetailResponseDto
    suspend fun deleteDiary(id: Int): BaseResponse<Any>
    suspend fun getSelectableWorks(): List<SelectableWorkItemDto>

    suspend fun getAllViewedDiaries(): List<DiaryItemDto>


}
