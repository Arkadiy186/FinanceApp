package com.example.financeapp

import android.app.Application
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.financeapp.data.RoomTransactionRepository
import com.example.financeapp.data.TransactionDatabase
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryViewModel

class FinanceApplication : Application() {
    private val repository: TransactionRepository by lazy {
        val database = TransactionDatabase.open(this)
        RoomTransactionRepository(database.transactionDao())
    }

    internal val transactionViewModelFactory: ViewModelProvider.Factory = viewModelFactory {
        initializer { HistoryViewModel(repository) }
        initializer { EditorViewModel(repository) }
    }
}
