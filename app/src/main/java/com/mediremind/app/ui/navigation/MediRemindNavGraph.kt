package com.mediremind.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mediremind.app.ui.screens.addmedicine.AddMedicineScreen
import com.mediremind.app.ui.screens.detail.MedicineDetailScreen
import com.mediremind.app.ui.screens.history.HistoryScreen
import com.mediremind.app.ui.screens.home.HomeScreen
import com.mediremind.app.ui.screens.settings.SettingsScreen

@Composable
fun MediRemindNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onAddMedicine = { navController.navigate(Screen.AddMedicine.createRoute()) },
                onMedicineClick = { id -> navController.navigate(Screen.MedicineDetail.createRoute(id)) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }

        composable(
            route = Screen.AddMedicine.route,
            arguments = listOf(
                navArgument("medicineId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStack ->
            val medicineId = backStack.arguments?.getInt("medicineId")?.takeIf { it != -1 }
            AddMedicineScreen(
                medicineId = medicineId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.MedicineDetail.route,
            arguments = listOf(
                navArgument("medicineId") { type = NavType.IntType }
            )
        ) { backStack ->
            val medicineId = backStack.arguments!!.getInt("medicineId")
            MedicineDetailScreen(
                medicineId = medicineId,
                onNavigateBack = { navController.popBackStack() },
                onEditMedicine = { id ->
                    navController.navigate(Screen.AddMedicine.createRoute(id))
                }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable(Screen.Settings.route) {
            SettingsScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
