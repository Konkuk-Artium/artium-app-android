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
import com.konkuk.artium.PurchasedWorkBridgeModel
import com.konkuk.artium.WebAppInterface
import com.konkuk.artium.data.di.TokenManager
import java.net.URL

// ArtiumWebView.kt
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ArtiumWebView(
    url: String,
    tokenManager: TokenManager, // TokenManager 인자 필요
    onLoginSuccess: () -> Unit = {},
    onPaymentRequest: (String, Int) -> Unit = { _, _ -> },
    onPaymentSuccess: (Int, Int) -> Unit = { _, _ -> },
    onPaymentFailed: (String) -> Unit = {},
    onPaymentCancel: () -> Unit = {},
    onWorksListReceived: (List<PurchasedWorkBridgeModel>) -> Unit = {},
    onWebViewCreated: (WebView) -> Unit,
    onPageFinished: (WebView) -> Unit = {},
    onProductIdDetected: (Int) -> Unit = {},
) {
    // 인증은 shouldInterceptRequest를 통해 헤더 주입 방식으로 처리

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
                onWebViewCreated(this)

                //  타사 쿠키 허용
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    cookieManager.setAcceptThirdPartyCookies(this, true)
                }

                // WebAppInterface 연결
                addJavascriptInterface(
                    WebAppInterface(
                        tokenManager = tokenManager,
                        onLoginSuccess = {
                            onLoginSuccess()
                        },
                        // 토큰을 수신하면 TokenManager에 저장
                        onTokenReceived = { token ->
                            tokenManager.saveAccessToken(token)
                            Log.d("WEB_BRIDGE", "Access Token received and saved.")
                        },
                        onPaymentRequest = onPaymentRequest,
                        onPaymentSuccess = onPaymentSuccess,
                        onPaymentFailed = onPaymentFailed,
                        onPaymentCancel = onPaymentCancel,
                        onWorksListReceived = onWorksListReceived
                    ),
                    "Android"
                )

                // --- WebViewClient: URL 로드 및 오류 처리 ---
                webViewClient = object : WebViewClient() {

                    @Suppress("OverridingDeprecatedMember", "DEPRECATION")
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        url: String?
                    ): WebResourceResponse? {
                        return null
                    }

                    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
                    @Suppress("OverridingDeprecatedMember", "DEPRECATION")
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        Log.d("INTERCEPT_DEBUG", "Request URL = ${request?.url}")
                        Log.d("INTERCEPT_DEBUG", "Headers = ${request?.requestHeaders}")
                        if (request == null) return null

                        val originalUrl = request.url.toString()

                        // 결제 PREPARE 요청일 때만 로그 강하게 찍기
                        if (originalUrl.contains("/payment/prepare")) {
                            Log.d("PAYMENT_DEBUG", "======================")
                            Log.d("PAYMENT_DEBUG", "🔥 PREPARE REQUEST DETECTED")
                            Log.d("PAYMENT_DEBUG", "URL = $originalUrl")
                            Log.d("PAYMENT_DEBUG", "Method = ${request.method}")
                            Log.d("PAYMENT_DEBUG", "Headers = ${request.requestHeaders}")
                            Log.d("PAYMENT_DEBUG", "Has Authorization = ${request.requestHeaders.keys.contains("Authorization")}")
                            Log.d("PAYMENT_DEBUG", "======================")
                        }
                        val token = tokenManager.getAccessToken()
                        val isPaymentListApi = originalUrl.contains("/payment/payment/list")
                        // 1) Next.js HTML 페이지는 절대 intercept 하면 안 됨
                        val isHtmlPage =
                            !originalUrl.contains("/api/") &&           // API 아님
                                    !originalUrl.contains("/payment/api/") &&
                                    !originalUrl.contains("/tickets/api/") &&
                                    !originalUrl.contains("/mypage/api/") &&
                                    !isPaymentListApi &&                        // 이 URL은 HTML이 아님! (예매내역 API)
                                    !originalUrl.contains("/_next/") &&         // 정적 폴더 제외
                                    !originalUrl.matches(".*\\.(js|css|png|jpg|jpeg|woff2?)$".toRegex()) // 정적 리소스 제외

                        if (isHtmlPage) {
                            return super.shouldInterceptRequest(view, request)
                        }


                        // 2) 토큰 없으면 WebView에 맡김
                        if (token == null) {
                            return super.shouldInterceptRequest(view, request)
                        }

                        // 3) API 요청만 토큰 주입 (정확하게 API만!)
                        val isBackendApiRequest =
                            originalUrl.contains("/api/") ||             // Next.js API
                                    originalUrl.contains("/payment/") ||
                                    originalUrl.contains("/mypage/api/") ||
                                    originalUrl.contains("/tickets/api/") ||
                                    isPaymentListApi                             // 예매내역 API도 강제로 API 취급


                        // prepare 는 intercept 하면 안됨
                        val isPrepareRequest = originalUrl.contains("/payment/prepare")

                        if (isPrepareRequest) {
                            Log.d("PAYMENT_DEBUG", "🚫 SKIP TOKEN INJECTION FOR PREPARE")
                            return super.shouldInterceptRequest(view, request)
                        }


                        if (!isBackendApiRequest) {
                            return super.shouldInterceptRequest(view, request)
                        }


                        // --- 기존 토큰 주입 로직 ---
                        try {
                            Log.d("WEBVIEW_TOKEN_INJECT", "Injecting token into: $originalUrl")
                            val connection = URL(originalUrl).openConnection()
                            request.requestHeaders.forEach { (k, v) ->
                                if (k.lowercase() != "authorization") connection.setRequestProperty(
                                    k,
                                    v
                                )
                            }
                            connection.setRequestProperty("Authorization", "Bearer $token")
                            connection.connect()

                            val mime =
                                connection.contentType?.substringBefore(";") ?: "application/json"
                            val encoding = connection.contentEncoding ?: "utf-8"

                            return WebResourceResponse(mime, encoding, connection.getInputStream())
                        } catch (e: Exception) {
                            return super.shouldInterceptRequest(view, request)
                        }
                    }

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
                        // request가 null이 아니면 처리
                        if (request != null && request.url.toString().contains("10.0.2.2:3000")) {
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

                        val regex = Regex("/(\\d+)$")
                        val productId = regex.find(url)?.groupValues?.get(1)?.toIntOrNull()

                        if (productId != null) {
                            Log.d("PRODUCT_ID", "🔥 URL에서 추출: $productId")
                            onProductIdDetected(productId)
                        }

                        // 1) market:// 스킴 처리
                        if (url.startsWith("market://")) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                view?.context?.startActivity(intent)
                                return true
                            } catch (e: Exception) {
                                Log.e("WEBVIEW_MARKET", "Market intent failed: $e")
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
                            url.startsWith("mpocket.online.ansimclick://") ||
                            url.startsWith("lotteappcard://") ||
                            url.startsWith("kb-acp://") ||
                            url.startsWith("v3mobile://") ||
                            url.startsWith("hdcardappcardansimclick://") ||
                            url.startsWith("kakaotalk://") ||
                            url.startsWith("payco://")
                        ) {
                            try {
                                val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME)

                                if (view?.context?.packageManager?.resolveActivity(
                                        intent,
                                        0
                                    ) != null
                                ) {
                                    view.context.startActivity(intent)
                                    return true
                                } else {
                                    val fallbackUrl = intent.getStringExtra("browser_fallback_url")
                                    if (!fallbackUrl.isNullOrEmpty()) {
                                        view?.loadUrl(fallbackUrl)
                                        return true
                                    }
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
                            return true
                        }


                        // 4) 결제 PG사 및 카드사 도메인 허용
                        if (url.contains("inicis.com") ||
                            url.contains("shinhancard.com") ||
                            url.contains("payco.com")
                        ) {
                            Log.d("WEBVIEW_URL_FLOW", "Allowed PG/Card URL: $url")
                            return false
                        }

                        // 5) 외부 URL 차단
                        return true
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        Log.d("WEBVIEW_URL_FLOW", "Page finished loading: $url")

                        // onPageFinished 콜백 호출 코드를 여기에 추가합니다.
                        if (view != null) {
                            // Unresolved reference 'onPageFinished' 에러는
                            // 이제 WebViewClient가 Composable 함수 스코프 내부에 정의되어 있으므로 해결됩니다.
                            onPageFinished(view)
                        }
                    }
                }


                // --- WebChromeClient: 팝업 및 UI 처리 ---
                webChromeClient = object : android.webkit.WebChromeClient() {

                    override fun onCreateWindow(
                        view: WebView?,
                        isDialog: Boolean,
                        isUserGesture: Boolean,
                        resultMsg: android.os.Message?
                    ): Boolean {
                        val transport = resultMsg?.obj as? WebView.WebViewTransport
                        if (transport != null && view != null) {
                            transport.webView = view
                            resultMsg.sendToTarget()
                            return true
                        }
                        return false
                    }

                    override fun onCloseWindow(window: WebView?) {
                        super.onCloseWindow(window)
                    }

                    override fun onJsAlert(
                        view: WebView?,
                        url: String?,
                        message: String?,
                        result: android.webkit.JsResult?
                    ): Boolean {
                        Log.d("WEBVIEW_JS_ALERT", "JS Alert received: $message")
                        result?.confirm()
                        return true
                    }
                }

                loadUrl(url)
            }
        }
    )
}