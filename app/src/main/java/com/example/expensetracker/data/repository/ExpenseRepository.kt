package com.example.expensetracker.data.repository

import com.example.expensetracker.data.db.ExpenseDao
import com.example.expensetracker.data.db.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow

class ExpenseRepository(
    private val expenseDao: ExpenseDao
) {

    fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return expenseDao.getAllExpenses()
    }

    suspend fun saveExpense(expense: ExpenseEntity) {
        expenseDao.insertExpense(expense)
    }

    suspend fun isDuplicate(rrn: String): Boolean {
        return expenseDao.getExpenseByRrn(rrn) != null
    }

    suspend fun getSuggestedLabels(merchant: String): List<String> {
        return expenseDao
            .getTopLabelsForMerchant(merchant)
            .map { it.label }
    }
}



