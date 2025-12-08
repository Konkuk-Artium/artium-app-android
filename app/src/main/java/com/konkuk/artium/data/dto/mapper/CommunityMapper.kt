package com.konkuk.artium.data.dto.mapper

import com.konkuk.artium.data.dto.response.CommentDto
import com.konkuk.artium.data.dto.response.CommunityDetailResponseDto
import com.konkuk.artium.data.dto.response.CommunityItemDto
import com.konkuk.artium.ui.feature.community.viewmodel.CommentUiModel
import com.konkuk.artium.ui.feature.community.viewmodel.CommunityItemUiModel
import com.konkuk.artium.ui.feature.community.viewmodel.PostDetailUiState
import com.konkuk.artium.ui.feature.community.viewmodel.QnaPostUiModel
import com.konkuk.artium.ui.feature.community.viewmodel.convertIso8601ToTimeAgo

// CommunityMapper.kt

// --- LIST MAPPERS (Existing logic, renamed for clarity) ---

// 4. General List Item DTO -> General UI Model 매퍼
// 참고: toGeneralUiModel도 시간이 뜨도록 하려면 다음과 같이 수정합니다.
fun CommunityItemDto.toGeneralUiModel(): CommunityItemUiModel {
    return CommunityItemUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        content = this.content.orEmpty(),
        category = this.category.orEmpty(),
        createdAt = convertIso8601ToTimeAgo(this.created_at),

        commentCount = this.comment_count ?: 0,
        author = this.userId.orEmpty(),
        likeCount = this.like_count ?: 0,
    )
}

// 5. Q&A 목록 조회 DTO -> QnaPostUiModel 매퍼 (Used in loadQnaList)
fun CommunityItemDto.toQnaPostUiModel(): QnaPostUiModel {


    val timeAgoString = convertIso8601ToTimeAgo(this.created_at)

    return QnaPostUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        timeAgo = timeAgoString,
        author = "익명",
        commentCount = this.comment_count ?: 0
    )
}


// 6. 상세 게시글 DTO -> UI State 매퍼
fun CommunityDetailResponseDto.toUiState(currentUserId: String) = PostDetailUiState(
    id = this.id ?: 0,
    title = title,
    content = content,
    category = category,

    createdAt = if (this.created_at.isNullOrBlank()) {
        "시간 정보 없음"
    } else {
        convertIso8601ToTimeAgo(this.created_at)
    },
    // author 필드가 DTO에 명시되지 않았으므로 임시 처리
    author = "익명",
    commentCount = comments.size,

    // 댓글 리스트 매핑 로직 변경: toUiModel 확장 함수 사용
    comments = comments.map {
        it.toUiModel(currentUserId) // currentUserId를 전달하여 변환
    },
    isMine = this.user_id == currentUserId
)

/** 7. 댓글 DTO -> UI Model 매퍼 */
// currentUserId: 현재 로그인한 사용자의 ID (ViewModel에서 전달받음)
fun CommentDto.toUiModel(currentUserId: String): CommentUiModel {
    // 1. 시간 변환 (기존에 정의된 convertIso8601ToTimeAgo 함수 사용)
    val timeAgoString = convertIso8601ToTimeAgo(this.created_at)

    // 2. 작성자 이름 처리 (writer가 null이면 user_id를, 그것도 없으면 "익명" 처리)
    val author = when {
        // 1. writer 필드가 존재하고 비어있지 않다면 그것을 사용
        !this.writer.isNullOrBlank() -> this.writer

        // 2. writer가 없고 user_id만 있다면, "익명" 처리 (혹은 user_id 일부를 사용)
        else -> "익명"
    }
    val commentWriterId = this.user_id.orEmpty()

    return CommentUiModel(
        commentId = this.commentId,
        writer = author,
        content = this.content,
        createdAt = timeAgoString, // 'X분 전' 적용
        writerId = commentWriterId,
        // 3. isMine 계산: 댓글 작성자 ID와 현재 사용자 ID를 비교
        isMine = commentWriterId.isNotBlank() && commentWriterId == currentUserId
    )
}