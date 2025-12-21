package com.konkuk.artium.ui.feature.community.screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.saveable.rememberSaveable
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
fun QnaWritingScreen(
    // artworkId가 null이면 '작성하기', null이 아니면 '수정하기' 모드
    postId: Int = -1,
    onBackClick: () -> Unit = {},
    onSaveComplete: (newWorkId: Int) -> Unit,
    viewModel: CommunityViewModel = hiltViewModel()
) {

    LaunchedEffect(Unit) {
        Log.d("EDIT_DEBUG", "QnaWritingScreen opened with postId = $postId")
    }

    // postId 기준으로 state를 기억하게 함 (수정모드/작성모드 전환시 초기화)
    var titleText by rememberSaveable(postId) { mutableStateOf("") }
    var contentText by rememberSaveable(postId) { mutableStateOf("") }

    var isInitialFilled by remember(postId) { mutableStateOf(false) }

    // 수정 모드라면 처음에 한 번만 상세를 불러온다
    LaunchedEffect(postId) {
        if (postId != -1) {
            Log.d("EDIT_DEBUG", "수정모드: detail 로드 시작 (ID: $postId)")
            viewModel.loadDetail(postId)
        }
    }


    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    // TODO: artworkId가 null이 아니면 ViewModel에서 데이터 로드하여 위 State 변수들 초기화
//// ⭐️ 2. 글쓰기 완료 결과를 수신하는 Effect
//    LaunchedEffect(Unit) {
//        viewModel.writeResult.collect { postId ->
//            if (postId > 0) {
//                // 저장 성공 시, 상세 화면으로 이동 (NavGraph의 onSaveComplete 호출)
//                onSaveComplete(postId)
//            } else {
//                // TODO: 저장 실패 토스트 메시지 표시 등의 UI 처리
//                Log.e("QNA_SCREEN", "글쓰기 실패, ID: $postId")
//            }
//        }
//    }
    // detailState: 게시글 상세 정보 (제목/내용 포함)
    val detailState by viewModel.detail.collectAsState() // detailState가 변경될 때마다 이 Effect가 트리거됨

    // 상세 로딩이 끝났고, 아직 한 번도 채워넣지 않았을 때만 제목/내용 채우기
    LaunchedEffect(detailState, postId) {
        if (postId != -1 &&               // 수정 모드일 때만
            !detailState.isLoading &&      // 로딩이 끝났고
            detailState.id == postId &&    // 받아온 글 id가 내가 수정할 글과 같고
            !isInitialFilled               // 아직 한 번도 안 채웠으면
        ) {
            if (detailState.title.isNotBlank()) {
                titleText = detailState.title
                contentText = detailState.content
                isInitialFilled = true

                Log.d("WRITE_INIT", "✅ Prefilled from detail: '${detailState.title}'")
            } else {
                Log.e("WRITE_INIT", "⚠️ Detail loaded but title is blank")
            }
        }
    }




    Scaffold(
        modifier = Modifier
            .statusBarsPadding(),
        topBar = {
            HeaderBar(
                title = "질문하기",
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
                        // 1) 빈 값 검사
                        if (titleText.isBlank() || contentText.isBlank()) {
                            scope.launch {
                                snackbarHostState.showSnackbar("제목과 내용을 모두 입력해주세요.")
                            }
                            return@SaveButton
                        }

                        // 2) 작성 모드 vs 수정 모드 분기
                        if (postId == -1) {
                            // --------------------
                            // 🟢 (1) 작성 모드
                            // --------------------
                            viewModel.writePost(
                                title = titleText,
                                content = contentText,
                                category = "Q&A",
                                onSuccess = { newPostId ->
                                    onSaveComplete(newPostId) // → NavGraph에서 상세 화면으로 이동
                                },
                                onError = { msg ->
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            )
                        } else {
                            // --------------------
                            // 🔵 (2) 수정 모드
                            // --------------------
                            viewModel.updatePost(
                                postId = postId,
                                title = titleText,
                                content = contentText,
                                category = "Q&A",
                                onSuccess = {
                                    // 1. ViewModel에 새 데이터 다시 불러오라고 시킴
                                    viewModel.loadDetail(postId)

                                    // 2. 현재 화면(수정 화면) 닫고 → 바로 아래 있던 상세 화면으로 돌아감
                                    onBackClick()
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
fun PreviewQnaWritingScreen() {

    QnaWritingScreen(
        postId = -1, // '작성하기' 모드로 프리뷰
        onSaveComplete = { newWorkId -> /* 프리뷰에서는 아무것도 하지 않음 */ },
        onBackClick = { /* 프리뷰에서는 아무것도 하지 않음 */ }
    )

}