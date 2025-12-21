package com.konkuk.artium.data.dto.mapper

import com.konkuk.artium.data.dto.response.FreeItemDto
import com.konkuk.artium.data.dto.response.PopularItemDto
import com.konkuk.artium.data.dto.response.QnaItemDto
import com.konkuk.artium.ui.feature.community.viewmodel.DashboardItemUiModel

// 1. PopularItemDto -> DashboardItemUiModel
fun PopularItemDto.toDashboardUiModel(): DashboardItemUiModel {
    return DashboardItemUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        commentCount = this.commentCount ?: 0,
        likeCount = this.like ?: 0
    )
}

// 2. QnaItemDto -> DashboardItemUiModel
fun QnaItemDto.toDashboardUiModel(): DashboardItemUiModel {
    return DashboardItemUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        commentCount = this.commentCount ?: 0,
        likeCount = null
    )
}

// 3. FreeItemDto -> DashboardItemUiModel
fun FreeItemDto.toDashboardUiModel(): DashboardItemUiModel {
    return DashboardItemUiModel(
        id = this.id ?: 0,
        title = this.title.orEmpty(),
        commentCount = this.commentCount ?: 0,
        likeCount = this.like ?: 0
    )
}
