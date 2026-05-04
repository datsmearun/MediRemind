package com.mediremind.app.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddMedicine : Screen("add_medicine?medicineId={medicineId}") {
        fun createRoute(medicineId: Int? = null) =
            if (medicineId != null) "add_medicine?medicineId=$medicineId"
            else "add_medicine?medicineId=-1"
    }
    object MedicineDetail : Screen("medicine_detail/{medicineId}") {
        fun createRoute(medicineId: Int) = "medicine_detail/$medicineId"
    }
    object History : Screen("history")
    object Settings : Screen("settings")
}
