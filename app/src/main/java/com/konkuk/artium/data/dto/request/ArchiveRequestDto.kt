package com.konkuk.artium.data.dto.request

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

// 아카이브 글쓰기(POST /diary) 요청 DTO
@Serializable
data class ArchiveRequestDto(
    // Long 또는 Int는 서버 스펙에 따라 맞춰주세요. 여기서는 Long으로 정의합니다.
    @SerializedName("product_id") val productId: Long,
    @SerializedName("title") val title: String,
    @SerializedName("content") val content: String,
    @SerializedName("view_date") val viewDate: String, // yyyymmddTHHMMSSZ 형식
    @SerializedName("rating") val rating: Int,
    @SerializedName("is_public") val isPublic: Boolean,

    // 이미지는 필수가 아닐 수 있으므로 List를 Nullable로 처리합니다.
    @SerializedName("images") val images: List<ArchiveImageRequestDto>? = null
)

// 아카이브 이미지 요청 DTO
@Serializable
data class ArchiveImageRequestDto(
    @SerializedName("img_url") val imgUrl: String,
    @SerializedName("img_order") val imgOrder: Int
)