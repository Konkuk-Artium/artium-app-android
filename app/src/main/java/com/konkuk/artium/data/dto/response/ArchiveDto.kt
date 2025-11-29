package com.konkuk.artium.data.dto.response

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// 아카이브 탐색 목록의 각 항목 DTO
@Serializable
data class ArchiveItemDto(
    @SerialName("archive_id")
    val archiveId: Int,
    @SerialName("product_id")
    val productId: Int,
    val title: String,
    val thumbnail: String,
    val rating: Double,
    @SerialName("view_date")
    val viewDate: String // ISO 8601 형식 문자열
)