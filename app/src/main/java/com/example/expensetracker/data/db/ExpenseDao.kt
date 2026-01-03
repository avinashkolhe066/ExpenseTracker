package com.example.expensetracker.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.expensetracker.data.db.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    // Get all expenses as Flow for real-time updates
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    // Insert expense (ignore if duplicate RRN)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExpense(expense: ExpenseEntity)

    // Check if transaction already exists
    @Query("SELECT * FROM expenses WHERE rrn = :rrn LIMIT 1")
    suspend fun getExpenseByRrn(rrn: String): ExpenseEntity?

    // 🔥 SMART SUGGESTION QUERY
    // Find most frequently used labels for a merchant
    @Query("""
        SELECT label, COUNT(label) as count
        FROM expenses
        WHERE merchant = :merchant
        GROUP BY label
        ORDER BY count DESC
        LIMIT 3
    """)
    suspend fun getTopLabelsForMerchant(
        merchant: String
    ): List<LabelFrequency>
}
