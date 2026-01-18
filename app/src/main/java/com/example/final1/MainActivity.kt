package com.example.final1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.final1.ui.theme.Final1Theme // Import Twojego motywu

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val database = GameDatabase.getDatabase(context)
            val repository = GameRepository(database.gameHistoryDao(), database.configDao())

            val viewModelFactory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
                        @Suppress("UNCHECKED_CAST")
                        return GameViewModel(repository) as T
                    }
                    throw IllegalArgumentException("Unknown ViewModel class")
                }
            }

            val gameViewModel: GameViewModel = viewModel(factory = viewModelFactory)

            val config by gameViewModel.configState.collectAsState()

            Final1Theme(themeType = config.currentTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(gameViewModel = gameViewModel)
                }
            }
        }
    }
}

object Destinations {
    const val START_MENU = "start_menu"
    const val MODES_SCREEN = "modes_screen"
    const val GAMEPLAY_SCREEN = "gameplay_screen"
    const val SHOW_HISTORY = "show_history"
}

@Composable
fun AppNavigation(gameViewModel: GameViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Destinations.START_MENU
    ) {
        composable(Destinations.START_MENU) {
            StartMenuScreen(navController = navController, viewModel = gameViewModel)
        }
        composable(Destinations.MODES_SCREEN) {
            ModesScreen(navController = navController, viewModel = gameViewModel)
        }
        composable(Destinations.GAMEPLAY_SCREEN) {
            GameplayScreen(navController = navController, viewModel = gameViewModel)
        }
        composable(Destinations.SHOW_HISTORY) {
            ShowHistory(navController = navController, viewModel = gameViewModel)
        }
    }
}