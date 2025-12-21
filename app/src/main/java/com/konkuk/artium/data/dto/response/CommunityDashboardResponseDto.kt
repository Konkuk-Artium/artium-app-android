package com.konkuk.artium.data.dto.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- 1. 대시보드 리스트 항목 DTO 정의 ---

// 인기글 및 자유게시판 항목 (id, title, like, comment)
@Serializable
data class PopularItemDto(
    val id: Int? = null,
    val title: String? = null,
    val like: Int? = null,
    // JSON의 "comment" 필드를 Kotlin의 commentCount로 매핑
    @SerialName("comment")
    val commentCount: Int? = null
)

// Q&A 항목 (id, title, comment)
@Serializable
data class QnaItemDto(
    val id: Int? = null,
    val title: String? = null,
    // JSON의 "comment" 필드를 Kotlin의 commentCount로 매핑
    @SerialName("comment")
    val commentCount: Int? = null
)

@Serializable
data class FreeItemDto(
    val id: Int? = null,
    val title: String? = null,
    val like: Int? = null,
    @SerialName("comment")
    val commentCount: Int? = null
)


// --- 2. 대시보드 응답 데이터 DTO 정의 ---

// 백엔드 JSON의 "data" 필드 내부 구조
@Serializable
data class CommunityDashboardResponseDto(
    val popular: List<PopularItemDto>,
    val qna: List<QnaItemDto>,
    val free: List<FreeItemDto>
)

@Serializable
data class ExploreArchiveDto(
    @SerializedName("archive_id") val archiveId: Int,
    @SerializedName("product_id") val productId: Int,
    val title: String,
    val thumbnail: String,
    val rating: Int,
    @SerializedName("view_date") val viewDate: String
)


@Serializable
data class ExploreArchiveResponse(
    val success: Boolean,
    val error: String?,
    val data: List<ExploreArchiveDto>,
    val message: String?
)