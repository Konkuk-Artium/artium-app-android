package com.konkuk.artium.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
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
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveViewModel
import com.konkuk.artium.ui.feature.community.screen.CommunityScreen
import com.konkuk.artium.ui.feature.community.screen.FreeBoardWritingScreen
import com.konkuk.artium.ui.feature.community.screen.FreeScreen
import com.konkuk.artium.ui.feature.community.screen.QnaDetailScreen
import com.konkuk.artium.ui.feature.community.screen.QnaScreen
import com.konkuk.artium.ui.feature.community.screen.QnaWritingScreen
import com.konkuk.artium.ui.feature.settings.screen.SettingWebViewScreen
import com.konkuk.artium.ui.feature.store.TicketsWebViewScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    start: Route = Route.WebSignIn
) {
    val frontUrl = BuildConfig.FRONT_BASE_URL
    val tokenViewModel: TokenViewModel = hiltViewModel()
    val sharedArchiveVM: ArchiveViewModel = hiltViewModel()
    NavHost(navController = navController, startDestination = Route.WebSignIn.path) {

        // 🔐 로그인 화면
        composable(Route.WebSignIn.path) {
            ArtiumWebView(
                url = "$frontUrl/signin",
                tokenManager = tokenViewModel.tokenManager,
                onLoginSuccess = {
                    navController.navigate(Route.Archive.path)
                },
                onWebViewCreated = {}

            )
        }

        // 🎟 티켓 화면 (구매 후 selectableWorks로 전달)
        composable(Route.WebTicket.path) {
            TicketsWebViewScreen(
                modifier = Modifier.fillMaxSize(),
                navController = navController,
                url = "$frontUrl/tickets",
                onSelectableWorksReceived = { works ->
                    sharedArchiveVM.loadSelectableWorksFromWeb(works)
                },
                archiveViewModel = sharedArchiveVM
            )
        }


        // 🟦 마이페이지
        composable(Route.WebMyPage.path) {
            ArtiumWebView(
                url = "$frontUrl/mypage",
                tokenManager = tokenViewModel.tokenManager,
                onWebViewCreated = {}
            )
        }

        // =======================================================
        // ⭐ 아카이브 메인 화면
        // =======================================================
        composable(Route.Archive.path) { backStackEntry ->
//            val archiveViewModel = hiltViewModel<ArchiveViewModel>(backStackEntry)
            LaunchedEffect(Unit) { sharedArchiveVM.loadArchiveMain() }

            ArchiveScreen(
                navController = navController,
                viewModel = sharedArchiveVM,

                // 카드 클릭 → 내가 본 작품 목록으로
                onCardClick = {
                    navController.navigate(Route.MyViewedWorks.path)
                },

                // 오른쪽 화살표 클릭 → 내가 본 작품 목록으로
                onArrowClick = {
                    navController.navigate(Route.MyViewedWorks.path)
                },

                // 하단 버튼 클릭 → 내가 본 작품 목록으로
                onButtonClick = {
                    navController.navigate(Route.MyViewedWorks.path)
                },

                // "작품 쓰기" 버튼
                onNavigateToWriteArtWork = {
                    navController.navigate(Route.WritingArtwork.createWriteRoute())
                },

                // 요약 카드에서 특정 아카이브 상세로 들어갈 때
                onNavigateToDetail = { workId ->
                    navController.navigate(
                        Route.MyArtworkDetail.createRoute(workId.toInt())
                    )
                },
                // ⭐⭐ 전체보기 버튼 → 여기 추가해야 함!!
                onNavigateToTotalWorks = {
                    navController.navigate(Route.MyViewedWorks.path)
                }
            )
        }


        // =======================================================
        // ⭐ 내가 본 작품 목록
        // =======================================================
        composable(Route.MyViewedWorks.path) {
            // LaunchedEffect(Unit) { sharedArchiveVM.loadArchiveList() }

            MyViewedWorksScreen(
                navController = navController,
                viewModel = sharedArchiveVM,

                // 글쓰기 버튼
                onNavigateToWriteArtWork = {
                    navController.navigate(Route.WritingArtwork.createWriteRoute())
                },

                // 작품 상세 보기 이동
                onNavigateToDetail = { workId ->
                    navController.navigate(
                        Route.MyArtworkDetail.createRoute(workId)
                    )
                }
            )
        }


        // =======================================================
        // ⭐ 글쓰기 / 수정 화면
        // =======================================================
        composable(
            route = "writing-artwork?workId={workId}",
            arguments = listOf(
                navArgument("workId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val id = entry.arguments?.getInt("workId") ?: -1

            LaunchedEffect(id) {
                sharedArchiveVM.enterWritingMode(id.takeIf { it != -1 })
            }

            WritingArtworkScreen(
                viewModel = sharedArchiveVM,
                onBackClick = { navController.popBackStack() },
                onSaveComplete = { newId ->
                    navController.navigate(Route.MyArtworkDetail.createRoute(newId)) {
                        popUpTo("writing-artwork") { inclusive = true }
                    }
                }
            )
        }

        // =======================================================
        // ⭐ 상세 화면 (보기)
        // =======================================================
        composable(
            route = Route.MyArtworkDetail.path,
            arguments = listOf(navArgument("workId") { type = NavType.IntType })
        ) { entry ->
            val workId = entry.arguments?.getInt("workId") ?: 0
            val vm = sharedArchiveVM

            LaunchedEffect(workId) {
                vm.loadDetail(workId)
            }

            MyArtWorkDetailScreen(
                navController = navController,
                workId = workId,
                viewModel = vm,
                onNavigateToEdit = { idToEdit ->
                    navController.navigate(Route.WritingArtwork.createEditRoute(idToEdit))
                }
            )
        }

        // =======================================================
        // ⭐ 커뮤니티 영역 (기존 그대로 유지)
        // =======================================================
        composable(Route.Community.path) {
            CommunityScreen(
                navController = navController,
                onNavigateToQnaList = { navController.navigate(CommunityRoute.QnaList.route) },
                onNavigateToFreeList = { navController.navigate(CommunityRoute.FreeList.route) }
            )
        }

        composable(CommunityRoute.QnaList.route) {
            QnaScreen(
                onBackClick = { navController.popBackStack() },
                onWriteClick = { navController.navigate(CommunityRoute.QnaWrite.route) },
                onPostClick = { postId ->
                    navController.navigate(CommunityRoute.CommunityDetail.createRoute(postId))
                }
            )
        }

        composable(CommunityRoute.QnaWrite.route) {
            QnaWritingScreen(
                onBackClick = { navController.popBackStack() },
                onSaveComplete = { updatedId ->
                    // 1단계: 수정 화면 제거
                    navController.popBackStack()

                    // 2단계: 상세 화면으로 이동
                    navController.navigate(CommunityRoute.CommunityDetail.createRoute(updatedId)) {
                        launchSingleTop = true
                    }
                }




            )
        }

        // ⭐ 통합된 상세 화면
        composable(
            route = CommunityRoute.CommunityDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val postId = entry.arguments?.getInt("id") ?: -1

            QnaDetailScreen(
                navController = navController,
                postId = postId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(CommunityRoute.FreeList.route) {
            FreeScreen(
                onBackClick = { navController.popBackStack() },
                onWriteClick = { navController.navigate(CommunityRoute.FreeWrite.route) },
                onPostClick = { postId ->
                    navController.navigate(CommunityRoute.CommunityDetail.createRoute(postId))
                }
            )
        }

        // Q&A 수정 전용 라우트
        composable(
            route = "edit/qna/{postId}",
            arguments = listOf(
                navArgument("postId") { type = NavType.IntType }
            )
        ) { entry ->
            val postId = entry.arguments?.getInt("postId") ?: -1

            QnaWritingScreen(
                postId = postId,
                onSaveComplete = { updatedId ->
                    navController.navigate(CommunityRoute.CommunityDetail.createRoute(updatedId)) {
                        popUpTo("edit/qna/$postId") { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

// 자유게시판 수정 전용 라우트
        composable(
            route = "edit/free/{postId}",
            arguments = listOf(
                navArgument("postId") { type = NavType.IntType }
            )
        ) { entry ->
            val postId = entry.arguments?.getInt("postId") ?: -1

            FreeBoardWritingScreen(
                postId = postId,
                onSaveComplete = { updatedId ->
                    navController.navigate(CommunityRoute.CommunityDetail.createRoute(updatedId)) {
                        popUpTo("edit/free/$postId") { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }


        composable(CommunityRoute.FreeWrite.route) {
            FreeBoardWritingScreen(
                onBackClick = { navController.popBackStack() },
                onSaveComplete = { newId ->
                    navController.navigate(CommunityRoute.CommunityDetail.createRoute(newId)) {
                        launchSingleTop = true
                    }
                }
            )
        }


        composable(
            route = "archive_detail/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("id") ?: 0
            val viewModel: ArchiveViewModel = hiltViewModel()

            MyArtWorkDetailScreen(
                navController = navController,
                workId = id,
                viewModel = viewModel
            )
        }



        // ==============================
        // ⭐ 설정 화면
        // ==============================
//        composable(Route.Setting.path) {
//            ArtiumWebView(
//                url = "$frontUrl/mypage",    // 실제 설정 페이지 URL로 변경
//                tokenManager = tokenViewModel.tokenManager
//            )
//        }

        composable(Route.Setting.path) {
            SettingWebViewScreen(
                navController = navController,
                tokenManager = tokenViewModel.tokenManager,
                archiveViewModel = sharedArchiveVM
            )
        }
    }
}
