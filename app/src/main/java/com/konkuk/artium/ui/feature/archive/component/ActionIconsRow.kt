package com.konkuk.artium.ui.feature.archive.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.konkuk.artium.R
import com.konkuk.artium.ui.theme.ArtiumTheme

@Composable
fun ActionIconsRow(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {

        androidx.compose.material3.Icon(
            painter = painterResource(id = R.drawable.ic_rewrite),
            contentDescription = "수정하기",
            tint = ArtiumTheme.colors.black,
            modifier = Modifier
                .padding(end = 16.dp)
                .clickable { onEditClick() }
        )

        androidx.compose.material3.Icon(
            painter = painterResource(id = R.drawable.ic_delete),
            contentDescription = "삭제하기",
            tint = ArtiumTheme.colors.black,
            modifier = Modifier
                .clickable { onDeleteClick() }
        )
    }
}

