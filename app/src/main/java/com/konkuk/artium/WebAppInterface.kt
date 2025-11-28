package com.konkuk.artium // 패키지명 본인 것에 맞게 확인!

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.JavascriptInterface
import org.json.JSONObject

class WebAppInterface(
    private val onLoginSuccess: () -> Unit,
    // 🔥결제 요청이 오면 실행할 함수 (제목, 가격을 전달받음)
    private val onPaymentRequest: (String, Int) -> Unit
) {

    @JavascriptInterface
    fun postMessage(message: String) {
        Log.d("WEBVIEW", "🔥 Received message: $message")

        val mainHandler = Handler(Looper.getMainLooper())

        try {
            // 1. 단순 문자열 처리 (혹시 모를 예전 코드 호환)
            if (message == "loginSuccess") {
                mainHandler.post { onLoginSuccess() }
                return
            }

            // 2. JSON 파싱
            val json = JSONObject(message)
            val type = json.optString("type")

            when (type) {
                // 로그인 성공 신호
                "LOGIN_SUCCESS", "loginSuccess" -> {
                    mainHandler.post { onLoginSuccess() }
                }

                // 🔥 결제 요청 신호 (웹에서 "type": "PAYMENT"로 보냈을 때)
                "PAYMENT" -> {
                    // 데이터 꺼내기 (웹에서 보낸 변수명과 일치해야 함)
                    val data = json.optJSONObject("data")
                    val title = data?.optString("title") ?: "상품 정보 없음"
                    val price = data?.optInt("price") ?: 0

                    Log.d("WEBVIEW", "💰 결제 요청 감지: $title / $price 원")

                    // 메인 스레드에서 액티비티로 전달
                    mainHandler.post {
                        onPaymentRequest(title, price)
                    }
                }

                else -> {
                    Log.w("WEBVIEW", "Unknown message type: $type")
                }
            }

        } catch (e: Exception) {
            Log.e("WEBVIEW", "JSON Parsing Error", e)
        }
    }
}