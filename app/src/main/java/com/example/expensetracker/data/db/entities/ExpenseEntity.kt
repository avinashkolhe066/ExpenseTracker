package com.example.expensetracker.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["amount"]),
        Index(value = ["merchant"]),
        Index(value = ["isCredit"]),
        Index(value = ["timestamp"])
    ]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val amount: Double,
    val merchant: String,
    val label: String,
    val rrn: String,
    val timestamp: Long,
    val isCredit: Boolean = false  // false = debit (expense), true = credit (income)
)
