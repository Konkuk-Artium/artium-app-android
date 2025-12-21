package com.konkuk.artium.ui.feature.community.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.konkuk.artium.ui.common.component.HeaderBar
import com.konkuk.artium.ui.common.component.TitleBar
import com.konkuk.artium.ui.feature.archive.component.SaveButton
import com.konkuk.artium.ui.feature.archive.component.WriteInputBox
import com.konkuk.artium.ui.feature.community.viewmodel.CommunityViewModel
import com.konkuk.artium.ui.theme.ArtiumTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeBoardWritingScreen(
    postId: Int = -1, // 수정 모드 구분: -1이면 작성, 아니면 수정
    onBackClick: () -> Unit = {},
    onSaveComplete: (newPostId: Int) -> Unit, // newWorkId -> newPostId로 통일
    viewModel: CommunityViewModel = hiltViewModel()
) {
    // ⭐️ 1. 필요한 상태(State) 변수들을 정의합니다.
    var titleText by remember { mutableStateOf("") }
    var contentText by remember { mutableStateOf("") } // reviewText -> contentText로 통일

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // TODO: artworkId가 null이 아니면 ViewModel에서 데이터 로드하여 위 State 변수들 초기화
    // 수정 모드이면 상세정보 불러오기
    LaunchedEffect(postId) {
        if (postId != -1) {
            viewModel.loadDetail(postId)
        }
    }

    val detailState = viewModel.detail.collectAsState().value

    // 데이터 들어오면 초기 값 채우기
    LaunchedEffect(detailState) {
        if (postId != -1 && !detailState.isLoading) {
            titleText = detailState.title
            contentText = detailState.content
        }
    }

    Scaffold(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            HeaderBar(
                title = if (postId == -1) "자유게시판 글쓰기" else "자유게시판 글 수정",
                onBackClick = onBackClick
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            // 하단 저장 버튼
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SaveButton(
                    modifier = Modifier.padding(bottom = 32.dp),
                    onClick = {
                        // 🔔 [Step 1: 유효성 검사]
                        if (titleText.isBlank() || contentText.isBlank()) {
                            scope.launch {
                                snackbarHostState.showSnackbar("제목과 내용을 모두 입력해주세요.")
                            }
                            return@SaveButton
                        }

                        if (postId == -1) {
                            // 🟢 작성 모드
                            viewModel.writePost(
                                title = titleText,
                                content = contentText,
                                category = "자유게시판",
                                onSuccess = { newId ->
                                    onSaveComplete(newId)
                                },
                                onError = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )

                        } else {
                            // 🔵 수정 모드
                            viewModel.updatePost(
                                postId = postId,
                                title = titleText,
                                content = contentText,
                                category = "자유게시판",
                                onSuccess = {
                                    onSaveComplete(postId)
                                },
                                onError = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        }
                    }
                )
            }
        },
        containerColor = ArtiumTheme.colors.white
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Title 입력 필드
            TitleBar(
                value = titleText,
                onValueChange = { titleText = it }
            )
            Spacer(modifier = Modifier.height(30.dp))

            // 후기 텍스트 영역
            WriteInputBox(
                textValue = contentText, // reviewText -> contentText로 통일
                onValueChange = { contentText = it }
            )
        }
    }
}


/* ======================== Previews ======================== */

@Preview(showBackground = true)
@Composable
fun PreviewFreeBoardWritingScreen() {

    FreeBoardWritingScreen(
        onSaveComplete = { newWorkId -> /* 프리뷰에서는 아무것도 하지 않음 */ },
        onBackClick = { /* 프리뷰에서는 아무것도 하지 않음 */ }
    )

}