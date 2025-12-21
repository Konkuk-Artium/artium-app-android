package com.konkuk.artium.ui.feature.community.screen

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.konkuk.artium.R
import com.konkuk.artium.ui.common.component.HeaderBar
import com.konkuk.artium.ui.feature.archive.component.PostBodyBox
import com.konkuk.artium.ui.feature.community.component.CommentInputBar
import com.konkuk.artium.ui.feature.community.component.CommentList
import com.konkuk.artium.ui.feature.community.component.PostDetailHeader
import com.konkuk.artium.ui.feature.community.viewmodel.CommentUiModel
import com.konkuk.artium.ui.feature.community.viewmodel.CommunityViewModel
import com.konkuk.artium.ui.feature.community.viewmodel.PostDetailUiState
import com.konkuk.artium.ui.theme.ArtiumTheme

/**
 * [1] Stateful Screen (껍데기)
 * - NavGraph에서 호출되는 진짜 진입점입니다.
 * - postId를 받아서 데이터를 로드하고, Content에게 전달합니다.
 */
@Composable
fun QnaDetailScreen(
    navController: NavController,
    postId: Int,
    onBackClick: () -> Unit
) {
    val viewModel: CommunityViewModel = hiltViewModel()
    var commentInputValue by remember { mutableStateOf("") }
    val ui = viewModel.detail.collectAsState().value


    LaunchedEffect(postId) {

        Log.d("DETAIL_LOAD_DEBUG", "STARTING DETAIL LOAD for Post ID: $postId")
        viewModel.loadDetail(postId)
        Log.d("DETAIL_CRASH_DEBUG", "LOAD DETAIL FUNCTION STARTED")
    }

    // --------------------------------------------------------------------
    // [로딩/에러 상태 분기 (ui 변수 사용 후)]
    // --------------------------------------------------------------------

    // 1. 로딩 중 UI
    if (ui.isLoading) {
        // 로딩 중일 때는 HeaderBar를 보여주기 위해 Scaffold를 반환하는 것이 좋지만,
        // 간단히 Text만 반환하여 로딩 상태를 보여줍니다.
        Text("상세 정보 로딩 중...", modifier = Modifier.padding(20.dp))
        return
    }

    // 2. API 실패 시 에러 UI
    if (ui.error != null) {
        // 에러 시 Content 대신 HeaderBar와 에러 메시지만 표시합니다.
        Scaffold(
            topBar = { HeaderBar(title = "Q&A", onBackClick = onBackClick) }
        ) { paddingValues ->
            Text(
                "데이터 로드 실패: ${ui.error}",
                color = Color.Red,
                modifier = Modifier.padding(paddingValues).padding(20.dp)
            )
        }
        return
    }

    QnaDetailContent(
        post = ui,
        comments = ui.comments,
        commentInputValue = commentInputValue,
        onCommentChange = { commentInputValue = it },
        onSendComment = {
            // [DEBUG LOG] 댓글 전송 버튼 클릭 시 데이터 확인
            Log.d("COMMENT_SEND_CLICK", "Post ID: $postId, Content: $commentInputValue")

            // ViewModel 호출 시 postId와 입력 값을 전달
            viewModel.writeComment(postId, commentInputValue)

            // 전송 후 입력창 초기화
            commentInputValue = ""
        },
        onBackClick = onBackClick,
        viewModel = viewModel,
        navController = navController
    )
}


/**
 * [2] Stateless Screen (알맹이 UI)
 * - 기존에 작성하신 UI 코드입니다.
 * - 이름만 Content로 변경했습니다.
 */
@Composable
fun QnaDetailContent(
    modifier: Modifier = Modifier,
    navController: NavController,
    post: PostDetailUiState,
    comments: List<CommentUiModel>,
    commentInputValue: String,
    onCommentChange: (String) -> Unit,
    onSendComment: () -> Unit,
    onBackClick: () -> Unit = {},
    viewModel: CommunityViewModel
) {
    Log.d("NAV_DEBUG", "BackStackEntry = ${navController.currentBackStackEntry?.destination?.route}")

    var navigateOnce by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            HeaderBar(
                title = post.category,
                onBackClick = onBackClick,
                titleStyle = ArtiumTheme.typography.SB_20,
                titleColor = ArtiumTheme.colors.primary,
                rightContent = {
                    if (post.isMine) {
                        Row {
                            Icon(
                                modifier = Modifier.clickable {
                                    val route = when (post.category) {
                                        "Q&A", "질문하기" -> "edit/qna/${post.id}"
                                        "자유게시판" -> "edit/free/${post.id}"
                                        else -> return@clickable
                                    }
                                    navController.navigate(route)
                                },
                                painter = painterResource(id = R.drawable.ic_rewrite),
                                contentDescription = "게시글 수정",
                                tint = Color.Unspecified
                            )

                            Spacer(modifier = Modifier.width(8.dp))
                            // 삭제 아이콘 추가
                            Icon(
                                modifier = Modifier.clickable {
                                    viewModel.deletePost(
                                        postId = post.id,
                                        onSuccess = {
                                            // 삭제 후 목록으로 이동
                                            navController.popBackStack()
                                        }
                                    )
                                },
                                painter = painterResource(id = R.drawable.ic_delete), // 삭제 아이콘 파일 필요
                                contentDescription = "게시글 삭제",
                                tint = Color.Unspecified
                            )

                        }
                    }
                }
            )
        },
        containerColor = ArtiumTheme.colors.white
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            PostDetailHeader(
                title = post.title,
                time = post.createdAt,
                author = "익명",
                like = null // QnA는 좋아요 없음
            )

            Divider(color = ArtiumTheme.colors.nv80)

            PostBodyBox(content = post.content)

            Divider(color = ArtiumTheme.colors.nv80)

            // 댓글 리스트
            CommentList(
                comments = comments,
                // 삭제 버튼 처리 로직 추가
                onDelete = { commentId ->
                    viewModel.deleteComment(commentId)
                }
            )

            Spacer(Modifier.height(16.dp))

            CommentInputBar(
                value = commentInputValue,
                onValueChange = onCommentChange,
                onSend = onSendComment
            )
        }
    }
}

// [QnaDetailScreen.kt]
@Preview(showBackground = true)
@Composable
fun PreviewQnaDetailScreen() {
    ArtiumTheme {
        val navController = rememberNavController()
        val mock = PostDetailUiState(
            comments = listOf(
                CommentUiModel(1, "익명", "좋았습니다!", "5분 전", "user_b_id", false),
                CommentUiModel(2, "익명", "작품 수 적음", "30분 전", "user_a_id", true), // isMine: true 예시
                CommentUiModel(3, "익명", "평일 추천", "1시간 전", "user_c_id", false),
            )
        )

        QnaDetailContent(
            navController = navController,
            post = mock,
            comments = mock.comments, // List<CommentUiModel>을 그대로 전달
            commentInputValue = "",
            onCommentChange = {},
            onSendComment = {},
            onBackClick = {},
            viewModel = hiltViewModel() // Preview에서 hiltViewModel 대신 viewModel() 사용하거나 mock 제공
        )
    }
}
