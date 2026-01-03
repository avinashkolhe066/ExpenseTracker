package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

import com.example.expensetracker.data.db.AppDatabase
import com.example.expensetracker.data.db.entities.ExpenseEntity
import com.example.expensetracker.data.repository.ExpenseRepository
import com.example.expensetracker.ui.screens.AddExpenseScreen
import com.example.expensetracker.ui.screens.HomeScreen
import com.example.expensetracker.ui.screens.ProfileScreen
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme

// Screen navigation enum
enum class Screen {
    HOME, ADD_EXPENSE, PROFILE
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = AppDatabase.getInstance(this)
        val repository = ExpenseRepository(database.expenseDao())

        enableEdgeToEdge()

        setContent {
            ExpenseTrackerTheme {

                var currentScreen by remember { mutableStateOf(Screen.HOME) }
                val expenses by repository.getAllExpenses().collectAsState(initial = emptyList())

                // Handle back button press
                BackHandler(enabled = currentScreen != Screen.HOME) {
                    currentScreen = Screen.HOME
                }

                when (currentScreen) {
                    Screen.HOME -> {
                        HomeScreen(
                            expenses = expenses,
                            onAddExpenseClick = {
                                currentScreen = Screen.ADD_EXPENSE
                            },
                            onProfileClick = {
                                currentScreen = Screen.PROFILE
                            }
                        )
                    }
                    Screen.ADD_EXPENSE -> {
                        AddExpenseScreen(
                            onSave = { amount: Double, merchant: String, label: String, isCredit: Boolean ->
                                lifecycleScope.launch {
                                    repository.saveExpense(
                                        ExpenseEntity(
                                            amount = amount,
                                            merchant = merchant,
                                            label = label,
                                            rrn = System.currentTimeMillis().toString(),
                                            timestamp = System.currentTimeMillis(),
                                            isCredit = isCredit
                                        )
                                    )
                                }
                                currentScreen = Screen.HOME
                            },
                            onCancel = {
                                currentScreen = Screen.HOME
                            }
                        )
                    }
                    Screen.PROFILE -> {
                        ProfileScreen(
                            totalExpenses = expenses.filter { !it.isCredit }.sumOf { it.amount },
                            totalTransactions = expenses.size,
                            onBackClick = {
                                currentScreen = Screen.HOME
                            }
                        )
                    }
                }
            }
        }
    }
}
