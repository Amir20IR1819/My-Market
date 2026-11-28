package com.goldmarket.app.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Products : Screen("products")
    object AddEditProduct : Screen("add_edit_product")
    object Categories : Screen("categories")
    object Invoice : Screen("invoice")
    object SalesArchive : Screen("sales_archive")
    object Debts : Screen("debts")
    object Calculator : Screen("calculator")
    object Settings : Screen("settings")
    object BarcodeScanner : Screen("barcode_scanner")
}
