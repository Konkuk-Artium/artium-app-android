package com.konkuk.artium

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.JavascriptInterface
import com.konkuk.artium.data.di.TokenManager
import org.json.JSONArray
import org.json.JSONObject

// 🔵 WebView ↔ Native 브릿지 전용 데이터 모델
data class PurchasedWorkBridgeModel(
    val purchaseId: Int,
    val productId: Long,
    val title: String,
    val formattedDate: String,
    val thumbnail: String?
)

class WebAppInterface(
    private val tokenManager: TokenManager,
    private val onLoginSuccess: () -> Unit,
    private val onPaymentRequest: (String, Int) -> Unit,
    private val onPaymentSuccess: (Int, Int) -> Unit,
    private val onPaymentFailed: (String) -> Unit,
    private val onPaymentCancel: () -> Unit,
    private val onTokenReceived: (String) -> Unit,
    private val onWorksListReceived: (List<PurchasedWorkBridgeModel>) -> Unit,
) {

    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun sendData(jsonString: String) {
        postMessage(jsonString)
    }

    @JavascriptInterface
    fun receiveTokenFromWeb(token: String) {
        Log.d("WEB_BRIDGE", "Token received from web: ${token.take(10)}...")

        onTokenReceived(token)

        mainHandler.post {
            onLoginSuccess()
        }
    }

    @JavascriptInterface
    fun postMessage(message: String) {
        Log.d("WEBVIEW_BRIDGE_LOG", "Data received for parsing: ${message.take(80)}...")
        Log.d("WEBVIEW_RAW_DATA", "🔥 Raw Message Received: $message")

        var jsonMessage = message.trim()

        if (jsonMessage == "loginSuccess") {
            mainHandler.post { onLoginSuccess() }
            return
        }

        // JSON 이스케이프 복구
        if (jsonMessage.startsWith("\"") && jsonMessage.endsWith("\"")) {
            jsonMessage = jsonMessage.substring(1, jsonMessage.length - 1)
            jsonMessage = jsonMessage.replace("\\\"", "\"")
        }

        try {
            val json = JSONObject(jsonMessage)
            val type = json.optString("type")

            when (type) {

                "LOGIN_SUCCESS" -> {
                    val accessToken = json.optString("accessToken")
                    val refreshToken = json.optString("refreshToken")
                    val userId = json.optString("userId")

                    Log.d("WEBVIEW_LOGIN", "🔥 LOGIN_SUCCESS received from WebView")
                    Log.d("WEBVIEW_LOGIN", "Token = ${accessToken.take(10)}..., UserId = $userId")

                    // TokenManager 저장
                    tokenManager.saveAccessToken(accessToken)
                    // tokenManager.saveRefreshToken(refreshToken)
                    tokenManager.saveUserId(userId)

                    mainHandler.post { onLoginSuccess() }
                }


                "authError" -> {
                    Log.e("AUTH_DEBUG", "Detail: ${json.optString("detail")}")
                    Log.e("AUTH_DEBUG", "Token Status: ${json.optString("token")}")
                }

                // 🔵 결제 요청
                "PAYMENT" -> {
                    val data = json.optJSONObject("data")
                    val title = data?.optString("title") ?: "상품 정보 없음"
                    val price = data?.optInt("price") ?: 0
                    mainHandler.post { onPaymentRequest(title, price) }
                }

                // 🔵 구매한 작품 목록 전달
                "PURCHASE_WORKS_LIST" -> {
                    val worksArray = json.optJSONArray("data")
                    val worksList = parseWorksArray(worksArray)
                    mainHandler.post { onWorksListReceived(worksList) }
                }

                // 🔵 결제 성공
                "PAYMENT_SUCCESS" -> {
                    mainHandler.post {
                        onPaymentSuccess(json.optInt("ticketId"), json.optInt("amount"))
                    }
                }

                // 🔵 결제 실패
                "PAYMENT_FAILED" -> {
                    mainHandler.post {
                        onPaymentFailed(json.optString("reason"))
                    }
                }

                // 🔵 결제 취소
                "PAYMENT_CANCEL" -> {
                    mainHandler.post { onPaymentCancel() }
                }

                else -> Log.w("WEBVIEW", "Unknown message type: $type")
            }

        } catch (e: Exception) {
            Log.e("WEBVIEW", "JSON Parsing Error", e)
        }
    }

    // --------------------------
    // 🔵 구매 작품 배열 파싱 함수
    // --------------------------

    private fun parseWorksArray(jsonArray: JSONArray?): List<PurchasedWorkBridgeModel> {
        if (jsonArray == null) return emptyList()

        val list = mutableListOf<PurchasedWorkBridgeModel>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val purchaseId = obj.optInt("purchaseId")
            val productId = obj.optLong("productId")
            val title = obj.optString("title")
            val viewDate = obj.optString("viewDate")
            val thumbnail = obj.optString("thumbnailUrl", null)
            Log.d(
                "BRIDGE_PARSE",
                "🔥 parsed item → purchaseId=$purchaseId / productId=$productId / title=$title / date=$viewDate"
            )

            val formattedDate = viewDate
                .substringBefore("T")
                .replace('-', '.')

            list.add(
                PurchasedWorkBridgeModel(
                    purchaseId = purchaseId,
                    productId = productId,
                    title = title,
                    formattedDate = formattedDate,
                    thumbnail = thumbnail
                )
            )
        }

        return list
    }
}