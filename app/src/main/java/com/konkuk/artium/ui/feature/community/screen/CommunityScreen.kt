package com.konkuk.artium.ui.feature.community.screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Divider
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.konkuk.artium.navigation.ArtiumBottomBar
import com.konkuk.artium.ui.feature.community.component.CommunityArchiveToggle
import com.konkuk.artium.ui.feature.community.component.FreeBoardSection
import com.konkuk.artium.ui.feature.community.component.PopularCard
import com.konkuk.artium.ui.feature.community.component.QnaCard
import com.konkuk.artium.ui.feature.community.viewmodel.CommunityViewModel
import com.konkuk.artium.ui.feature.community.viewmodel.safeDashboardGet
import com.konkuk.artium.ui.theme.ArtiumTheme
import com.konkuk.artium.ui.theme.Brand_BS_Black_24
fun generatePreviewText(title: String?): String {
    if (title.isNullOrBlank()) return ""
    return if (title.length > 15) title.take(15) + "..." else title
}

@Composable
fun CommunityScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onNavigateToQnaList: () -> Unit = {},
    onNavigateToFreeList: () -> Unit = {},
    viewModel: CommunityViewModel = hiltViewModel()
) {
    var tab by remember { mutableStateOf(0) }

    // ViewModel 상태 관찰 및 데이터 로드
    val uiState by viewModel.uiState.collectAsState()

    // 화면이 처음 로드될 때 대시보드 데이터 로드
    LaunchedEffect(Unit) {
        viewModel.loadDashboard()
    }
    LaunchedEffect(tab) {
        if (tab == 1) {
            viewModel.loadExploreArchives()
        }
    }


    Scaffold(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(Color(0xFFFAFAFA)),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ArtiumTheme.colors.white)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Artium",
                        style = Brand_BS_Black_24,
                        color = ArtiumTheme.colors.primary
                    )
                }
                Divider(thickness = 1.dp, color = ArtiumTheme.colors.nv80)
            }

        },
        bottomBar = {
            ArtiumBottomBar(
                navController = navController,
            )
        },
        containerColor = ArtiumTheme.colors.bg
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()                // ① 전체 화면 확보
                .padding(innerPadding)        // ② 상단/하단 bar 회피
        ) {
            CommunityArchiveToggle(
                selectedTabIndex = tab,
                onTabSelected = { tab = it }
            )
            if (tab == 0) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .background(Color(0xFFF2F2F2))
                        .padding(10.dp),
                ) {

                    //val dashboardData = uiState.dashboardData
                    val popularItems = uiState.popularList
                    val qnaItems = uiState.qnaList
                    val freeItems = uiState.freeList

                    Log.d("FREE_LIST_UI", "freeList size = ${uiState.freeList.size}")
                    freeItems.forEachIndexed { idx, item ->
                        Log.d(
                            "FREE_LIST_UI",
                            "[$idx] title='${item.title}', like=${item.likeCount}"
                        )
                    }

                    val isFreeEmpty = freeItems.isEmpty()
                    val popularPost1 = popularItems.safeDashboardGet(0)
                    val popularPost2 = popularItems.safeDashboardGet(1)

                    PopularCard(
                        post1Title = popularPost1?.title ?: "",
                        post1Like = popularPost1?.likeCount ?: 0,
                        post1Comment = popularPost1?.commentCount ?: 0,

                        post2Title = popularPost2?.title ?: "",
                        post2Like = popularPost2?.likeCount ?: 0,
                        post2Comment = popularPost2?.commentCount ?: 0,
                    )

                    Spacer(modifier = modifier.padding(12.dp))

                    // 2. Q&A 게시글 (2개) - safeGet으로 데이터 유무와 상관없이 2개를 확보
                    val qnaPost1 = qnaItems.safeDashboardGet(0)
                    val qnaPost2 = qnaItems.safeDashboardGet(1)
                    QnaCard(
                        post1Title = qnaPost1?.title ?: "",
                        post1Content ="해당 질문에 대한 의견을 나눠주세요",
                        post1Comment = qnaPost1?.commentCount ?: 0,

                        post2Title = qnaPost2?.title ?: "",
                        post2Content = "질문의 상세 내용을 확인해보세요",
                        post2Comment = qnaPost2?.commentCount ?: 0,

                        onArrowClick = onNavigateToQnaList
                    )

                    Spacer(modifier = modifier.padding(12.dp))

                    FreeBoardSection(
                        freeList = uiState.freeList,
                        onMoreClick = onNavigateToFreeList
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                ) {
                    ArchiveExploreGrid(
                        items = uiState.exploreList,
                        onNavigateToDetail = { archiveId ->
                            navController.navigate("archive_detail/$archiveId")
                        }
                    )
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun CommunityScreenPreview() {
    val fakeNavController = rememberNavController()
    ArtiumTheme {
        // Preview는 navigation 함수 동작 불필요 → 빈 람다로 전달
        CommunityScreen(
            navController = fakeNavController,
            onNavigateToQnaList = {},
            onNavigateToFreeList = {}
        )
    }
}