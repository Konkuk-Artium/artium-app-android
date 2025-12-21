package com.konkuk.artium.ui.feature.archive.component

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.konkuk.artium.R


/**
 * 별점 표시 컴포넌트
 * - 0.5 단위 지원 (예: 3.5, 4.5 등)
 * - Figma 디자인 기반으로 별 5개 표시
 * - 각 별은 drawable 벡터 리소스 사용
 */
@Composable
fun RatingBar(
    rating: Float,
    onRatingChange: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier,
    starSize: Dp = 24.dp,
    tint: Color = Color(0xFFFFD700)
) {
    Row(modifier = modifier) {
        (1..5).forEach { starIndex ->
            val icon = when {
                rating >= starIndex -> R.drawable.ic_star_filled
                rating >= starIndex - 0.5f -> R.drawable.ic_star_half
                else -> R.drawable.ic_star_unfilled
            }
            Log.d("STAR_DEBUG", "rating=$rating index=$starIndex icon=$icon")

            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(starSize)
                    .clickable(enabled = onRatingChange != null) {
                        onRatingChange?.invoke(starIndex.toFloat())
                    }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RatingBarPreview() {
    var currentRating by remember { mutableStateOf(3.5f) }
    RatingBar(
        rating = currentRating,
        onRatingChange = { newRating -> currentRating = newRating })
}