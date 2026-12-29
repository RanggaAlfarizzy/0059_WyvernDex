package com.example.wyverndex.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object MonsterDetail : Screen("monster_detail/{monsterId}") {
        fun createRoute(monsterId: Int) = "monster_detail/$monsterId"
    }
    object Series : Screen("series")
    object Loadout : Screen("loadout")
    object HuntLog : Screen("hunt_log")
    object Users : Screen("users")
    object Profile : Screen("profile")
}
