package com.konkuk.artium.ui.feature.store

import android.util.Log
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.konkuk.artium.PurchasedWorkBridgeModel
import com.konkuk.artium.navigation.Route
import com.konkuk.artium.ui.common.ArtiumWebView
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveViewModel
import com.konkuk.artium.ui.feature.archive.viewmodel.SelectableWorkItemUiModel
import kotlinx.coroutines.flow.first


@Composable
fun TicketsWebViewScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    url: String,
    onSelectableWorksReceived: (List<SelectableWorkItemUiModel>) -> Unit,
    viewModel: TicketsWebViewViewModel = hiltViewModel(),
    archiveViewModel: ArchiveViewModel

) {
    // 함수 진입 시 즉시 실행되는 로그 추가
    Log.d("SCREEN_INIT", "TicketsWebViewScreen Composable 진입 확인.")

    val context = LocalContext.current
    Log.d("WEBVIEW", "Loading URL: $url")
    val webViewHolder = remember { mutableStateOf<WebView?>(null) }

    val SettingRoute = "setting_route"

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
        Log.d("REQ_PURCHASE", "🔥 WebView에 구매 목록 요청 보냄")
    }


    // ViewModel에서 ArchiveWritingViewModel의 onWorksReceivedFromWeb 함수를 사용하도록 로직 변경
    // 작품 리스트 전송 시 처리
    val onWorksReceived = remember {
        { worksList: List<PurchasedWorkBridgeModel> ->
            Log.d("TICKET_SCREEN", "🔥 받은 구매 작품 리스트: $worksList")
            val uiList = worksList.map {
                SelectableWorkItemUiModel(
                    id = it.productId.toInt(),
                    title = it.title,
                    viewDate = it.formattedDate,
                    thumbnailUrl = it.thumbnail ?: ""
                )
            }
            Log.d("TICKET_SCREEN", "🔥 변환된 UI 리스트: $uiList")
            archiveViewModel.loadSelectableWorksFromWeb(uiList)

//            navController.popBackStack()
//            navController.navigate(Route.WritingArtwork.createWriteRoute())

        }
    }


//// 3) TicketsWebViewScreen 열릴 때 자동 요청
//    LaunchedEffect(webViewHolder.value) {
//        if (webViewHolder.value != null) {
//            requestPurchaseList(webViewHolder.value)
//        }
//    }
//
// WebView 객체가 준비될 때 실행되도록 키 변경
    LaunchedEffect(webViewHolder.value) {
        val webView = webViewHolder.value
        if (webView != null) {
            // 이 블록이 실행되면 NAV_INIT이 찍힙니다.
            Log.d("NAV_INIT", "LaunchedEffect 시작. 데이터 수신 대기.")

            // first()를 사용하여 selectableWorks가 비어있지 않은 첫 번째 상태를 기다립니다.
            val worksState = archiveViewModel.uiState.first { state ->
                state.selectableWorks.isNotEmpty()
            }

            Log.d("NAV_LOG", "✅ 작품 목록 수신 확인: ${worksState.selectableWorks.size}개. 글쓰기 화면으로 이동.")
            navController.popBackStack()
            navController.navigate(Route.WritingArtwork.createWriteRoute())
        }
    }


    // WebView용 BackHandler
    BackHandler {
        val webView = webViewHolder.value

        if (webView != null && webView.canGoBack()) {
            val currentUrl = webView.url ?: ""

            // 로그인 페이지로 가려는 경우
            if (currentUrl.contains("/signin") || currentUrl.contains("/login")) {
                navController.navigate(Route.Archive.path) {
                    launchSingleTop = true
                }
            } else {
                webView.goBack()
            }
        } else {
            // 뒤로 갈 웹뷰 히스토리가 없으면 바로 아카이브로 이동
            navController.navigate(Route.Archive.path) {
                launchSingleTop = true
            }
        }
    }


    ArtiumWebView(
        url = url,
        tokenManager = viewModel.tokenManager, // TokenManager 전달
        onProductIdDetected = { productId ->
            Log.d("WEBVIEW_PRODUCT", "🎯 최종 productId: $productId")
            navController.navigate("write/$productId")
        },
        onWebViewCreated = { webView ->
            webViewHolder.value = webView
        },
        // 2. 페이지 로딩 완료 후 요청 (REQ_PURCHASE 문제 해결)
        onPageFinished = { webView ->
            requestPurchaseList(webView)
        },
        // 결제 요청 (Payment Gateway 띄우기 전 단계)
        onPaymentRequest = { title, price ->
            Log.d("PAYMENT_FLOW", "Payment request for: $title, $price")
        },

        // 결제 성공 신호
        onPaymentSuccess = { ticketId, amount ->
            Toast.makeText(context, "결제 성공! $ticketId / ${amount}원", Toast.LENGTH_LONG).show()

            // 현재 WebView 화면을 pop 하고 설정 탭으로 이동
            navController.popBackStack()
            navController.navigate(SettingRoute) // 설정 탭 경로로 이동
        },

        // 결제 실패
        onPaymentFailed = { reason ->
            Toast.makeText(context, "결제 실패: $reason", Toast.LENGTH_LONG).show()
        },

        // 결제 취소
        onPaymentCancel = {
            Toast.makeText(context, "결제 취소됨", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        },
        onWorksListReceived = onWorksReceived
    )

}