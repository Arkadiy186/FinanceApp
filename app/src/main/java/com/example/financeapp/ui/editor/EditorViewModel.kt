package com.example.financeapp.ui.editor

import androidx.annotation.MainThread
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.TransactionType
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class EditorStatus { EDITING, INVALID_INPUT, SAVING, SAVED, SAVE_FAILED }

data class EditorState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val status: EditorStatus = EditorStatus.EDITING,
)

sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeChanged(val type: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

class EditorViewModel(
    private val repository: TransactionRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(EditorState())
    val state = _state.asStateFlow()

    @MainThread
    fun onIntent(intent: EditorIntent) {
        val current = _state.value
        if (current.status == EditorStatus.SAVING) return

        _state.value = when (intent) {
            is EditorIntent.AmountChanged -> current.copy(amount = intent.value, status = EditorStatus.EDITING)

            is EditorIntent.DescriptionChanged -> current.copy(
                description = intent.value,
                status = EditorStatus.EDITING,
            )

            is EditorIntent.TypeChanged -> current.copy(type = intent.type, status = EditorStatus.EDITING)

            EditorIntent.Save -> return save(current)
        }
    }

    private fun save(current: EditorState) {
        val amount = current.amount.trim().toIntOrNull()
        val description = current.description.trim()
        if (amount == null || amount <= 0 || description.isEmpty()) {
            _state.value = current.copy(status = EditorStatus.INVALID_INPUT)
            return
        }

        val transaction = Transaction(
            id = 0L,
            amount = amount,
            type = current.type,
            description = description,
            signedAmount = if (current.type == TransactionType.INCOME) amount.toLong() else -amount.toLong(),
        )
        val saving = current.copy(description = description, status = EditorStatus.SAVING)
        _state.value = saving
        viewModelScope.launch {
            val status = try {
                repository.add(transaction)
                EditorStatus.SAVED
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                EditorStatus.SAVE_FAILED
            }
            _state.value = saving.copy(status = status)
        }
    }
}
