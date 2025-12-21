package com.konkuk.artium.ui.common.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.konkuk.artium.R
import com.konkuk.artium.ui.theme.ArtiumTheme

/**
 * 모든 화면에서 재사용 가능한 헤더바
 *
 * @param title 화면 타이틀
 * @param rightContent 헤더 오른쪽의 컴포넌트 (ex. 글쓰기 버튼)
 */

@Composable
fun HeaderBar(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    title: String,
    titleStyle: TextStyle = ArtiumTheme.typography.SB_16,
    titleColor: Color = ArtiumTheme.colors.s40,
    rightContent: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ArtiumTheme.colors.white)
    ) {

        // Box를 쓰면 중앙정렬 + 좌우 아이콘 배치가 가능함
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // 1. 왼쪽 뒤로가기 버튼
            Icon(
                painter = painterResource(id = R.drawable.ic_button_arrow_back),
                contentDescription = "뒤로가기",
                tint = Color.Unspecified,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(24.dp)
                    .clickable { onBackClick() }
            )

            // 2. 제목은 항상 화면 정중앙 위치
            Text(
                text = title,
                style = titleStyle,
                color = titleColor,
                modifier = Modifier.align(Alignment.Center)
            )

            // 3. 오른쪽 아이콘(수정 버튼 등)
            if (rightContent != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                ) {
                    rightContent()
                }
            }
        }

        Divider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = ArtiumTheme.colors.nv80
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewHeaderBar() {
    ArtiumTheme {
        HeaderBar(
            title = "자유게시판",
            onBackClick = { /* 뒤로가기 */ },
            rightContent = {
                ActionButton(
                    text = "글쓰기",
                    onClick = { /* 글쓰기 이동 */ }
                )
            }
        )
    }
}