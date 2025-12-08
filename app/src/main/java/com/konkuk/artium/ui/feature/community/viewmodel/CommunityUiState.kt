package com.konkuk.artium.ui.feature.community.viewmodel

import android.util.Log
import com.konkuk.artium.data.dto.response.CommunityItemDto
import java.time.Instant
import java.time.ZonedDateTime

// ----------------------------------------------------
// A. 목록 항목의 UI 모델 (CommunityItemUiModel)
// ----------------------------------------------------
data class CommunityItemUiModel(
    val id: Int,
    val title: String,
    val content: String,
    val category: String,
    val createdAt: String,
    val commentCount: Int,
    val author: String,
    val likeCount: Int? = null
)

data class ExploreArchiveItem(
    val archiveId: Int,
    val productId: Int,
    val title: String,
    val thumbnailUrl: String,
    val rating: Int,
    val formattedDate: String
)



// ----------------------------------------------------
// B. 커뮤니티 메인 화면 상태 정의 (CommunityUiState)
// ----------------------------------------------------
data class CommunityUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val popularList: List<DashboardItemUiModel> = emptyList(),
    val qnaList: List<DashboardItemUiModel> = emptyList(),
    val freeList: List<DashboardItemUiModel> = emptyList(),
    // Q&A와 자유게시판 목록 상태는 ListUiState로 분리하여 ViewModel에서 관리
    val posts: List<CommunityItemUiModel> = emptyList(),
    val exploreList: List<ExploreArchiveItem> = emptyList()// 기존 게시물 목록 조회 로직을 위한 필드
)

// ----------------------------------------------------
// C. 목록 화면 상태 정의 (QnaListUiState / FreeListUiState)
// ----------------------------------------------------
data class QnaPostUiModel(
    val id: Int?,
    val title: String,
    val timeAgo: String,
    val author: String = "익명",
    val commentCount: Int
)
// B. 화면 전체 상태
data class QnaListUiState(
    val isLoading: Boolean = false,
    val posts: List<QnaPostUiModel> = emptyList(),
    val error: String? = null
)

data class CommunityListState( // QnaListUiState가 이 이름으로 통합
    val isLoading: Boolean = false,
    val posts: List<QnaPostUiModel> = emptyList(), // QnaPostUiModel 사용
    val error: String? = null
)

// ----------------------------------------------------
// D. 상세 화면 상태 정의 (PostDetailUiState)
// ----------------------------------------------------
data class PostDetailUiState(
    val isLoading: Boolean = false,
    val error: String? = null,

    val id: Int = 0,
    val title: String = "",
    val content: String = "",
    val category: String = "",
    val author: String = "익명",
    val createdAt: String = "",
    val likeCount: Int = 0,
    val commentCount: Int = 0,

    val comments: List<CommentUiModel> = emptyList(),
    val isMine: Boolean = false    // 상세에서 edit 버튼 표시할 때 필요
)

data class CommentUiModel(
    val commentId: Int,
    val writer: String,
    val content: String,
    val createdAt: String,
    val writerId: String,
    val isMine: Boolean = false // 본인 댓글 여부 추가
)

// ----------------------------------------------------
// 글쓰기 작업 상태 정의 (WritingState)
// ----------------------------------------------------
data class WritingState(
    val isSaving: Boolean = false, // 글 작성 중 여부 (로딩 상태)
    val error: String? = null,    // 글 작성 실패 시 에러 메시지
    val successPostId: Int? = null // 작성 성공 시 반환된 ID (선택 사항, 콜백으로 처리 가능)
)


// ----------------------------------------------------
// E. DTO -> UI Model 변환 로직
// ----------------------------------------------------
private val EMPTY_COMMUNITY_ITEM = CommunityItemUiModel(
    id = 0,
    title = "",
    content = "",
    category = "",
    createdAt = "",
    commentCount = 0,
    author = "익명",
    likeCount = 0
)

fun List<CommunityItemUiModel>?.safeGet(index: Int): CommunityItemUiModel {
    return this?.getOrNull(index) ?: EMPTY_COMMUNITY_ITEM
}



fun CommunityItemDto.toQnaPostUiModel(): QnaPostUiModel {
    val created = this.created_at ?: ""
    val timeAgoString = if (created.isNotBlank()) {
        convertIso8601ToTimeAgo(created)
    } else {
        "날짜 정보 없음"
    }
    return QnaPostUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        timeAgo = timeAgoString,
        author = "익명",
        commentCount = this.comment_count ?: 0
    )
}

fun convertIso8601ToTimeAgo(iso8601String: String): String {
    if (iso8601String.isNullOrEmpty()) {
        return "시간 정보 없음"
    }

    val targetMillis = try {
        ZonedDateTime.parse(iso8601String).toInstant().toEpochMilli()

    } catch (e: Exception) {
        try {
            Instant.parse(iso8601String).toEpochMilli()
        } catch (e2: Exception) {
            Log.e("TIME_CONVERT_FAIL", "날짜 파싱 최종 실패: $iso8601String", e2)
            return "시간 형식 오류"
        }
    }
    val now = System.currentTimeMillis()
    val diff = now - targetMillis

    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        seconds < 60 -> "방금 전"
        minutes < 60 -> "${minutes}분 전"
        hours < 24 -> "${hours}시간 전"
        else -> "${days}일 전"
    }
}

