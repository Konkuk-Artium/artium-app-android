package com.konkuk.artium.ui.feature.community.screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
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
fun QnaScreen(
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onWriteClick: () -> Unit = {},
    onPostClick: (Int) -> Unit = {},
    viewModel: CommunityViewModel = hiltViewModel()
) {

    val uiState by viewModel.qnaUiState.collectAsState()


    LaunchedEffect(Unit) {
        viewModel.loadQnaList()
    }

    Scaffold(
        modifier = Modifier.systemBarsPadding(),
        topBar = {
            HeaderBar(
                title = "Q&A",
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
            if (uiState.isLoading) {
                item { androidx.compose.material3.Text("목록 로딩 중...", modifier = Modifier.padding(20.dp)) }
            } else if (uiState.error != null) {
                item { androidx.compose.material3.Text("에러: ${uiState.error}", color = Color.Red, modifier = Modifier.padding(20.dp)) }
            }

            items(uiState.posts) { post ->
                Column(
                    modifier = Modifier
                        .border(0.dp, Color.Transparent)
                ) {
                    QnaFreePostItem(
                        title = post.title,
                        timeAgo = post.timeAgo,
                        author = post.author,
                        commentCount = post.commentCount,
                        showLike = false,
                        onPostClick = {
                            val postId = post.id ?: 0
                            Log.d("FINAL_ID_CHECK", "Attempting navigation with ID: $postId")

                            onPostClick(postId)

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
fun PreviewQnaScreen() {
    ArtiumTheme {

        QnaScreen(

        )
    }
}