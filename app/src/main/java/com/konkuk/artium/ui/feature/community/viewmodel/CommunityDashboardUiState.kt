package com.konkuk.artium.ui.feature.community.viewmodel

import com.konkuk.artium.data.dto.response.PopularItemDto
import com.konkuk.artium.data.dto.response.QnaItemDto

// CommunityDashboardUiModel.kt

// ----------------------------------------------------
// A. 각 게시물 항목의 UI 모델
// ----------------------------------------------------
data class DashboardItemUiModel(
    val id: Int,
    val title: String,
    val commentCount: Int,
    val likeCount: Int? = null
)

// ----------------------------------------------------
// 빈 게시글 상태를 나타내는 상수
// ----------------------------------------------------

fun List<DashboardItemUiModel>.safeDashboardGet(index: Int): DashboardItemUiModel? {
    return this.getOrNull(index)
}



// ----------------------------------------------------
// B. 대시보드 화면 전체 상태 (Repository 반환 타입)
// ----------------------------------------------------
data class CommunityDashboardUiModel(
    val popularList: List<DashboardItemUiModel>,
    val qnaList: List<DashboardItemUiModel>,
    val freeList: List<DashboardItemUiModel>
)

// ----------------------------------------------------
// C. DTO to UI Model Mapper
// ----------------------------------------------------

// Popular/Free Item DTO를 UI Model로 변환
fun PopularItemDto.toUiModel(): DashboardItemUiModel {
    return DashboardItemUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        commentCount = this.commentCount ?: 0,
        likeCount = this.like ?: 0
    )
}

// Qna Item DTO를 UI Model로 변환
fun QnaItemDto.toUiModel(): DashboardItemUiModel {
    return DashboardItemUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        commentCount = this.commentCount ?: 0,
        likeCount = null // Q&A는 좋아요가 없으므로 null
    )
}