package com.konkuk.artium.data.dto.response

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

//==============================================
// Archive Main Dashboard (/archive/main) 관련 DTO
//==============================================

@Serializable
data class ArchiveMainResponseDto(
    @SerializedName("success") val success: Boolean,
    @SerializedName("error") val error: String,
    @SerializedName("data") val data: List<RecentArtworkItemDto>?

)


// 최근 본 작품 항목 (작품 정보만 포함)
@Serializable
data class RecentArtworkItemDto(
    @SerializedName("product_id") val productId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("thumbnail") val thumbnailUrl: String,
    @SerializedName("view_date") val viewDate: String
)

@Serializable
data class MyArtworksResponseDto(
    @SerializedName("items") val items: List<MyArtworkItemDto>,
    @SerializedName("total") val total: Int,
    @SerializedName("page") val page: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("total_pages") val totalPages: Int
)


// My Artworks 항목
@Serializable
data class MyArtworkItemDto(
    @SerializedName("id") val id: Int,
    @SerializedName("product_id") val productId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("view_date") val viewDate: String,
    @SerializedName("thumbnail") val thumbnailUrl: String
)
