package com.konkuk.artium

import android.os.Handler
import android.os.Looper
import android.util.Log
import android.webkit.JavascriptInterface
import com.konkuk.artium.ui.feature.archive.viewmodel.SelectableWorkUiModel
import org.json.JSONArray
import org.json.JSONObject

class WebAppInterface(
    private val onLoginSuccess: () -> Unit,
    private val onPaymentRequest: (String, Int) -> Unit,
    private val onPaymentSuccess: (Int, Int) -> Unit,
    private val onPaymentFailed: (String) -> Unit,
    private val onPaymentCancel: () -> Unit,
    private val onWorksListReceived: (List<SelectableWorkUiModel>) -> Unit
) {

    private val mainHandler = Handler(Looper.getMainLooper())
    @JavascriptInterface
    fun sendData(jsonString: String) {
        // 기존의 postMessage 로직으로 파싱 및 처리를 위임합니다.
        postMessage(jsonString)
    }

    @JavascriptInterface
    fun postMessage(message: String) {
        Log.d("WEBVIEW_RAW_DATA", "🔥 Raw Message Received: $message")

        // JSON 파싱을 시도할 문자열을 정리
        var jsonMessage = message.trim()

        // 1. 단순 문자열 처리 (loginSuccess)
        if (jsonMessage == "loginSuccess") {
            mainHandler.post { onLoginSuccess() }
            return
        }

        // 2. JSON 이스케이프 오류 복구 로직 (최종 시도)
        if (jsonMessage.startsWith("\"") && jsonMessage.endsWith("\"")) {
            jsonMessage = jsonMessage.substring(1, jsonMessage.length - 1)
            jsonMessage = jsonMessage.replace("\\\"", "\"")
        }

        try {
            // 3. 복구된 문자열로 JSON 파싱 시도
            val json = JSONObject(jsonMessage)
            val type = json.optString("type")

            when (type) {

                "LOGIN_SUCCESS" -> {
                    mainHandler.post { onLoginSuccess() }
                }

                "authError" -> {
                    val detail = json.optString("detail")
                    val tokenStatus = json.optString("token")

                    // Logcat에 상세 에러 메시지 출력
                    Log.e("AUTH_DEBUG", "Next.js Error Report:")
                    Log.e("AUTH_DEBUG", "Detail: $detail")
                    Log.e("AUTH_DEBUG", "Token Status: $tokenStatus")
                }

                // 3) 결제 시작 요청 (웹 -> 네이티브)
                "PAYMENT" -> {
                    val data = json.optJSONObject("data")
                    val title = data?.optString("title") ?: "상품 정보 없음"
                    val price = data?.optInt("price") ?: 0

                    // 네이티브 앱에서 결제 모듈 실행 준비
                    mainHandler.post { onPaymentRequest(title, price) }
                }

                // PURCHASE_WORKS_LIST 처리 로직 수정 및 정리
                "PURCHASE_WORKS_LIST" -> {
                    // 1. JSONArray 추출 (optJSONArray는 null을 반환할 수 있음)
                    val worksArray: JSONArray? = json.optJSONArray("data")

                    if (worksArray != null) {
                        // 2. 하단 Helper 함수를 사용해 List<SelectableWorkUiModel>로 변환
                        val worksList = parseWorksArray(worksArray)

                        // 3. ViewModel로 데이터 전달 (필수)
                        mainHandler.post {
                            onWorksListReceived(worksList) // 최종 데이터 전달
                        }
                    } else {
                        Log.w("WEBVIEW", "PURCHASE_WORKS_LIST received but 'data' array is null.")
                    }
                }



                // 4) 결제 성공
                "PAYMENT_SUCCESS" -> {
                    val ticketId = json.optInt("ticketId")
                    val amount = json.optInt("amount")

                    mainHandler.post { onPaymentSuccess(ticketId, amount) }
                }

                // 5) 결제 실패
                "PAYMENT_FAILED" -> {
                    val reason = json.optString("reason")
                    mainHandler.post { onPaymentFailed(reason) }
                }

                // 6) 결제 취소
                "PAYMENT_CANCEL" -> {
                    mainHandler.post { onPaymentCancel() }
                }

                else -> {
                    Log.w("WEBVIEW", "Unknown message type: $type")
                }
            }

        } catch (e: Exception) {
            Log.e("WEBVIEW", "JSON Parsing Error", e)
        }
    }

    /**
     * JSON Array를 SelectableWorkUiModel 리스트로 변환하는 내부 함수
     * 웹에서 전달되는 JSON 구조:
     * { "productId": 12345, "title": "작품명", "viewDate": "2025-01-15T..." }
     */
    private fun parseWorksArray(jsonArray: JSONArray): List<SelectableWorkUiModel> {
        val list = mutableListOf<SelectableWorkUiModel>()

        for (i in 0 until jsonArray.length()) {
            val workJson = jsonArray.getJSONObject(i)

            val productId = workJson.optLong("productId")
            val title = workJson.optString("title")
            val viewDate = workJson.optString("viewDate") // YYYY-MM-DDTHH:MM:SSZ 형식

            // UI에 표시할 형식 (YYYY.MM.DD)으로 변환
            // T 앞부분만 가져와서 '-'를 '.'으로 변경
            val formattedDate = viewDate.substringBefore("T").replace('-', '.')

            list.add(
                SelectableWorkUiModel(
                    productId = productId,
                    title = title,
                    formattedDate = formattedDate
                )
            )
        }
        return list
    }
}