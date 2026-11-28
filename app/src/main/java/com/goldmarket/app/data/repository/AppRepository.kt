package com.goldmarket.app.data.repository

import com.goldmarket.app.data.dao.CategoryDao
import com.goldmarket.app.data.dao.DebtDao
import com.goldmarket.app.data.dao.InvoiceDao
import com.goldmarket.app.data.dao.ProductDao
import com.goldmarket.app.data.model.Category
import com.goldmarket.app.data.model.Debt
import com.goldmarket.app.data.model.Invoice
import com.goldmarket.app.data.model.InvoiceItem
import com.goldmarket.app.data.model.Product
import kotlinx.coroutines.flow.Flow

class AppRepository(
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    private val invoiceDao: InvoiceDao,
    private val debtDao: DebtDao
) {

    // ========== Products ==========
    fun getAllProducts(): Flow<List<Product>> = productDao.getAllProducts()
    fun searchProducts(query: String): Flow<List<Product>> = productDao.searchProducts(query)
    fun getProductsByCategory(categoryId: Long): Flow<List<Product>> = productDao.getProductsByCategory(categoryId)
    fun getRecentlyUpdatedProducts(): Flow<List<Product>> = productDao.getRecentlyUpdatedProducts()
    fun getLowStockProducts(): Flow<List<Product>> = productDao.getLowStockProducts()
    
    suspend fun getProductById(id: Long) = productDao.getProductById(id)
    suspend fun getProductByBarcode(barcode: String) = productDao.getProductByBarcode(barcode)
    suspend fun insertProduct(product: Product) = productDao.insert(product)
    suspend fun updateProduct(product: Product) = productDao.update(product)
    suspend fun deleteProduct(product: Product) = productDao.delete(product)
    suspend fun clearPriceUpdatedFlags() = productDao.clearPriceUpdatedFlags()

    // ========== Categories ==========
    fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories()
    suspend fun getCategoryById(id: Long) = categoryDao.getCategoryById(id)
    suspend fun insertCategory(category: Category) = categoryDao.insert(category)
    suspend fun updateCategory(category: Category) = categoryDao.update(category)
    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)

    // ========== Invoices ==========
    fun getAllInvoices(): Flow<List<Invoice>> = invoiceDao.getAllInvoices()
    suspend fun getInvoiceById(id: Long) = invoiceDao.getInvoiceById(id)
    suspend fun getInvoiceItems(invoiceId: Long) = invoiceDao.getInvoiceItems(invoiceId)
    suspend fun insertInvoice(invoice: Invoice) = invoiceDao.insertInvoice(invoice)
    suspend fun insertInvoiceItem(item: InvoiceItem) = invoiceDao.insertInvoiceItem(item)
    suspend fun insertInvoiceItems(items: List<InvoiceItem>) = invoiceDao.insertInvoiceItems(items)
    suspend fun deleteInvoice(invoice: Invoice) = invoiceDao.deleteInvoice(invoice)
    suspend fun deleteInvoiceItems(invoiceId: Long) = invoiceDao.deleteInvoiceItems(invoiceId)

    // ========== Debts ==========
    fun getAllDebts(): Flow<List<Debt>> = debtDao.getAllDebts()
    fun getUnsettledDebts(): Flow<List<Debt>> = debtDao.getUnsettledDebts()
    suspend fun getDebtById(id: Long) = debtDao.getDebtById(id)
    suspend fun insertDebt(debt: Debt) = debtDao.insert(debt)
    suspend fun updateDebt(debt: Debt) = debtDao.update(debt)
    suspend fun deleteDebt(debt: Debt) = debtDao.delete(debt)
}
