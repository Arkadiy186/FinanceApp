package com.example.financeapp.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.calculateBalance
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

sealed interface HistoryState {
    data object Loading : HistoryState

    data class Ready(
        val transactions: List<Transaction>,
        val balance: Long,
    ) : HistoryState

    data object LoadFailed : HistoryState
}

sealed interface HistoryIntent {
    data object Retry : HistoryIntent
}

class HistoryViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<HistoryState>(HistoryState.Loading)
    val state = _state.asStateFlow()

    private var observation: Job? = null

    init {
        observeTransactions()
    }

    fun onIntent(intent: HistoryIntent) {
        when (intent) {
            HistoryIntent.Retry -> observeTransactions()
        }
    }

    private fun observeTransactions() {
        observation?.cancel()
        _state.value = HistoryState.Loading
        observation = viewModelScope.launch {
            flow { emitAll(repository.observeTransactions()) }
                .catch { _state.value = HistoryState.LoadFailed }
                .collect { transactions ->
                    val balance = transactions.calculateBalance()
                    _state.value = HistoryState.Ready(transactions, balance)
                }
        }
    }
}
