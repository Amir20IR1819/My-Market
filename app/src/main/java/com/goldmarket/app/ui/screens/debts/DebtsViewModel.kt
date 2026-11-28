package com.goldmarket.app.ui.screens.debts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.goldmarket.app.GoldMarketApp
import com.goldmarket.app.data.model.Debt
import com.goldmarket.app.data.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DebtsViewModel(
    private val repository: AppRepository
) : ViewModel() {

    val debts: StateFlow<List<Debt>> = repository.getAllDebts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addDebt(name: String, amount: Long, description: String?) {
        viewModelScope.launch {
            repository.insertDebt(
                Debt(customerName = name, amount = amount, description = description)
            )
        }
    }

    fun settleDebt(debt: Debt) {
        viewModelScope.launch {
            repository.updateDebt(
                debt.copy(isSettled = true, settlementDate = System.currentTimeMillis())
            )
        }
    }

    fun deleteDebt(debt: Debt) {
        viewModelScope.launch {
            repository.deleteDebt(debt)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as GoldMarketApp)
                DebtsViewModel(app.repository)
            }
        }
    }
}
