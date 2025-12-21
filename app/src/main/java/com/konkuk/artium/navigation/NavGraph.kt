package com.konkuk.artium.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.konkuk.artium.BuildConfig
import com.konkuk.artium.ui.common.ArtiumWebView
import com.konkuk.artium.ui.feature.archive.screen.ArchiveScreen
import com.konkuk.artium.ui.feature.archive.screen.MyArtWorkDetailScreen
import com.konkuk.artium.ui.feature.archive.screen.MyViewedWorksScreen
import com.konkuk.artium.ui.feature.archive.screen.WritingArtworkScreen
import com.konkuk.artium.ui.feature.community.screen.ArchiveExploreDetailScreen
import com.konkuk.artium.ui.feature.community.screen.CommunityScreen
import com.konkuk.artium.ui.feature.community.screen.FreeDetailScreen
import com.konkuk.artium.ui.feature.store.TicketsWebViewScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    start: Route = Route.WebSignIn
) {
    val dataUrl = BuildConfig.DATA_URL
    val frontUrl = BuildConfig.FRONT_BASE_URL

    NavHost(navController = navController, startDestination = Route.WebSignIn.path) {

        // 🔐 로그인 (AUTH 서버)
        composable(Route.WebSignIn.path) {
            ArtiumWebView(
                url = "${frontUrl}/signin",
                onLoginSuccess = {
                    navController.navigate(Route.Archive.path) {
                        popUpTo(Route.WebSignIn.path) { inclusive = true }
                    }
                }
            )
        }


//        // 🔐 회원가입 (AUTH 서버)
//        composable(Route.WebSignUp.path) {
//            ArtiumWebView(url = "${frontUrl}/signup")
//        }

        // 🟦 티켓 (DATA 서버)
        composable(Route.WebTicket.path) {
            TicketsWebViewScreen(
                // 🔥 중요: 5101번 말고 3000번(authUrl) 뒤에 엔드포인트 붙이기!
                url = "${frontUrl}/tickets"
            )
        }

        // 🟦 마이페이지 (DATA 서버)
        composable(Route.WebMyPage.path) {
            ArtiumWebView(url = "${frontUrl}/mypage")
        }

        // 동적 URL (그대로)
        composable(
            route = "webview/{url}",
            arguments = listOf(navArgument("url") { type = NavType.StringType })
        ) { entry ->
            val encodedUrl = entry.arguments?.getString("url") ?: ""
            val url = Uri.decode(encodedUrl)
            ArtiumWebView(url = url)
        }

        // 1. 아카이브 메인 화면
        composable(Route.Archive.path) {
            ArchiveScreen(
                navController = navController,
                onCardClick = { navController.navigate(Route.MyViewedWorks.path) },
                onArrowClick = { navController.navigate(Route.MyViewedWorks.path) },
                onButtonClick = { navController.navigate(Route.MyViewedWorks.path) },
                onNavigateToWriteArtWork = {
                    navController.navigate(Route.WritingArtwork.createWriteRoute())
                },
                onNavigateToDetail = { workId ->
                    navController.navigate(Route.MyArtworkDetail.createRoute(workId.toInt()))
                },
            )
        }

        // 2. 내가 본 작품 목록
        composable(Route.MyViewedWorks.path) {
            MyViewedWorksScreen(
                navController = navController,
                onNavigateToWriteArtWork = {
                    navController.navigate(Route.WritingArtwork.createWriteRoute())
                },
                onNavigateToDetail = { workId ->
                    navController.navigate(Route.MyArtworkDetail.createRoute(workId))
                }
            )
        }


        // 3. 글쓰기 / 수정
        composable(
            route = Route.WritingArtwork.path,
            arguments = listOf(
                navArgument("workId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val workId = entry.arguments?.getInt("workId") ?: -1
            WritingArtworkScreen(
                artworkId = workId,
                onSaveComplete = { newId ->
                    navController.navigate(Route.MyArtworkDetail.createRoute(newId)) {
                        popUpTo(Route.WritingArtwork.path) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // 4. 상세 조회
        composable(
            route = Route.MyArtworkDetail.path,
            arguments = listOf(navArgument("workId") { type = NavType.IntType })
        ) { entry ->
            val workId = entry.arguments?.getInt("workId") ?: 0

            MyArtWorkDetailScreen(
                navController = navController,
                workId = workId,
                onNavigateToEdit = { idToEdit ->
                    navController.navigate(Route.WritingArtwork.createEditRoute(idToEdit))
                }
            )
        }
        // 커뮤니티
        composable(Route.Community.path) {
            CommunityScreen(navController = navController)
        }

        // 5. 자유게시판 상세
        composable(
            "free/detail/{postId}",
            arguments = listOf(navArgument("postId") { type = NavType.IntType })
        ) { entry ->
            val postId = entry.arguments?.getInt("postId") ?: 0
            FreeDetailScreen(
                postId = postId,
                onBackClick = { navController.popBackStack() }
            )
        }

        // 6. 아카이브 둘러보기 상세
        composable(
            "archive/detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: 0
            ArchiveExploreDetailScreen(
                id = id,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
