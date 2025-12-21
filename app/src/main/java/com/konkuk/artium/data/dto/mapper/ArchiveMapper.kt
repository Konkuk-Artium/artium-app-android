package com.konkuk.artium.data.dto.mapper

import android.util.Log
import com.konkuk.artium.data.dto.response.ArchiveDetailResponseDto
import com.konkuk.artium.data.dto.response.ArchiveResponseDto
import com.konkuk.artium.data.dto.response.ExploreArchiveDto
import com.konkuk.artium.data.dto.response.SelectableWorkItemDto
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveUiState
import com.konkuk.artium.ui.feature.archive.viewmodel.MyArtworkDetailUiState
import com.konkuk.artium.ui.feature.archive.viewmodel.MyWorkItem
import com.konkuk.artium.ui.feature.archive.viewmodel.RecentWorkItem
import com.konkuk.artium.ui.feature.archive.viewmodel.SelectableWorkItemUiModel
import com.konkuk.artium.ui.feature.community.viewmodel.ExploreArchiveItem

// ------------------------------------------------------------
// 🔹 1. 상세 조회 DTO → 상세 UIState
// ------------------------------------------------------------
fun ArchiveDetailResponseDto.toUiState(): MyArtworkDetailUiState {
    return MyArtworkDetailUiState(
        id = id ?: 0L,
        title = title.orEmpty(),
        content = content.orEmpty(),
        viewDate = view_date.orEmpty(),
        rating = rating?.toFloat() ?: 0f,
        images = images?.map { it.img_url.orEmpty() } ?: emptyList(),
        thumbnail = product?.thumbnail.orEmpty()
    )
}

// ------------------------------------------------------------
// 🔹 2. 목록 DTO → RecentWorkItem
// ------------------------------------------------------------
fun ArchiveResponseDto.toRecentWorkItem(): RecentWorkItem {
    return RecentWorkItem(
        id = id,
        title = title,
        imageUrl = imageUrl,
        rating = rating
    )
}

// ------------------------------------------------------------
// 🔹 3. 목록 DTO → MyWorkItem
// ------------------------------------------------------------
fun ArchiveResponseDto.toMyWorkItem(): MyWorkItem {
    return MyWorkItem(
        id = id,
        title = title,
        thumbnailUrl = imageUrl,
        date = "",
        rating = rating
    )
}

// ------------------------------------------------------------
// 🔹 4. SelectableWorkItemDto → UI 모델
// ------------------------------------------------------------
fun SelectableWorkItemDto.toUiModel() = SelectableWorkItemUiModel(
    id = productId,
    title = title,
    viewDate = viewDate.substringBefore("T").replace("-", ".")  // "2025.01.15"
)

// ------------------------------------------------------------
// 🔹 5. ArchiveDetailResponseDto → ArchiveUiState의 글쓰기 영역 상태 초기화
// ------------------------------------------------------------
fun ArchiveDetailResponseDto.toWritingUiState(
    selectableWorks: List<SelectableWorkItemUiModel>
): ArchiveUiState {

    // 선택된 작품 찾기
    val selected = selectableWorks.find { it.id == (this.product_id?.toInt() ?: -1) }

    // 날짜 포맷팅
    val formattedDate = this.view_date
        ?.substringBefore("T")
        ?.replace("-", ".")
        .orEmpty()

    return ArchiveUiState(
        // 기존 UI State 기본값들은 ViewModel에서 merge 해줌
        writingTitle = this.title.orEmpty(),
        writingReview = this.content.orEmpty(),
        writingRating = this.rating?.toFloat() ?: 0f,
        writingSelectedWorkId = this.product_id?.toLong(),
        writingSelectedWorkTitle = selected?.title ?: this.title.orEmpty(),
        writingSelectedViewDate = formattedDate,
        writingIsPublic = this.is_public ?: true,
        selectableWorks = selectableWorks,
    )
}

fun ExploreArchiveDto.toUiModel(): ExploreArchiveItem {
    Log.d("MAPPER_CHECK", "Mapping DTO: $this")
    return ExploreArchiveItem(
        archiveId = archiveId,
        productId = productId,
        title = title,
        thumbnailUrl = thumbnail,
        rating = rating,
        formattedDate = viewDate.substringBefore("T").replace("-", ".")
    )
}






