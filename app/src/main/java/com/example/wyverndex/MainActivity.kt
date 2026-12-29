package com.example.wyverndex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.wyverndex.local.SessionManager
import com.example.wyverndex.navigation.WyvernDexNavGraph
import com.example.wyverndex.ui.theme.WyvernDexTheme
import com.example.wyverndex.viewmodel.*

class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()
    private val monsterViewModel: MonsterViewModel by viewModels()
    private val seriesViewModel: SeriesViewModel by viewModels()
    private val loadoutViewModel: LoadoutViewModel by viewModels()
    private val huntLogViewModel: HuntLogViewModel by viewModels()
    private val userViewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val sessionManager = SessionManager(applicationContext)

        setContent {
            WyvernDexTheme {
                WyvernDexNavGraph(
                    sessionManager = sessionManager,
                    authViewModel = authViewModel,
                    monsterViewModel = monsterViewModel,
                    seriesViewModel = seriesViewModel,
                    loadoutViewModel = loadoutViewModel,
                    huntLogViewModel = huntLogViewModel,
                    userViewModel = userViewModel
                )
            }
        }
    }
}
