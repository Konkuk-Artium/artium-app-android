package com.konkuk.artium.ui.common

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.util.Log
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView
import com.konkuk.artium.WebAppInterface
import com.konkuk.artium.ui.feature.archive.viewmodel.SelectableWorkUiModel

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ArtiumWebView(
    url: String,
    onLoginSuccess: () -> Unit = {},
    onPaymentRequest: (String, Int) -> Unit = { _, _ -> },
    onPaymentSuccess: (Int, Int) -> Unit = { _, _ -> },
    onPaymentFailed: (String) -> Unit = {},
    onPaymentCancel: () -> Unit = {},
    onWorksListReceived: (List<SelectableWorkUiModel>) -> Unit = {},
    onWebViewCreated: (WebView) -> Unit = {}
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {

                // 🔥 WebView가 렌더링 프리징되는 문제 해결
                setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)

                // ⚙️ WebView Settings
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.loadsImagesAutomatically = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                settings.setSupportZoom(false)
                settings.builtInZoomControls = false
                settings.setSupportMultipleWindows(true) // 다중 창(팝업) 지원 활성화
                settings.javaScriptCanOpenWindowsAutomatically = true // JS가 창을 열도록 자동 허용

                // 🍪 Cookie/Session 설정
                val cookieManager = CookieManager.getInstance()
                cookieManager.setAcceptCookie(true)
                onWebViewCreated(this) // 인스턴스 전달
                // ⚡️ 타사 쿠키 허용 (결제 인증 문제 해결)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    cookieManager.setAcceptThirdPartyCookies(this, true)
                }

                // WebAppInterface 연결
                addJavascriptInterface(
                    WebAppInterface(
                        onLoginSuccess = onLoginSuccess,
                        onPaymentRequest = onPaymentRequest,
                        onPaymentSuccess = onPaymentSuccess,
                        onPaymentFailed = onPaymentFailed,
                        onPaymentCancel = onPaymentCancel,
                        onWorksListReceived = onWorksListReceived // 넘겨주기
                    ),
                    "Android"
                )

                // --- WebViewClient: URL 로드 및 오류 처리 ---
                webViewClient = object : WebViewClient() {

                    // 1. 테스트 환경용 SSL 인증 오류 무시 (HTTPS 문제 해결)
                    override fun onReceivedSslError(
                        view: WebView?,
                        handler: SslErrorHandler?,
                        error: SslError?
                    ) {
                        handler?.proceed()
                    }

                    @RequiresApi(Build.VERSION_CODES.M)
                    override fun onReceivedHttpError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        response: WebResourceResponse?
                    ) {
                        if (request != null && !request.isForMainFrame) {
                            Log.e("WEBVIEW_API_ERROR", "API Error URL: ${request.url}")
                            Log.e("WEBVIEW_API_ERROR", "Status Code: ${response?.statusCode}")
                        }
                        super.onReceivedHttpError(view, request, response)
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val url = request?.url.toString()
                        Log.d("WEBVIEW_URL_FLOW", "Attempting to load URL: $url")

                        // 1) market:// 스킴 (Play Store) 처리 (가장 먼저 처리)
                        if (url.startsWith("market://")) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                view?.context?.startActivity(intent)
                                return true // 시스템이 Play Store 앱을 실행하도록 하고 웹뷰 로드 중단
                            } catch (e: Exception) {
                                Log.e("WEBVIEW_MARKET", "Market intent failed: $e")
                                // market:// 실패 시, HTTPS Play Store 웹페이지로 대체
                                val httpUrl =
                                    "https://play.google.com/store/apps/details?id=" + url.substringAfter(
                                        "id="
                                    )
                                view?.loadUrl(httpUrl)
                                return true
                            }
                        }

                        // 2) 결제 intent:// 및 커스텀 스킴 처리
                        if (url.startsWith("intent://") ||
                            url.startsWith("shinhan://") ||
                            url.startsWith("ispmobile://") ||
                            url.startsWith("hdcardappcardansimclick://") ||
                            url.startsWith("mpocket://") ||
                            url.startsWith("app-link://") ||

                            // 삼성카드, 현대카드 스킴 추가
                            url.startsWith("mpocket.online.ansimclick://") || // 삼성카드
                            url.startsWith("lotteappcard://") ||             // 롯데카드 (선택)
                            url.startsWith("kb-acp://") ||                   // KB국민 앱카드 (선택)
                            url.startsWith("v3mobile://") ||                 // 기타 범용 스킴 (선택)
                            url.startsWith("hdcardappcardansimclick://") ||  // 현대카드 (기존에 있었지만 재확인)
                            url.startsWith("kakaotalk://") ||                // 카카오페이 앱 호출 (선택)
                            url.startsWith("payco://") // 페이코 스킴 추가
                        ) {
                            try {
                                val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)

                                // **앱 설치 여부 체크 및 실행**
                                if (view?.context?.packageManager?.resolveActivity(
                                        intent,
                                        0
                                    ) != null
                                ) {
                                    view.context.startActivity(intent)
                                    return true
                                } else {
                                    // 앱 미설치 시 Fallback 처리
                                    val fallbackUrl = intent.getStringExtra("browser_fallback_url")

                                    if (!fallbackUrl.isNullOrEmpty()) {
                                        view?.loadUrl(fallbackUrl) // 인텐트 내부에 있는 Play Store URL (market:// 또는 https://) 로드 시도
                                        return true
                                    }

                                    // Fallback URL이 없는 mVaccine 인텐트일 경우, Play Store HTTP URL로 강제 대체
                                    if (url.contains("mvaccine")) {
                                        val mVaccinePackageName = "com.TouchEn.mVaccine.webs"
                                        val playStoreHttpUrl =
                                            "https://play.google.com/store/apps/details?id=$mVaccinePackageName"
                                        view?.loadUrl(playStoreHttpUrl)
                                        return true
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e("WEBVIEW_INTENT", "Intent/Fallback execution failed: $e")
                            }
                            return true // 인텐트 로드는 항상 가로챔
                        }

                        // 3) Next.js 내부 라우팅 허용
                        if (url.contains("10.0.2.2:3000")) {
                            return false
                        }

                        // 4) 결제 PG사 및 카드사 도메인 허용
                        if (url.contains("inicis.com") ||
                            url.contains("shinhancard.com") ||
                            url.contains("payco.com")             // 페이코 도메인 추가
                        ) {
                            Log.d("WEBVIEW_URL_FLOW", "Allowed PG/Card URL: $url")
                            return false // 이 도메인들에 대한 로드는 허용합니다.
                        }

                        // 5) 외부 URL 차단
                        return true
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        Log.d("WEBVIEW_URL_FLOW", "Page finished loading: $url")
                    }
                }

                // --- WebChromeClient: 팝업 및 UI 처리 ---
                webChromeClient = object : android.webkit.WebChromeClient() {

                    // 팝업 창 생성 요청을 현재 웹뷰에 로드하도록 처리
                    override fun onCreateWindow(
                        view: WebView?,
                        isDialog: Boolean,
                        isUserGesture: Boolean,
                        resultMsg: android.os.Message?
                    ): Boolean {
                        // 팝업 URL을 현재 WebView에 강제로 로드하여 팝업으로 인한 멈춤 현상 방지
                        val transport = resultMsg?.obj as? WebView.WebViewTransport
                        if (transport != null && view != null) {
                            transport.webView = view
                            resultMsg.sendToTarget()
                            return true
                        }
                        return false
                    }

                    // 팝업 닫기 요청 시
                    override fun onCloseWindow(window: WebView?) {
                        super.onCloseWindow(window)
                    }

                    // JavaScript Alert 팝업 처리 (KG이니시스 '결제 진행중입니다' 팝업 해결)
                    override fun onJsAlert(
                        view: WebView?,
                        url: String?,
                        message: String?,
                        result: android.webkit.JsResult?
                    ): Boolean {
                        Log.d("WEBVIEW_JS_ALERT", "JS Alert received: $message")
                        // JS Alert는 무조건 확인(confirm) 처리하여 다음 단계로 진행
                        result?.confirm()
                        return true
                    }
                }

                loadUrl(url)
            }
        }
    )
}