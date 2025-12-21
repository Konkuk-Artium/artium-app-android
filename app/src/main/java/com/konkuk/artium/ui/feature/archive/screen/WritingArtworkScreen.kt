package com.konkuk.artium.ui.feature.archive.screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.konkuk.artium.ui.common.component.HeaderBar
import com.konkuk.artium.ui.common.component.TitleBar
import com.konkuk.artium.ui.feature.archive.component.PhotoPickerBox
import com.konkuk.artium.ui.feature.archive.component.RatingBar
import com.konkuk.artium.ui.feature.archive.component.SaveButton
import com.konkuk.artium.ui.feature.archive.component.ViewToggleButton
import com.konkuk.artium.ui.feature.archive.component.WorkDropdownButton
import com.konkuk.artium.ui.feature.archive.component.WriteInputBox
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveUiState
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveViewModel
import com.konkuk.artium.ui.theme.ArtiumTheme

/**
 * 아카이브 글쓰기 / 수정 화면
 * - ViewModel: ArchiveViewModel
 * - 상태: ArchiveUiState의 writing* 필드 사용
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WritingArtworkScreen(
    workId: Int? = null,
    onBackClick: () -> Unit = {},
    onSaveComplete: (newWorkId: Int) -> Unit,
    viewModel: ArchiveViewModel,
) {
    val uiState by viewModel.uiState.collectAsState()

    // 새 글쓰기 모드로 진입 (수정 모드는 나중에 workId 받아서 넘겨도 됨)
//    LaunchedEffect(Unit) {
//        viewModel.enterWritingMode(workId = null)
//    }

    // 화면 로드시 전달받은 workId로 초기화
//    LaunchedEffect(workId) {
//        viewModel.enterWritingMode(workId)
//    }

    WritingArtworkScreenContent(
        uiState = uiState,
        viewModel = viewModel,
        onBackClick = onBackClick,
        onTitleChange = viewModel::onTitleChange,
        onReviewChange = viewModel::onReviewChange,
        onRatingChange = viewModel::onRatingChange,
        onPublicToggle = viewModel::onPublicToggle,
        onWorkSelected = viewModel::onWorkSelected,
        onSaveClick = {
            Log.d("SAVE_FLOW", "🟢 onSaveClick called")
            viewModel.saveArtwork(onSaveComplete)
        }
    )
}

/**
 * 실제 UI 그리는 Composable
 * - ViewModel에 직접 의존하지 않아서 Preview에서도 재사용 가능
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WritingArtworkScreenContent(
    uiState: ArchiveUiState,
    viewModel: ArchiveViewModel,
    onBackClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onReviewChange: (String) -> Unit,
    onRatingChange: (Float) -> Unit,
    onPublicToggle: (Boolean) -> Unit,
    onWorkSelected: (Long, String, String, String) -> Unit,
    onSaveClick: () -> Unit
) {

    var workMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.writingRating) {
        Log.d("DEBUG_RATING", "⭐ writingRating = ${uiState.writingRating}")
    }

    Scaffold(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            HeaderBar(
                title = when {
                    uiState.writingIsSaving -> "저장 중..."
                    uiState.editingWorkId != -1 -> "작품 쓰기"
                    else -> "작품 쓰기"
                },
                onBackClick = onBackClick
            )
        },
        bottomBar = {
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
                        Log.d("SAVE_FLOW", "🔵 SaveButton clicked")
                        onSaveClick()
                    },
                    enabled = !uiState.writingIsSaving
                )
            }
        },
        containerColor = ArtiumTheme.colors.white
    ) { innerPadding ->

        // 전체 화면
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // 스크롤되는 내용
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {

                TitleBar(
                    value = uiState.writingTitle,
                    onValueChange = onTitleChange
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val selectedWork = uiState.selectableWorks.find {
                        it.id.toLong() == uiState.writingSelectedWorkId
                    }

                    PhotoPickerBox(
                        defaultImageUrl = uiState.writingSelectedThumbnailUrl
                    )


                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        // 버튼을 Box로 감싸 anchor 제공
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp) // ★ anchor 높이를 확실히 확보
                                .zIndex(10f)
                        ) {
                            WorkDropdownButton(

                                selectedOption = uiState.writingSelectedWorkTitle,
                                expanded = workMenuExpanded,
                                onExpandChange = { workMenuExpanded = it },
                                options = uiState.selectableWorks.map {
                                    "${it.title} (${it.viewDate})"
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

//                        DateDropdownButton(
//                            modifier = Modifier.fillMaxWidth(),
//                            enabled = true,
//                            options = listOf(uiState.writingSelectedViewDate),
//                            selectedOption = uiState.writingSelectedViewDate,
//                            onOptionSelected = {}
//                        )

                        Text(
                            text = uiState.writingSelectedViewDate,
                            style = ArtiumTheme.typography.R_14,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .background(ArtiumTheme.colors.nv80, shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 14.dp)
                        )

                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RatingBar(
                        rating = uiState.writingRating,
                        onRatingChange = onRatingChange,
                        modifier = Modifier.padding(start = 5.dp)
                    )

                    ViewToggleButton(
                        selectedOption = if (uiState.writingIsPublic) "전체보기" else "나만보기",
                        onOptionSelected = { selected ->
                            onPublicToggle(selected == "전체보기")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                WriteInputBox(
                    textValue = uiState.writingReview,
                    onValueChange = onReviewChange
                )
            }


            DropdownMenu(
                expanded = workMenuExpanded,
                onDismissRequest = { workMenuExpanded = false },
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(999f)
                    .background(Color.White),
                offset = DpOffset(0.dp, (-40).dp)
            ) {
                uiState.selectableWorks.forEach { work ->
                    DropdownMenuItem(
                        text = { Text("${work.title} (${work.viewDate})") },
                        onClick = {
                            Log.d("CLICK", "Item clicked: id=${work.id}")
                            onWorkSelected(
                                work.id.toLong(),
                                work.title,
                                work.viewDate,
                                work.thumbnailUrl
                            )
                            workMenuExpanded = false
                        }
                    )
                }
            }
        }
    }
}


///* ======================== Preview ======================== */
//
//@Preview(showBackground = true)
//@Composable
//private fun PreviewWritingArtworkScreen() {
//    val fakeUiState = ArchiveUiState(
//        selectableWorks = listOf(
//            SelectableWorkItemUiModel(
//                id = 1,
//                title = "오페라 <토스카>",
//                viewDate = "2025.01.15"
//            ),
//            SelectableWorkItemUiModel(
//                id = 2,
//                title = "소목장 박명배 반닫이전",
//                viewDate = "2025.12.02"
//            )
//        ),
//        writingTitle = "오늘 공연 어땠나요?",
//        writingReview = "무대 연출이 진짜 좋았어요!",
//        writingRating = 4.5f,
//        writingSelectedWorkId = 1L,
//        writingSelectedWorkTitle = "오페라 <토스카>",
//        writingSelectedViewDate = "2025.01.15",
//        writingIsPublic = true
//    )
//
//    ArtiumTheme {
//        WritingArtworkScreenContent(
//            uiState = fakeUiState,
//            onBackClick = {},
//            onTitleChange = {},
//            onReviewChange = {},
//            onRatingChange = {},
//            onPublicToggle = {},
//            onWorkSelected = { _, _, _ -> },
//            onSaveClick = {}
//        )
//    }
//}
