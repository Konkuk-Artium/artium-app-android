package com.konkuk.artium.ui.feature.archive.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.konkuk.artium.ui.theme.ArtiumTheme

data class RecentWorkUiItem(
    val id: Long,
    val title: String,
    val imageUrl: String,
    //val rating: Float
)

@Composable
fun RecentWorkList(
    modifier: Modifier = Modifier,
    works: List<RecentWorkUiItem>,
    onCardClick: (RecentWorkUiItem) -> Unit,
    onArrowClick: (RecentWorkUiItem) -> Unit
) {
    // 서버에서 받은 전체 목록 중 최신 3개만 사용
    val limitedWorks = works.take(3)
    LazyRow(
        modifier = modifier
            .background(ArtiumTheme.colors.white),
        contentPadding = PaddingValues(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 🔹 itemsIndexed → index(순서)와 work(데이터) 둘 다 가져올 수 있음
        itemsIndexed(limitedWorks) { _, work ->
            RecentWorkCard(
                title = work.title,
                imageUrl = work.imageUrl,
                //rating = work.rating,
                onCardClick = { onCardClick(work) },
                onArrowClick = { onArrowClick(work) }
            )
        }
    }

}

//@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
//@Composable
//private fun RecentWorkListPreview() {
//    val mockList = listOf(
//        RecentWorkUiItem(0, "오페라<토스카>", "", 4.5f),
//        RecentWorkUiItem(1, "이자벨 드 가네", "", 3.0f),
//        RecentWorkUiItem(2, "라이프 오브 파이", "", 4.0f)
//    )
//
//    RecentWorkList(
//        works = mockList,
//        onCardClick = {},
//        onArrowClick = {}
//    )
//}
