package com.goldmarket.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.goldmarket.app.ui.screens.archive.SalesArchiveScreen
import com.goldmarket.app.ui.screens.barcode.BarcodeScannerScreen
import com.goldmarket.app.ui.screens.calculator.CalculatorScreen
import com.goldmarket.app.ui.screens.categories.CategoriesScreen
import com.goldmarket.app.ui.screens.dashboard.DashboardScreen
import com.goldmarket.app.ui.screens.debts.DebtsScreen
import com.goldmarket.app.ui.screens.invoice.InvoiceScreen
import com.goldmarket.app.ui.screens.products.AddEditProductScreen
import com.goldmarket.app.ui.screens.products.ProductsScreen
import com.goldmarket.app.ui.screens.settings.SettingsScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) { DashboardScreen(navController) }
        composable(Screen.Products.route) { ProductsScreen(navController) }
        composable(Screen.Categories.route) { CategoriesScreen(navController) }
        composable(Screen.Invoice.route) { InvoiceScreen(navController) }
        composable(Screen.SalesArchive.route) { SalesArchiveScreen(navController) }
        composable(Screen.Debts.route) { DebtsScreen(navController) }
        composable(Screen.Calculator.route) { CalculatorScreen(navController) }
        composable(Screen.Settings.route) { SettingsScreen(navController) }
        composable(Screen.BarcodeScanner.route) { BarcodeScannerScreen(navController) }

        composable(Screen.AddEditProduct.route) {
            AddEditProductScreen(navController)
        }
        composable(
            route = "${Screen.AddEditProduct.route}/{productId}",
            arguments = listOf(navArgument("productId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: -1L
            AddEditProductScreen(navController, productId)
        }
    }
}
