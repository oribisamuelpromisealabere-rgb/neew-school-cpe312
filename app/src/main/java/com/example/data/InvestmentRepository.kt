package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class InvestmentRepository(private val dao: InvestmentDao) {
    val portfolioState: Flow<PortfolioState?> = dao.getPortfolioState()
    val allTransactions: Flow<List<TransactionEntity>> = dao.getAllTransactions()

    suspend fun getOrCreateState(): PortfolioState {
        val currentState = portfolioState.firstOrNull()
        if (currentState == null) {
            val initialState = PortfolioState()
            dao.savePortfolioState(initialState)
            // Save initial transaction
            dao.insertTransaction(
                TransactionEntity(
                    type = "DEPOSIT",
                    amount = 5000.00,
                    note = "Initial seeding of demo portfolio"
                )
            )
            return initialState
        }
        return currentState
    }

    suspend fun executeDeposit(amount: Double, note: String) {
        val state = getOrCreateState()
        val newBalance = state.balance + amount
        val newDeposits = state.totalDeposits + amount
        val updatedState = state.copy(balance = newBalance, totalDeposits = newDeposits)
        
        dao.savePortfolioState(updatedState)
        dao.insertTransaction(
            TransactionEntity(
                type = "DEPOSIT",
                amount = amount,
                note = note.ifBlank { "Cash Deposit" }
            )
        )
    }

    suspend fun executeWithdraw(amount: Double, note: String): Boolean {
        val state = getOrCreateState()
        if (state.balance < amount) {
            return false // Insufficient funds
        }
        val newBalance = state.balance - amount
        val newWithdrawals = state.totalWithdrawals + amount
        val updatedState = state.copy(balance = newBalance, totalWithdrawals = newWithdrawals)

        dao.savePortfolioState(updatedState)
        dao.insertTransaction(
            TransactionEntity(
                type = "WITHDRAWAL",
                amount = amount,
                note = note.ifBlank { "Cash Withdrawal" }
            )
        )
        return true
    }

    suspend fun recordYield(change: Double, isProfit: Boolean) {
        val state = getOrCreateState()
        val finalChange = if (isProfit) change else -change
        val newBalance = (state.balance + finalChange).coerceAtLeast(0.0)
        val newEarnings = state.totalEarnings + finalChange
        val updatedState = state.copy(balance = newBalance, totalEarnings = newEarnings)

        dao.savePortfolioState(updatedState)
        dao.insertTransaction(
            TransactionEntity(
                type = if (isProfit) "YIELD" else "LOSS",
                amount = change,
                note = if (isProfit) "Market interest auto-yielded" else "Market price fluctuation adjustment"
            )
        )
    }

    suspend fun resetMockPortfolio() {
        dao.clearPortfolio()
        dao.clearTransactions()
        val initialState = PortfolioState()
        dao.savePortfolioState(initialState)
        dao.insertTransaction(
            TransactionEntity(
                type = "DEPOSIT",
                amount = 5000.00,
                note = "Initial seeding of demo portfolio"
            )
        )
    }
}
