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
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val invoices: List<Invoice> = emptyList(),
    val invoiceItems: List<InvoiceItem> = emptyList(),
    val debts: List<Debt> = emptyList(),
    val backupDate: Long = System.currentTimeMillis(),
    val version: Int = 1
)

class BackupManager(
    private val context: Context,
    private val repository: AppRepository
) {
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    suspend fun createBackup(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val products = repository.getAllProducts().first()
            val categories = repository.getAllCategories().first()
            val invoices = repository.getAllInvoices().first()
            val debts = repository.getAllDebts().first()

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
            } ?: return@withContext Result.failure(Exception("نتوانست فایل را باز کند"))

            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun restoreBackup(uri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val json = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).readText()
            } ?: return@withContext Result.failure(Exception("نتوانست فایل را بخواند"))

            val backup = gson.fromJson(json, BackupData::class.java)

            // وارد کردن دسته‌بندی‌ها
            backup.categories.forEach { category ->
                repository.insertCategory(category.copy(id = 0))
            }

            // وارد کردن کالاها
            backup.products.forEach { product ->
                repository.insertProduct(product.copy(id = 0))
            }

            // وارد کردن بدهکاران
            backup.debts.forEach { debt ->
                repository.insertDebt(debt.copy(id = 0))
            }

            // وارد کردن فاکتورها و آیتم‌ها
            backup.invoices.forEach { invoice ->
                val newInvoiceId = repository.insertInvoice(invoice.copy(id = 0))
                val relatedItems = backup.invoiceItems.filter { it.invoiceId == invoice.id }
                relatedItems.forEach { item ->
                    repository.insertInvoiceItem(
                        item.copy(id = 0, invoiceId = newInvoiceId)
                    )
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }
}
