package com.example.wyverndex.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.wyverndex.ui.theme.WyvernGold

data class NavigationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun WyvernDexBottomBar(
    currentRoute: String?,
    role: String?,
    onNavigate: (String) -> Unit,
    onReselect: (String) -> Unit = {}
) {
    val items = if (role == "ADMIN") {
        listOf(
            NavigationItem("home", "Monster", Icons.Default.Home),
            NavigationItem("series", "Seri", Icons.Default.Folder),
            NavigationItem("users", "Pengguna", Icons.Default.Group),
            NavigationItem("profile", "Profil", Icons.Default.AccountCircle)
        )
    } else {
        listOf(
            NavigationItem("home", "Monster", Icons.Default.Home),
            NavigationItem("loadout", "Loadout", Icons.Default.Folder),
            NavigationItem("hunt_log", "Jurnal", Icons.Default.Book),
            NavigationItem("profile", "Profil", Icons.Default.AccountCircle)
        )
    }

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (selected) {
                        onReselect(item.route)
                    } else {
                        onNavigate(item.route)
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = WyvernGold,
                    selectedTextColor = WyvernGold,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }
    }
}
