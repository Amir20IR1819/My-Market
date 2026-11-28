package com.goldmarket.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.goldmarket.app.GoldMarketApp
import com.goldmarket.app.data.repository.AppRepository
import com.goldmarket.app.util.DateType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: AppRepository
) : ViewModel() {

    private val _dateType = MutableStateFlow(DateType.SHAMSI)
    val dateType: StateFlow<DateType> = _dateType.asStateFlow()

    fun setDateType(type: DateType) {
        _dateType.value = type
        // بعداً می‌توانیم در DataStore ذخیره کنیم
    }

    fun clearPriceUpdatedFlags() {
        viewModelScope.launch {
            repository.clearPriceUpdatedFlags()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GoldMarketApp)
                SettingsViewModel(app.repository)
            }
        }
    }
}
