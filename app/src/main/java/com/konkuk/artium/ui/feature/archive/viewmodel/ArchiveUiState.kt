package com.konkuk.artium.ui.feature.archive.viewmodel

/**
 * 아카이브 전체 기능을 하나의 화면 상태(UiState)로 통합한 모델
 * - 목록
 * - 상세
 * - 글쓰기/수정
 */
data class ArchiveUiState(

    // ------------------------------
    // 🔹 공통 상태
    // ------------------------------
    val isLoading: Boolean = false,
    val error: String? = null,

    // ------------------------------
    // 🔹 1) 목록 화면 상태
    // ------------------------------
    val recentWorks: List<RecentWorkItem> = emptyList(),
    val myWorks: List<MyWorkItem> = emptyList(),

    // ------------------------------
    // 🔹 2) 상세 화면 상태
    // ------------------------------
    val detail: MyArtworkDetailUiState = MyArtworkDetailUiState(),

    // ------------------------------
    // 🔹 3) 글쓰기 / 수정 화면 상태
    // ------------------------------
    val selectableWorks: List<SelectableWorkItemUiModel> = emptyList(),
    val writingTitle: String = "",
    val writingSelectedWorkId: Long? = null,
    val writingSelectedWorkTitle: String = "작품 선택",
    val writingSelectedViewDate: String = "날짜 선택",
    val writingRating: Float = 0f,
    val writingReview: String = "",
    val writingIsPublic: Boolean = true,
    val writingIsSaving: Boolean = false,
    // thumbnail 추가
    val writingSelectedThumbnailUrl: String = "",
    val editingWorkId: Int = -1,
)

data class RecentWorkItem(
    val id: Long = 0L,
    val title: String = "",
    val imageUrl: String = "",
    val rating: Float = 0f
)

data class MyWorkItem(
    val id: Long = 0L,
    val title: String = "",
    val thumbnailUrl: String = "",
    val date: String = "",
    val rating: Float = 0f
)

data class MyArtworkDetailUiState(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val viewDate: String = "",
    val rating: Float = 0f,
    val images: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val thumbnail: String = ""
)

data class SelectableWorkItemUiModel(
    val id: Int,
    val title: String,
    val viewDate: String,
    val thumbnailUrl: String = ""
)
