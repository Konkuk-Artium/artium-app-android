package com.konkuk.artium.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.konkuk.artium.ui.theme.ArtiumTheme

@Composable
fun ArtiumBottomBar(
    navController: NavController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Column(
        modifier = Modifier.background(ArtiumTheme.colors.white)
    ) {
        Divider(color = ArtiumTheme.colors.nv80, thickness = 1.dp)

        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            modifier = Modifier
                .background(ArtiumTheme.colors.white)
                .padding(vertical = 12.dp)
        ) {
            BottomNavItems.forEach { item ->
                val isSelected = currentRoute == item.route.path

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            navController.navigate(item.route.path) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        painterResource(id = item.iconRes),
                        contentDescription = null,
                        tint = if (isSelected) ArtiumTheme.colors.primary else ArtiumTheme.colors.s40
                    )

                    Text(
                        text = item.title,
                        color = if (isSelected) ArtiumTheme.colors.primary else ArtiumTheme.colors.s40,
                        fontSize = 12.sp
                    )

                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewArtiumBottomBar() {
    MaterialTheme {
        // 프리뷰는 NavController 필요 X → 더미 사용
        // 실제 앱에서는 NavGraph에서 NavController 넣어줌
    }
}
