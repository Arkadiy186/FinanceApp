package com.example.financeapp.domain

import com.example.financeapp.TransactionType

data class Transaction(
    val id: Long,
    val amount: Int,
    val type: TransactionType,
    val description: String,
    val signedAmount: Long,
)

internal fun List<Transaction>.calculateBalance(): Long = sumOf(Transaction::signedAmount)
