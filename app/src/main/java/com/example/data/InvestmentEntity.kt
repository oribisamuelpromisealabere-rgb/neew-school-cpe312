package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "portfolio_state")
data class PortfolioState(
    @PrimaryKey val id: Int = 1,
    val balance: Double = 5000.00, // Starts with a realistic seed balance of $5,000.00 for the simulation
    val totalDeposits: Double = 5000.00,
    val totalWithdrawals: Double = 0.00,
    val totalEarnings: Double = 0.00
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "DEPOSIT", "WITHDRAWAL", "YIELD" (interest), "LOSS" (market drop)
    val amount: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String
)
