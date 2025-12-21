package com.konkuk.artium.ui.feature.community.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.konkuk.artium.R
import com.konkuk.artium.ui.feature.community.viewmodel.DashboardItemUiModel
import com.konkuk.artium.ui.theme.ArtiumTheme

@Composable
fun FreeBoardSection(
    freeList: List<DashboardItemUiModel>,
    onMoreClick: () -> Unit = {}
) {
    val post1 = freeList.getOrNull(0)
    val post2 = freeList.getOrNull(1)
    val post3 = freeList.getOrNull(2)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onMoreClick()
            },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDDDDDD))
    ) {

        Column(modifier = Modifier.padding(vertical = 12.dp)) {
            // 섹션 헤더
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMoreClick() }
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_freeboard),
                        contentDescription = "자유게시판",
                        modifier = Modifier.size(24.dp),
                        tint = Color.Unspecified
                    )
                    Text(
                        text = "자유게시판",
                        style = ArtiumTheme.typography.B_17,
                        color = ArtiumTheme.colors.black,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_big_right),
                    contentDescription = "더보기",
                    tint = Color.Unspecified
                )
            }

            Spacer(modifier = Modifier.padding(6.dp))

            listOf(post1, post2, post3).forEach { item ->
                if (item != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFD0D0D0))
                    ) {
                        PostItemRow(
                            title = item.title,
                            content = null,
                            likeCount = item.likeCount, // 좋아요 표시 가능
                            commentCount = item.commentCount
                        )
                    }
                }
            }
        }
    }
}
