package com.konkuk.artium.ui.feature.archive.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.konkuk.artium.ui.theme.ArtiumTheme

@Composable
fun ArchiveSummaryHeader(
    modifier: Modifier = Modifier,
) {

     val  summaryMessages = listOf(
        "오늘도 문화 한 조각, 아티움과 함께하세요.",
        "당신이 사랑한 작품들이 이곳에 모여 있어요.",
        "기억하고 싶은 무대를 아카이브에 담아보세요."
    )
    val randomMessage = remember { summaryMessages.random() }

    Row(
        modifier = modifier
            .padding(vertical = 12.dp, horizontal = 4.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
//        // 썸네일
//        Image(
//            painter = painterResource(id = thumbnailRes),
//            contentDescription = "Artwork Thumbnail",
//            modifier = Modifier
//
//                .size(80.dp, 100.dp)
//                .clip(RoundedCornerShape(12.dp)),
//            contentScale = ContentScale.Crop// 이미지 채우기
//        )
        Spacer(modifier = modifier.width(5.dp))

        // 요약 박스
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 2.dp, // 선 두께
                    color = ArtiumTheme.colors.nv80, // 테두리 색 (테마에서 연한 회색 등)
                    shape = RoundedCornerShape(12.dp) // 모서리 둥글게
                )
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)         // 내부 배경 채우기
                .padding(12.dp)                  // 내용물 공간
        ) {
            Text(
                text = randomMessage,
                style = ArtiumTheme.typography.R_16,
                color = ArtiumTheme.colors.black
            )
        }
    }
    Divider(color = ArtiumTheme.colors.nv80, thickness = 1.dp)
}

@Preview(showBackground = true)
@Composable
private fun ArchiveSummaryHeaderPreview() {
    ArchiveSummaryHeader()

}