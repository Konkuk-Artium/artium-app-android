package com.konkuk.artium.ui.feature.archive.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.konkuk.artium.navigation.ArtiumBottomBar
import com.konkuk.artium.ui.common.component.ArtiumTopBar
import com.konkuk.artium.ui.common.component.HeaderBar
import com.konkuk.artium.ui.feature.archive.component.ActionIconsRow
import com.konkuk.artium.ui.feature.archive.component.RatingBar
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveViewModel
import com.konkuk.artium.ui.theme.ArtiumTheme
import com.konkuk.artium.ui.theme.ArtiumTheme.shadows
import com.konkuk.artium.ui.theme.figmaShadow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyArtWorkDetailScreen(
    navController: NavHostController,
    workId: Int,
    viewModel: ArchiveViewModel,
    onNavigateToEdit: (Int) -> Unit = {},
) {
    // 삭제 모달 상태
    var showDeleteDialog by remember { mutableStateOf(false) }


    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(workId) {
        viewModel.loadDetail(workId)
    }

    val detail = uiState.detail
    Scaffold(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding(),
        // 상단 액션버튼을 수정 → 수정하기 + 삭제하기 둘 다 제공
        topBar = {
            ArtiumTopBar(
                title = "My ArtWork",
                actionSlot = {
                    ActionIconsRow(
                        onEditClick = { onNavigateToEdit(workId) },
                        onDeleteClick = { showDeleteDialog = true }
                    )
                }
            )
        },
        bottomBar = {
            ArtiumBottomBar(
                navController = navController,
            )
        },
        containerColor = Color(0xFFF2F2F2)
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            val finalImageUrl = detail.images.firstOrNull()
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: detail.thumbnail.trim()

            MyArtworkContent(
                title = detail.title,
                imageUrl = finalImageUrl,
                rating = detail.rating,
                content = detail.content,
                onBackClick = { navController.popBackStack() }
            )

        }
    }
    // ---------------------------------------------------------------------------------------
    // 삭제 확인 모달 (AlertDialog)
    // ---------------------------------------------------------------------------------------
    if (showDeleteDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(text = "삭제하시겠어요?", style = ArtiumTheme.typography.SB_18)
            },
            text = {
                Text("이 작업은 되돌릴 수 없습니다.")
            },
            confirmButton = {
                Text(
                    text = "예",
                    color = Color.Red,
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable {
                            viewModel.deleteDiary(workId) {
                                // 성공 후 화면 뒤로 이동
                                navController.popBackStack()
                            }
                            showDeleteDialog = false
                        }
                )
            },
            dismissButton = {
                Text(
                    text = "아니오",
                    modifier = Modifier
                        .padding(8.dp)
                        .clickable { showDeleteDialog = false }
                )
            }
        )
    }
}

@Composable
fun MyArtworkContent(
    title: String,
    imageUrl: String,
    rating: Float,
    content: String,
    onBackClick: () -> Unit,
) {

    // 최종 이미지 URL 계산 (여기가 핵심)
    val finalImageUrl = if (imageUrl.isNotBlank()) imageUrl else null

    HeaderBar(
        title = title,
        titleStyle = ArtiumTheme.typography.SB_18,
        titleColor = ArtiumTheme.colors.black,
        onBackClick = onBackClick
    )

    Column(
        modifier = Modifier
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .aspectRatio(3f / 4f)
                .figmaShadow(shadows.shadow03, cornerRadius = 12.dp)
                .clip(RoundedCornerShape(12.dp)) // 🔥 shadow 뒤에 clip
        ) {
            Image(
                painter = rememberAsyncImagePainter(finalImageUrl),
                contentDescription = "작품 이미지",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            RatingBar(
                rating = rating,
                onRatingChange = {},
                starSize = 20.dp
            )

            Spacer(Modifier.width(20.dp))

            Text(
                text = rating.toString(),
                style = ArtiumTheme.typography.M_16
            )
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, ArtiumTheme.colors.nv80)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = content,
                    style = ArtiumTheme.typography.M_16,
                    lineHeight = 24.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMyArtworkDetail() {
    // 프리뷰는 navController 필요 없어서 생략
}
