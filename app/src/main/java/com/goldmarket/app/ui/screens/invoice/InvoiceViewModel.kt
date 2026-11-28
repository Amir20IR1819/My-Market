package com.goldmarket.app.ui.screens.invoice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.goldmarket.app.GoldMarketApp
import com.goldmarket.app.data.model.Invoice
import com.goldmarket.app.data.model.InvoiceItem
import com.goldmarket.app.data.model.Product
import com.goldmarket.app.data.repository.AppRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

data class CartItem(
    val product: Product,
    val quantity: Double = 1.0,
    val unitPrice: Long = product.priceSingle,
    val totalPrice: Long = (product.priceSingle * quantity).toLong()
)

@OptIn(ExperimentalCoroutinesApi::class)
class InvoiceViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<Product>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) flowOf(emptyList())
            else repository.searchProducts(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _customerName = MutableStateFlow("")
    val customerName: StateFlow<String> = _customerName.asStateFlow()

    private val _discount = MutableStateFlow(0L)
    val discount: StateFlow<Long> = _discount.asStateFlow()

    private val _freeAmount = MutableStateFlow(0L)
    val freeAmount: StateFlow<Long> = _freeAmount.asStateFlow()

    val totalAmount: StateFlow<Long> = _cartItems
        .map { items -> items.sumOf { it.totalPrice } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val finalAmount: StateFlow<Long> = combine(totalAmount, _discount, _freeAmount) { total, disc, free ->
        (total - disc + free).coerceAtLeast(0)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun addToCart(product: Product) {
        val current = _cartItems.value.toMutableList()
        val existing = current.find { it.product.id == product.id }
        if (existing != null) {
            val index = current.indexOf(existing)
            val newQty = existing.quantity + 1
            current[index] = existing.copy(
                quantity = newQty,
                totalPrice = (existing.unitPrice * newQty).toLong()
            )
        } else {
            current.add(CartItem(product = product))
        }
        _cartItems.value = current
    }

    fun updateQuantity(productId: Long, quantity: Double) {
        _cartItems.value = _cartItems.value.map {
            if (it.product.id == productId) {
                it.copy(
                    quantity = quantity,
                    totalPrice = (it.unitPrice * quantity).toLong()
                )
            } else it
        }
    }

    fun removeFromCart(productId: Long) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun setDiscount(value: Long) {
        _discount.value = value
    }

    fun setFreeAmount(value: Long) {
        _freeAmount.value = value
    }

    fun setCustomerName(name: String) {
        _customerName.value = name
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _discount.value = 0L
        _freeAmount.value = 0L
        _customerName.value = ""
    }

    fun saveInvoice(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val items = _cartItems.value
            if (items.isEmpty()) return@launch

            val invoiceNumber = "INV-${SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())}"
            val total = totalAmount.value
            val disc = _discount.value
            val free = _freeAmount.value
            val final = finalAmount.value

            val invoiceId = repository.insertInvoice(
                Invoice(
                    invoiceNumber = invoiceNumber,
                    customerName = _customerName.value.ifBlank { null },
                    totalAmount = total,
                    discount = disc,
                    finalAmount = final,
                    freeAmount = free,
                    isPaid = true
                )
            )

            val invoiceItems = items.map {
                InvoiceItem(
                    invoiceId = invoiceId,
                    productId = it.product.id,
                    productName = it.product.name,
                    quantity = it.quantity,
                    unitPrice = it.unitPrice,
                    totalPrice = it.totalPrice,
                    isWeighted = it.product.isWeighted
                )
            }
            repository.insertInvoiceItems(invoiceItems)

            // کم کردن موجودی
            items.forEach { cartItem ->
                val product = cartItem.product
                val newStock = (product.stock - cartItem.quantity).coerceAtLeast(0.0)
                repository.updateProduct(product.copy(stock = newStock))
            }

            onSuccess()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GoldMarketApp)
                InvoiceViewModel(app.repository)
            }
        }
    }
}
