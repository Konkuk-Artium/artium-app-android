package com.konkuk.artium.ui.common

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.konkuk.artium.WebAppInterface

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ArtiumWebView(
    url: String,
    onLoginSuccess: () -> Unit = {}, // 기본값 빈 함수
    onPaymentRequest: (String, Int) -> Unit = { _, _ -> } // 🔥 결제 요청 콜백
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true

                // 🔥 여기서 WebAppInterface를 연결
                // 로그인용, 결제용 콜백을 모두 넣어줍니다.
                addJavascriptInterface(
                    WebAppInterface(
                        onLoginSuccess = onLoginSuccess,
                        onPaymentRequest = onPaymentRequest
                    ),
                    "Android"
                )

                webViewClient = WebViewClient()
                loadUrl(url)
            }
        }
    )
}