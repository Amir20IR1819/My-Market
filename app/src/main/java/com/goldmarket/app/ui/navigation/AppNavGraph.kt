package com.goldmarket.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.goldmarket.app.ui.screens.dashboard.DashboardScreen
import com.goldmarket.app.ui.screens.products.ProductsScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }

        composable(Screen.Products.route) {
            ProductsScreen(navController = navController)
        }

        // صفحه افزودن/ویرایش کالا رو در مرحله بعد اضافه می‌کنیم
        composable(
            route = "${Screen.AddEditProduct.route}/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.LongType; defaultValue = -1L })
        ) {
            // بعداً
        }

        composable(Screen.AddEditProduct.route) {
            // بعداً
        }
    }
}
