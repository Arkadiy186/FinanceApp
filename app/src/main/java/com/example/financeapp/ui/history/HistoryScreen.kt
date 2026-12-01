package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.TransactionType
import com.example.financeapp.domain.Transaction

@Composable
@Suppress("FunctionNaming")
fun HistoryScreen(state: HistoryState, onRetry: () -> Unit, onAddTransaction: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.transaction_history),
                style = MaterialTheme.typography.headlineMedium,
            )
            when (state) {
                HistoryState.Loading -> Text(stringResource(R.string.transaction_loading))

                HistoryState.LoadFailed -> {
                    Text(
                        stringResource(R.string.history_load_failed),
                        color = MaterialTheme.colorScheme.error,
                    )
                    Button(onClick = onRetry) {
                        Text(stringResource(R.string.history_retry))
                    }
                }

                is HistoryState.Ready -> HistoryContent(state, onAddTransaction)
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun HistoryContent(state: HistoryState.Ready, onAddTransaction: () -> Unit) {
    Text(
        stringResource(R.string.history_balance, state.balance),
        style = MaterialTheme.typography.titleLarge,
    )
    Button(onClick = onAddTransaction) {
        Text(stringResource(R.string.history_add_transaction))
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(state.transactions.asReversed(), key = Transaction::id) { transaction ->
            val row = when (transaction.type) {
                TransactionType.INCOME -> R.string.transaction_history_income
                TransactionType.EXPENSE -> R.string.transaction_history_expense
            }
            Text(stringResource(row, transaction.description, transaction.amount))
        }
    }
}
