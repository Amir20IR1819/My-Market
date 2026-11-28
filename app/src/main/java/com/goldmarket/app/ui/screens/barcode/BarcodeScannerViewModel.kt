package com.goldmarket.app.ui.screens.barcode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.goldmarket.app.GoldMarketApp
import com.goldmarket.app.data.model.Product
import com.goldmarket.app.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BarcodeScannerViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val _foundProduct = MutableStateFlow<Product?>(null)
    val foundProduct: StateFlow<Product?> = _foundProduct.asStateFlow()

    private var lastCode: String? = null

    fun onBarcodeDetected(code: String) {
        if (code == lastCode) return
        lastCode = code
        viewModelScope.launch {
            val product = repository.getProductByBarcode(code)
            _foundProduct.value = product
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GoldMarketApp)
                BarcodeScannerViewModel(app.repository)
            }
        }
    }
}
