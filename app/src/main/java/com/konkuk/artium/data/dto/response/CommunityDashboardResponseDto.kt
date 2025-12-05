package com.konkuk.artium.data.dto.response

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

// 자유게시판 항목은 PopularItemDto와 구조가 같으므로 typealias로 재사용
typealias FreeItemDto = PopularItemDto


// --- 2. 대시보드 응답 데이터 DTO 정의 ---

// 백엔드 JSON의 "data" 필드 내부 구조
@Serializable
data class CommunityDashboardResponseDto(
    val popular: List<PopularItemDto>,
    val qna: List<QnaItemDto>,
    val free: List<FreeItemDto>
)