package com.konkuk.artium.ui.feature.archive.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.konkuk.artium.navigation.ArtiumBottomBar
import com.konkuk.artium.ui.common.component.ArtiumTopBar
import com.konkuk.artium.ui.common.component.HeaderBar
import com.konkuk.artium.ui.feature.archive.component.RatingBar
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveDetailViewModel
import com.konkuk.artium.ui.theme.ArtiumTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyArtWorkDetailScreen(
    navController: NavHostController,
    workId: Int,
    viewModel: ArchiveDetailViewModel = hiltViewModel(),
    onNavigateToEdit: (Int) -> Unit = {},
) {

    val state by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            ArtiumTopBar(
                title = "My ArtWork",
                actionText = "수정하기",
                onActionClick = { onNavigateToEdit(workId) }
            )
        },
        bottomBar = {
            ArtiumBottomBar(
                navController = navController,
            )
        },
        containerColor = Color(0xFFF0F0F0)
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            MyArtworkContent(
                title = state.title,
                imageUrl = state.images.firstOrNull() ?: "",
                rating = state.rating,
                content = state.content,
                onBackClick = { navController.popBackStack() }
            )
        }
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

        AsyncImage(
            model = imageUrl,
            contentDescription = "작품 이미지",
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
            placeholder = painterResource(id = android.R.drawable.ic_menu_gallery)
        )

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
