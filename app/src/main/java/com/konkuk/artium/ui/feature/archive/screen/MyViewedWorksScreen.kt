package com.konkuk.artium.ui.feature.archive.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.konkuk.artium.navigation.ArtiumBottomBar
import com.konkuk.artium.ui.common.component.ArtiumTopBar
import com.konkuk.artium.ui.feature.archive.component.ArchiveSummaryHeader
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveViewModel
import com.konkuk.artium.ui.theme.ArtiumTheme

data class Work(
    val id: Int,
    val title: String,
    val thumbnailUrl: String
)


@Composable
fun MyViewedWorksScreen(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModel: ArchiveViewModel,
    onNavigateToWriteArtWork: () -> Unit,
    onNavigateToDetail: (Int) -> Unit
) {
    val works by viewModel.allViewedWorks.collectAsState()
    // 화면 켜질 때 로딩
    LaunchedEffect(Unit) {
        viewModel.loadAllViewedWorks()
    }

    Scaffold(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            ArtiumTopBar(
                title = "Artium",
                actionText = "작품쓰기",
                onActionClick = {
                    onNavigateToWriteArtWork()
                }
            )
        },
        bottomBar = {
            ArtiumBottomBar(
                navController = navController,
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)

        ) {

            // 헤더 (포스터+집계 텍스트)
            ArchiveSummaryHeader()

            // 전체 목록
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxSize(),
                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(works) { item ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            onNavigateToDetail(item.id)
                        }
                    ) {
                        // 포스터 카드 (그림자 + 흰 배경 + 모서리 라운드)
                        Box(
                            modifier = Modifier
                                .shadow(6.dp, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(item.thumbnailUrl),
                                contentDescription = "Thumbnail",
                                modifier = Modifier
                                    .size(width = 110.dp, height = 140.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(item.title, style = ArtiumTheme.typography.R_14)
                    }
                }
            }
        }
    }
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//private fun PreviewMyViewedWorksScreen() {
//    val fakeNavController = rememberNavController()
//
//    ArtiumTheme {
//        MyViewedWorksScreen(
//            navController = fakeNavController,
//            onNavigateToWriteArtWork = { /* Preview */ },
//            onNavigateToDetail = { /* Preview */ }
//        )
//    }
//}
