package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.TransactionType

@Composable
@Suppress("FunctionNaming")
fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit) {
    val enabled = state.status != EditorStatus.SAVING && state.status != EditorStatus.SAVED

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.transaction_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.type == TransactionType.INCOME,
                    onClick = { onIntent(EditorIntent.TypeChanged(TransactionType.INCOME)) },
                    label = { Text(stringResource(R.string.transaction_income)) },
                    enabled = enabled,
                )
                FilterChip(
                    selected = state.type == TransactionType.EXPENSE,
                    onClick = { onIntent(EditorIntent.TypeChanged(TransactionType.EXPENSE)) },
                    label = { Text(stringResource(R.string.transaction_expense)) },
                    enabled = enabled,
                )
            }
            EditorFields(state, enabled, onIntent)
            if (state.status == EditorStatus.SAVE_FAILED) {
                Text(stringResource(R.string.editor_save_failed), color = MaterialTheme.colorScheme.error)
            }
            Button(onClick = { onIntent(EditorIntent.Save) }, enabled = enabled) {
                Text(stringResource(R.string.editor_save))
            }
        }
    }
}

@Composable
@Suppress("FunctionNaming")
private fun EditorFields(state: EditorState, enabled: Boolean, onIntent: (EditorIntent) -> Unit) {
    val invalidInput = state.status == EditorStatus.INVALID_INPUT
    val amount = state.amount.trim().toIntOrNull()
    val amountHasError = invalidInput && (amount == null || amount <= 0)
    val descriptionHasError = invalidInput && state.description.isBlank()

    OutlinedTextField(
        value = state.amount,
        onValueChange = { onIntent(EditorIntent.AmountChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.transaction_amount)) },
        enabled = enabled,
        isError = amountHasError,
        supportingText = if (amountHasError) {
            { Text(stringResource(R.string.editor_amount_error)) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
    )
    OutlinedTextField(
        value = state.description,
        onValueChange = { onIntent(EditorIntent.DescriptionChanged(it)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.transaction_description)) },
        enabled = enabled,
        isError = descriptionHasError,
        supportingText = if (descriptionHasError) {
            { Text(stringResource(R.string.editor_description_error)) }
        } else {
            null
        },
    )
}
