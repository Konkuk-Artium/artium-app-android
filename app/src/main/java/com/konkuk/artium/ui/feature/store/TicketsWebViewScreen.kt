package com.konkuk.artium.ui.feature.store

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.konkuk.artium.ui.common.ArtiumWebView


@Composable
fun TicketsWebViewScreen(
    url: String
) {
    val context = LocalContext.current

    // 로컬 서버 스토어 주소 (Next.js 페이지 경로에 맞게 수정하세요!)
    // 예: http://10.0.2.2:3000/store 또는 /tickets


    ArtiumWebView(
        url = url,
        onPaymentRequest = { title, price ->
            Toast.makeText(context, "결제 요청: $title (${price}원)", Toast.LENGTH_SHORT).show()
        }
    )
}