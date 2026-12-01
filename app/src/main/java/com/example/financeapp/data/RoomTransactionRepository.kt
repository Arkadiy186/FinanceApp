package com.example.financeapp.data

import com.example.financeapp.TransactionType
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTransactionRepository(
    private val dao: TransactionDao,
) : TransactionRepository {
    override fun observeTransactions(): Flow<List<Transaction>> = dao.readAll().map { entities ->
        entities.map { entity ->
            val amount = entity.amount.toLong()
            Transaction(
                id = entity.id,
                amount = entity.amount,
                type = entity.type,
                description = entity.description,
                signedAmount = if (entity.type == TransactionType.INCOME) amount else -amount,
            )
        }
    }

    override suspend fun add(transaction: Transaction) {
        dao.insert(
            TransactionEntity(
                amount = transaction.amount,
                type = transaction.type,
                description = transaction.description,
            ),
        )
    }
}
