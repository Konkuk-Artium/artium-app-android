package com.konkuk.artium.data.dto.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// CommunityDetialResponseDto.kt

// 전체 목록 조회 item
@Serializable
data class CommunityItemDto(
    @SerialName("post_id") val id: Int?,
    val title: String?,
    val content: String,
    val category: String,
    @SerialName("user_id") val userId: String?,
    @SerialName("view_count") val viewCount: Int?,
    val created_at: String,// ISO 8601 String
    @SerialName("updated_at") val updatedAt: String? = null,
    val comment_count: Int,
    val like_count: Int? = null,
)

// 전체 목록 wrapper (서버에서 list 로 내려줌)
@Serializable
data class CommunityListResponseDto(
    val list: List<CommunityItemDto>
)

// 상세 조회
@Serializable
data class CommunityDetailResponseDto(
    @SerialName("post_id") val post_id: Int? = null,
    val id: Int? = null,
    val title: String,
    val content: String,
    val category: String,
    val comments: List<CommentDto>,

    @SerialName("comment_count") val commentCount: Int? = null,
    val user_id: String? = null,
    val created_at: String,
    @SerialName("updated_at") val updatedAt: String? = null,
    val like_count: Int? = null,
)


// 댓글 DTO
@Serializable
data class CommentDto(
    @SerialName("id") val id: Int,
    @SerialName("community_id") val communityId: Int,
    @SerialName("user_id") val user_id: String,
    @SerialName("content") val content: String,
    @SerialName("created_at") val created_at: String,
    @SerialName("is_deleted") val isDeleted: Boolean = false,
    @SerialName("updated_at") val updatedAt: String? = null,
    // 필요하면 추가
    val writer: String? = null
)


// 댓글 작성 응답

@Serializable
data class CommentWriteResponse(
    val success: Boolean,
    val error: String,
    val data: CommentWriteData,
    val message: String
)

@Serializable
data class CommentWriteData(
    val id: Int,
    @SerialName("community_id") val communityId: Int,
    @SerialName("user_id") val userId: String,
    val content: String,
    @SerialName("is_deleted") val isDeleted: Boolean,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String
)


@Serializable
data class CommentDeleteResponse(
    val message: String
)

@Serializable
data class CommentResponseDto(
    val commentId: Int,
    val content: String,
    val created_at: String,
    val writer: String
)

@Serializable
data class QnaListResponseDto(
    val list: List<CommunityItemDto>,
    val total: Int,
    val page: Int,
    val limit: Int,
    @SerialName("total_pages") val totalPages: Int
)
