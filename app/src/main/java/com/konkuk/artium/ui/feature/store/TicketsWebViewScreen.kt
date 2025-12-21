package com.konkuk.artium.ui.feature.store

import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.konkuk.artium.ui.common.ArtiumWebView
import com.konkuk.artium.ui.feature.archive.viewmodel.ArchiveWritingViewModel

@Composable
fun TicketsWebViewScreen(
    navController: NavController,
    url: String,
    archiveWritingViewModel: ArchiveWritingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    Log.d("WEBVIEW", "Loading URL: $url")

    // Navigation 함수 정의: 웹뷰를 닫고 메인 화면으로 이동
    val navigateToArchiveMain = {
        // 1. 현재 웹뷰 화면 닫기 (popBackStack)
        navController.popBackStack()
        // 2. 아카이브 메인 화면으로 이동
        navController.navigate("archive_main")
    }

    ArtiumWebView(
        url = url,

        // 결제 요청 (Payment Gateway 띄우기 전 단계)
        onPaymentRequest = { title, price ->
            // (필요 시) 네이티브 결제 모듈 호출 로직을 여기에 구현합니다.
            // 현재는 콘솔 로그만 남기도록 두어 간결하게 처리했습니다.
            Log.d("PAYMENT_FLOW", "Payment request for: $title, $price")
        },

        // 🔔 결제 완료 후, 웹에서 티켓 데이터(작품 목록)를 앱으로 전송할 때 호출
        // 🚨 데이터 수신이 최종 확인되면, 화면을 전환하여 웹뷰 멈춤 현상을 방지
        onWorksListReceived = { worksList ->
            // 1. ViewModel에 데이터 전달 (티켓 정보 저장/업데이트)
            archiveWritingViewModel.onWorksReceivedFromWeb(worksList)

            // 2. **데이터 처리 완료 후**, Navigation 실행 (웹뷰를 닫고 네이티브 화면으로 이동)
            navigateToArchiveMain()
        },

        // 결제 성공 신호 (데이터 수신 직전 또는 동시에 올 수 있는 단순 성공 알림)
        onPaymentSuccess = { ticketId, amount ->
            // 성공 알림만 사용자에게 보여줍니다. 화면 전환은 onWorksListReceived가 처리합니다.
            Toast.makeText(context, "결제 성공! $ticketId / ${amount}원", Toast.LENGTH_LONG).show()
        },

        // 결제 실패
        onPaymentFailed = { reason ->
            Toast.makeText(context, "결제 실패: $reason", Toast.LENGTH_LONG).show()
        },

        // 결제 취소
        onPaymentCancel = {
            Toast.makeText(context, "결제 취소됨", Toast.LENGTH_SHORT).show()
            // 결제 취소 시에는 바로 웹뷰를 닫고 이전 화면으로 복귀
            navController.popBackStack()
        }
    )
}