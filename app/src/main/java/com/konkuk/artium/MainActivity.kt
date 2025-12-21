package com.konkuk.artium

import android.content.Context
import android.os.Bundle
import android.webkit.WebStorage
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import androidx.navigation.compose.rememberNavController
import com.konkuk.artium.navigation.NavGraph
import com.konkuk.artium.ui.feature.archive.screen.ArchiveScreen
import com.konkuk.artium.ui.theme.ArtiumTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. 앱 시작 시 WebView 캐시 초기화 호출
        clearWebViewCache(applicationContext)

        WindowCompat.setDecorFitsSystemWindows(window, true)
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightStatusBars = true

        setContent {
            ArtiumTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    val navController = rememberNavController()
                    NavGraph(navController = navController)
                }
            }
        }
    }

    // 2. WebView 캐시 초기화 함수 정의 (MainActivity 클래스의 멤버 함수)
    private fun clearWebViewCache(context: Context) {
        // WebView 객체를 생성하여 캐시를 지우는 작업은 UI 스레드에서 실행
        runOnUiThread {
            WebView(context).clearCache(true)
            WebView(context).clearHistory()
            WebView(context).clearFormData()
            WebStorage.getInstance().deleteAllData()
            // Log.d("WEBVIEW_CLEAN", "WebView cache completely cleared.")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ArtiumTheme {
        val fakeNav = rememberNavController()
        ArchiveScreen(
            navController = fakeNav,
            onCardClick = {},
            onArrowClick = {},
            onButtonClick = {},
            onNavigateToWriteArtWork = {},
            onNavigateToDetail = {}
        )
    }
}
