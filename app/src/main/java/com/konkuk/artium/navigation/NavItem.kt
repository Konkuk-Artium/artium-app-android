package com.konkuk.artium.navigation

import com.konkuk.artium.R

data class BottomNavItem(
    val route: Route,
    val title: String,
    val iconRes: Int
)


val BottomNavItems = listOf(
    BottomNavItem(Route.Archive, "Archive", R.drawable.ic_archive),
    BottomNavItem(Route.Community, "Community", R.drawable.ic_community),
    BottomNavItem(Route.WebTicket, "Ticket", R.drawable.ic_store),
    BottomNavItem(Route.Setting, "Setting", R.drawable.ic_settings),
)

