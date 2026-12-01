package com.example.financeapp.domain

import com.example.financeapp.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTest {
    @Test
    fun balanceCanExceedIntMaxValue() {
        val income = Transaction(
            id = 1L,
            amount = Int.MAX_VALUE,
            type = TransactionType.INCOME,
            description = "Income",
            signedAmount = Int.MAX_VALUE.toLong(),
        )
        val expense = Transaction(
            id = 3L,
            amount = 1,
            type = TransactionType.EXPENSE,
            description = "Expense",
            signedAmount = -1L,
        )
        val transactions = listOf(income, income.copy(id = 2L), expense)

        assertEquals(4_294_967_293L, transactions.calculateBalance())
    }
}
