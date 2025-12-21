package com.konkuk.artium.ui.feature.settings.screen

import android.util.Log
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import com.konkuk.artium.BuildConfig
import com.konkuk.artium.PurchasedWorkBridgeModel
import com.konkuk.artium.data.di.TokenManager
import com.konkuk.artium.navigation.Route
import com.konkuk.artium.ui.common.ArtiumWebView
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveViewModel
import com.konkuk.artium.ui.feature.archive.viewmodel.SelectableWorkItemUiModel

@Composable
fun SettingWebViewScreen(
    navController: NavController,
    tokenManager: TokenManager,
    archiveViewModel: ArchiveViewModel
) {
    // 1. Archive ViewModel 주입 (공유된 데이터 저장소)

    // webView 변수를 remember로 관리
    val webViewHolder = remember { androidx.compose.runtime.mutableStateOf<WebView?>(null) }


    fun requestPurchaseList(webView: WebView?) {
        webView?.evaluateJavascript(
            """
        window.dispatchEvent(
            new MessageEvent('message', { 
                data: JSON.stringify({ type: "REQUEST_PURCHASE_WORKS" }) 
            })
        )
        """.trimIndent(),
            null
        )
        Log.d("REQ_PURCHASE_SETTING", "🔥 WebView에 구매 목록 요청 보냄 (설정)")
    }

    // 작품 리스트 수신 시 처리
    val onWorksReceived = remember {
        try {
            { worksList: List<PurchasedWorkBridgeModel> ->
                Log.d("TICKET_SCREEN_SETTING", "🔥 받은 구매 작품 리스트 (설정): $worksList")
                val uiList = worksList.map {
                    SelectableWorkItemUiModel(
                        id = it.productId.toInt(),
                        title = it.title,
                        viewDate = it.formattedDate,
                        thumbnailUrl = it.thumbnail ?: ""
                    )
                }
                // ⭐ 1. Log.d를 ViewModel 호출보다 먼저 실행합니다. (순서 변경)
                Log.d("VM_SAVE_CHECK", "ViewModel 저장 요청 완료. 리스트 크기: ${uiList.size}")

                // ⭐ 2. 이 함수는 Unit을 반환하므로, 마지막 줄에 두어 람다 전체가 Unit을 반환하게 합니다.
                archiveViewModel.loadSelectableWorksFromWeb(uiList)}
        } catch (e: Exception) {
            TODO("Not yet implemented")
        }
    }


    BackHandler {
        // 1) WebView 완전 파괴 (remember 상태를 사용하도록 변경)
        webViewHolder.value?.destroy()
        webViewHolder.value = null

        // 2) 현재 Setting WebView composable 제거 & 아카이브 화면으로 이동
        navController.navigate(Route.Archive.path) {
            popUpTo(Route.Archive.path) { inclusive = true } // 현재 경로 제거 및 아카이브로 이동
            launchSingleTop = true
        }
    }

    ArtiumWebView(
        url = "${BuildConfig.FRONT_BASE_URL}/mypage",
        tokenManager = tokenManager,
        onWebViewCreated = { created ->
            webViewHolder.value = created
        },
        // 3. 페이지 로딩 완료 후 요청
        onPageFinished = { webView ->
            requestPurchaseList(webView)
        },
        // 4. 작품 리스트 수신 콜백 연결
        onWorksListReceived = onWorksReceived
    )
}