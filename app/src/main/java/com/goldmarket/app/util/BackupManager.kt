package com.goldmarket.app.util

import android.content.Context
import android.net.Uri
import com.goldmarket.app.data.model.*
import com.goldmarket.app.data.repository.AppRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter

data class BackupData(
    val products: List<Product>,
    val categories: List<Category>,
    val invoices: List<Invoice>,
    val invoiceItems: List<InvoiceItem>,
    val debts: List<Debt>,
    val backupDate: Long = System.currentTimeMillis()
)

class BackupManager(
    private val context: Context,
    private val repository: AppRepository
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun createBackup(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val products = repository.getAllProducts().first()
            val categories = repository.getAllCategories().first()
            val invoices = repository.getAllInvoices().first()
            val debts = repository.getAllDebts().first()

            // گرفتن آیتم‌های فاکتور
            val allItems = mutableListOf<InvoiceItem>()
            invoices.forEach { inv ->
                allItems.addAll(repository.getInvoiceItems(inv.id))
            }

            val backup = BackupData(
                products = products,
                categories = categories,
                invoices = invoices,
                invoiceItems = allItems,
                debts = debts
            )

            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream).use { writer ->
                    writer.write(gson.toJson(backup))
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun restoreBackup(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val json = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).readText()
            } ?: return@withContext false

            val backup = gson.fromJson(json, BackupData::class.java)

            // پاک کردن داده‌های فعلی و وارد کردن جدید (ساده‌ترین روش)
            // توجه: در نسخه واقعی بهتر است از Transaction استفاده شود

            backup.categories.forEach { repository.insertCategory(it.copy(id = 0)) }
            backup.products.forEach { repository.insertProduct(it.copy(id = 0)) }
            backup.debts.forEach { repository.insertDebt(it.copy(id = 0)) }

            backup.invoices.forEach { invoice ->
                val newId = repository.insertInvoice(invoice.copy(id = 0))
                val items = backup.invoiceItems.filter { it.invoiceId == invoice.id }
                items.forEach { item ->
                    repository.insertInvoiceItem(item.copy(id = 0, invoiceId = newId))
                }
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
