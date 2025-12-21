package com.konkuk.artium.data.dto.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable


// 아카이브 글쓰기(POST /diary) 응답 데이터 DTO
data class ArchiveDetailResponseDto(
    val id: Long?,
    val product_id: Long?,
    val title: String?,
    val content: String?,
    val view_date: String?,
    val rating: Int?,
    val is_public: Boolean?,
    val product: ProductDto?,   // 반드시 ProductDto로 받아와야 함
    val images: List<ArchiveImageDto>?
)

data class ProductDto(
    val id: Long?,
    val title: String?,
    val thumbnail: String?
)
@Serializable
data class SelectableWorkItemDto(
    val productId: Int,
    val title: String,
    val viewDate: String
)

@Serializable
data class SelectableWorksResponseDto(
    val list: List<SelectableWorkItemDto>
)

data class ArchiveImageDto(
    @SerializedName("img_url") val img_url: String?,
    @SerializedName("img_order") val img_order: Int?
)
/**
 * 글쓰기 화면 드롭다운에 표시할 '선택 가능한 예매 내역/작품' 응답 항목 DTO
 */
@Serializable
data class SelectableWorkDto(
    @SerializedName("product_id") val productId: Long,
    @SerializedName("title") val title: String,
    @SerializedName("view_date") val viewDate: String // 예매 내역에 포함된 관람 날짜 (ISO 형식)
)

/**
 * 선택 가능한 작품 목록을 담는 Wrapper DTO (API 응답 구조에 따라 필요)
 */
@Serializable
data class SelectableWorkListResponse(
    @SerializedName("list") val list: List<SelectableWorkDto>
)