package com.goldmarket.app.ui.screens.settings

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.goldmarket.app.GoldMarketApp
import com.goldmarket.app.data.repository.AppRepository
import com.goldmarket.app.util.BackupManager
import com.goldmarket.app.util.DateType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    private val backupManager = BackupManager(application, repository)

    private val _dateType = MutableStateFlow(DateType.SHAMSI)
    val dateType: StateFlow<DateType> = _dateType.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun setDateType(type: DateType) {
        _dateType.value = type
    }

    fun clearPriceUpdatedFlags() {
        viewModelScope.launch {
            repository.clearPriceUpdatedFlags()
            _message.value = "اعلان قیمت‌های جدید پاک شد"
        }
    }

    fun createBackup(uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = backupManager.createBackup(uri)
            _isLoading.value = false
            _message.value = if (result.isSuccess) {
                "پشتیبان‌گیری با موفقیت انجام شد"
            } else {
                "خطا در پشتیبان‌گیری: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun restoreBackup(uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = backupManager.restoreBackup(uri)
            _isLoading.value = false
            _message.value = if (result.isSuccess) {
                "بازیابی با موفقیت انجام شد"
            } else {
                "خطا در بازیابی: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GoldMarketApp)
                SettingsViewModel(app, app.repository)
            }
        }
    }
}
