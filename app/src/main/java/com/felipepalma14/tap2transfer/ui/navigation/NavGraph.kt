package com.felipepalma14.tap2transfer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.felipepalma14.tap2transfer.ui.screens.home.HomeScreen
import com.felipepalma14.tap2transfer.ui.screens.sender.SenderScreen
import com.felipepalma14.tap2transfer.ui.screens.receiver.ReceiverScreen
import com.felipepalma14.tap2transfer.ui.screens.settings.SettingsScreen

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Settings : Screen("settings")
    data object Sender : Screen("sender")
    data object Receiver : Screen("receiver")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToSender = {
                    navController.navigate(Screen.Sender.route)
                },
                onNavigateToReceiver = {
                    navController.navigate(Screen.Receiver.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Sender.route) {
            SenderScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Receiver.route) {
            ReceiverScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
