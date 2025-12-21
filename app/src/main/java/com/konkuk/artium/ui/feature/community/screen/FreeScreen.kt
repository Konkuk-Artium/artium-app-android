package com.konkuk.artium.ui.feature.community.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.konkuk.artium.ui.common.component.ActionButton
import com.konkuk.artium.ui.common.component.HeaderBar
import com.konkuk.artium.ui.feature.community.component.QnaFreePostItem
import com.konkuk.artium.ui.feature.community.viewmodel.CommunityViewModel
import com.konkuk.artium.ui.theme.ArtiumTheme

@Composable
fun FreeScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onWriteClick: () -> Unit = {},
    onPostClick: (Int) -> Unit = {}
) {
    val viewModel: CommunityViewModel = hiltViewModel()

//    LaunchedEffect(Unit) {
//        viewModel.loadFreeList() // 통합된 함수 호출
//    }
    LaunchedEffect(Unit) {
        viewModel.loadFreeListFull()
    }

    val freePostsList by viewModel.freePosts.collectAsState()

    Scaffold(
        topBar = {
            HeaderBar(
                title = "자유게시판",
                onBackClick = onBackClick,
                titleStyle = ArtiumTheme.typography.SB_20,
                titleColor = ArtiumTheme.colors.primary,
                rightContent = {
                    ActionButton(
                        text = "글쓰기",
                        onClick = onWriteClick
                    )
                }
            )
        },
        containerColor = ArtiumTheme.colors.bg
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .background(Color(0xFFFDFDFD))
                .fillMaxSize()
        ) {

            // 로딩 UI
            if (freePostsList.isEmpty()) {
                item {
                    // 로딩/Empty View 처리
                    androidx.compose.material3.Text("게시글이 없거나 로딩 중입니다.", modifier = Modifier.padding(20.dp))
                }
            } else {
                items(freePostsList) { post ->
                    QnaFreePostItem(
                        title = post.title,
                        timeAgo = post.createdAt,
                        author = post.author,   // author 필드 사용

                        likeCount = post.likeCount, // DTO/UI Model에 likeCount 필드가 있어야 함
                        commentCount = post.commentCount,
                        showLike = true,
                        onPostClick = { onPostClick(post.id) },
                        // 좋아요 클릭 → ViewModel 내부 값 변경
                        onLikeClick = {
                            viewModel.toggleLike(post.id)
                        }
                    )
                    Divider(
                        color = ArtiumTheme.colors.nv80,
                        thickness = 1.dp
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun PreviewFreeScreen() {
    ArtiumTheme {
        FreeScreen()
    }
}
