package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
    @Query("SELECT * FROM portfolio_state WHERE id = 1 LIMIT 1")
    fun getPortfolioState(): Flow<PortfolioState?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePortfolioState(state: PortfolioState)

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("DELETE FROM portfolio_state")
    suspend fun clearPortfolio()
}
