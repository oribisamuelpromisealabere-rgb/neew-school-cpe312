package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.data.InvestmentDatabase
import com.example.data.InvestmentRepository
import com.example.ui.InvestmentScreen
import com.example.ui.InvestmentViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    // Initialize Database & Repository
    val database = InvestmentDatabase.getDatabase(this)
    val repository = InvestmentRepository(database.investmentDao())
    val viewModel = InvestmentViewModel(repository)

    setContent {
      MyApplicationTheme(darkTheme = true) { // Default to Obsidian Dark theme for that clean premium look
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
          InvestmentScreen(
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }
}

