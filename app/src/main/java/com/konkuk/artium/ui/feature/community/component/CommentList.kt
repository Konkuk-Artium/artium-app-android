package com.konkuk.artium.ui.feature.community.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.konkuk.artium.ui.feature.community.viewmodel.CommentUiModel
import com.konkuk.artium.ui.theme.ArtiumTheme

@Composable
fun CommentList(
    comments: List<CommentUiModel>,
    onDelete: (Int) -> Unit = {}                // 삭제 콜백 (index 전달)
) {

    var showDialog by remember { mutableStateOf(false) }
    var targetCommentId by remember { mutableStateOf<Int?>(null) }

    // 삭제 모달
    if (showDialog && targetCommentId != null) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("댓글 삭제") },
            text = { Text("이 댓글을 삭제하시겠습니까?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(targetCommentId!!) // 상위에서 실제 삭제 수행
                        showDialog = false
                    }
                ) {
                    Text("삭제")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDialog = false }
                ) {
                    Text("취소")
                }
            }
        )
    }

    Column {
        comments.forEach { comment ->
            CommentItem(
                id = comment.commentId,
                author = comment.writer,
                time = comment.createdAt,
                content = comment.content,

                // 댓글 작성자가 본인일 때만 삭제 버튼 표시
                showDelete = comment.isMine,

                onDeleteClick = { deletedId ->
                    targetCommentId = deletedId
                    showDialog = true
                }
            )
            Divider(color = ArtiumTheme.colors.nv80)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewCommentList() {
    ArtiumTheme {
        CommentList(
            comments = listOf(
                CommentUiModel(1, "익명", "정말 좋은 전시였어요!", "5분 전", "user_b_id", false),
                CommentUiModel(2, "익명", "저도 같이 가고 싶네요!", "1시간 전", "user_a_id", true),
                CommentUiModel(3, "개발자J", "다음 후기도 기대할게요.", "3일 전", "user_a_id", true)
            )
        )
    }
}