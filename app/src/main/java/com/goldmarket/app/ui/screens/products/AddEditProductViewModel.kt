package com.goldmarket.app.ui.screens.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.goldmarket.app.GoldMarketApp
import com.goldmarket.app.data.model.Category
import com.goldmarket.app.data.model.Product
import com.goldmarket.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditProductUiState(
    val name: String = "",
    val barcode: String = "",
    val priceSingle: String = "",
    val pricePack: String = "",
    val pricePerKg: String = "",
    val stock: String = "0",
    val minStock: String = "0",
    val isCigarette: Boolean = false,
    val isWeighted: Boolean = false,
    val categoryId: Long? = null,
    val imagePath: String? = null,
    val isEditMode: Boolean = false,
    val productId: Long = -1L
)

class AddEditProductViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditProductUiState())
    val uiState: StateFlow<AddEditProductUiState> = _uiState.asStateFlow()

    val categories: StateFlow<List<Category>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun loadProduct(id: Long) {
        viewModelScope.launch {
            val product = repository.getProductById(id) ?: return@launch
            _uiState.update {
                it.copy(
                    name = product.name,
                    barcode = product.barcode ?: "",
                    priceSingle = product.priceSingle.toString(),
                    pricePack = product.pricePack.toString(),
                    pricePerKg = product.pricePerKg.toString(),
                    stock = product.stock.toString(),
                    minStock = product.minStock.toString(),
                    isCigarette = product.isCigarette,
                    isWeighted = product.isWeighted,
                    categoryId = product.categoryId,
                    imagePath = product.imagePath,
                    isEditMode = true,
                    productId = product.id
                )
            }
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onBarcodeChange(value: String) = _uiState.update { it.copy(barcode = value) }
    fun onPriceSingleChange(value: String) = _uiState.update { it.copy(priceSingle = value.filter { c -> c.isDigit() }) }
    fun onPricePackChange(value: String) = _uiState.update { it.copy(pricePack = value.filter { c -> c.isDigit() }) }
    fun onPricePerKgChange(value: String) = _uiState.update { it.copy(pricePerKg = value.filter { c -> c.isDigit() }) }
    fun onStockChange(value: String) = _uiState.update { it.copy(stock = value) }
    fun onMinStockChange(value: String) = _uiState.update { it.copy(minStock = value) }
    fun onIsCigaretteChange(value: Boolean) = _uiState.update { it.copy(isCigarette = value) }
    fun onIsWeightedChange(value: Boolean) = _uiState.update { it.copy(isWeighted = value) }
    fun onCategorySelected(id: Long?) = _uiState.update { it.copy(categoryId = id) }
    fun onImageSelected(path: String) = _uiState.update { it.copy(imagePath = path) }

    fun saveProduct(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.name.isBlank() || state.priceSingle.isBlank()) return

        viewModelScope.launch {
            val priceSingle = state.priceSingle.toLongOrNull() ?: 0L
            val oldProduct = if (state.isEditMode) repository.getProductById(state.productId) else null
            val isPriceChanged = oldProduct != null && oldProduct.priceSingle != priceSingle

            val product = Product(
                id = if (state.isEditMode) state.productId else 0,
                name = state.name.trim(),
                barcode = state.barcode.trim().ifBlank { null },
                categoryId = state.categoryId,
                imagePath = state.imagePath,
                priceSingle = priceSingle,
                pricePack = state.pricePack.toLongOrNull() ?: 0L,
                isCigarette = state.isCigarette,
                isWeighted = state.isWeighted,
                pricePerKg = state.pricePerKg.toLongOrNull() ?: 0L,
                stock = state.stock.toDoubleOrNull() ?: 0.0,
                minStock = state.minStock.toDoubleOrNull() ?: 0.0,
                isPriceUpdated = isPriceChanged || !state.isEditMode,
                createdAt = oldProduct?.createdAt ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            if (state.isEditMode) {
                repository.updateProduct(product)
            } else {
                repository.insertProduct(product)
            }
            onSuccess()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GoldMarketApp)
                AddEditProductViewModel(app.repository)
            }
        }
    }
}
