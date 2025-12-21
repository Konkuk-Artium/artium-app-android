package com.konkuk.artium.ui.feature.archive.component

import android.R.attr.id
import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.konkuk.artium.R
import com.konkuk.artium.ui.theme.ArtiumTheme

@Composable
fun WorkDropdownButton(
    modifier: Modifier = Modifier,
    selectedOption: String?,
    expanded: Boolean,
    onExpandChange: (Boolean) -> Unit,
    options: List<String>
) {
    Log.d("VM", "Selected productId = $id")
    // var expanded by remember { mutableStateOf(false) }
    // 버튼 UI만 남김
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArtiumTheme.colors.n87, RoundedCornerShape(12.dp))
            .clickable { onExpandChange(true) }   // 펼쳐라!
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(selectedOption ?: "작품 선택")

        Icon(
            painter = painterResource(id = R.drawable.ic_button_arrow_down),
            contentDescription = null
        )
    }
}


//
//@Preview(showBackground = true)
//@Composable
//fun PreviewWorkDropdownButton() {
//    var selected by remember { mutableStateOf<String?>(null) }
//    val reservations = listOf(
//        "오페라<토스카>",
//        "예매 내역 #2 (2025-10-28)",
//        "예매 내역 #3 (2025-10-20)"
//    )
//
//    ArtiumTheme {
//        WorkDropdownButton(
//            modifier = Modifier,
//            options = reservations,
//            selectedOption = selected,
//            onOptionSelected = { selected = it }
//        )
//    }
//}
