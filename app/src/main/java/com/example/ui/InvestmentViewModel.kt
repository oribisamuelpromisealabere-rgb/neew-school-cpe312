package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.InvestmentRepository
import com.example.data.PortfolioState
import com.example.data.TransactionEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class InvestmentViewModel(private val repository: InvestmentRepository) : ViewModel() {

    // Main portfolio state from database
    val portfolioState: StateFlow<PortfolioState> = repository.portfolioState
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PortfolioState()
        )

    // Complete transaction logs
    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Live balance history for real-time chart (updated on ticks/actions)
    private val _balanceHistory = MutableStateFlow<List<Double>>(emptyList())
    val balanceHistory: StateFlow<List<Double>> = _balanceHistory.asStateFlow()

    // Control parameters for the Real-Time Market Simulation
    private val _isSimulating = MutableStateFlow(true)
    val isSimulating: StateFlow<Boolean> = _isSimulating.asStateFlow()

    private var simulationJob: Job? = null

    init {
        // Initialize state & start market simulator
        viewModelScope.launch {
            val state = repository.getOrCreateState()
            
            // Seed initial chart points so the chart has beauty on first load
            val base = state.balance
            val initialPoints = List(12) { i ->
                base - (12 - i) * (Random.nextDouble(10.0, 40.0) - 20.0)
            }
            _balanceHistory.value = initialPoints + base
            
            startSimulation()
        }
    }

    private fun startSimulation() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            while (true) {
                if (_isSimulating.value) {
                    delay(3000) // update balance every 3 seconds live
                    
                    val currentState = portfolioState.value
                    val currentBalance = currentState.balance
                    
                    // 75% chance of profit, 25% chance of correction
                    val isProfit = Random.nextDouble() < 0.75
                    // Tiny random fluctuate factor: $0.05 to $0.45
                    val change = Random.nextDouble(0.05, 0.45)
                    
                    // Apply live change
                    repository.recordYield(change, isProfit)
                    
                    // Add to chart history (keep up to 30 elements for clean rolling display)
                    val updatedState = repository.getOrCreateState()
                    val history = _balanceHistory.value.toMutableList()
                    history.add(updatedState.balance)
                    if (history.size > 25) {
                        history.removeAt(0)
                    }
                    _balanceHistory.value = history
                } else {
                    delay(1000)
                }
            }
        }
    }

    fun toggleSimulation() {
        _isSimulating.value = !_isSimulating.value
    }

    fun deposit(amount: Double, note: String) {
        viewModelScope.launch {
            repository.executeDeposit(amount, note)
            recordChartPoint()
        }
    }

    fun withdraw(amount: Double, note: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val success = repository.executeWithdraw(amount, note)
            if (success) {
                recordChartPoint()
                onSuccess()
            } else {
                onError("Insufficient Funds. Max available: $${String.format("%.2f", portfolioState.value.balance)}")
            }
        }
    }

    fun resetPortfolio() {
        viewModelScope.launch {
            repository.resetMockPortfolio()
            val cleanState = repository.getOrCreateState()
            _balanceHistory.value = listOf(cleanState.balance)
        }
    }

    private fun recordChartPoint() {
        val history = _balanceHistory.value.toMutableList()
        history.add(portfolioState.value.balance)
        if (history.size > 25) {
            history.removeAt(0)
        }
        _balanceHistory.value = history
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
    }
}
