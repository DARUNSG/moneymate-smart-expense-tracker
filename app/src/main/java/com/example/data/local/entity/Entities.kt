package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val category: String,
    val dateMillis: Long,
    val note: String = "",
    val source: String = "MANUAL", // "MANUAL", "SMS", "NOTIFICATION", "UPI"
    val rawMessageSnippet: String? = null
)

@Entity(tableName = "inbox_items")
data class InboxItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val rawText: String,
    val extractedTitle: String,
    val extractedAmount: Double,
    val extractedType: String, // "EXPENSE" or "INCOME"
    val extractedCategory: String,
    val extractedDateMillis: Long,
    val merchant: String,
    val accountInfo: String? = null,
    val isDuplicate: Boolean = false,
    val duplicateReason: String? = null,
    val status: String = "PENDING", // "PENDING", "APPROVED", "DISCARDED"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val targetAmount: Double,
    val currentSaved: Double,
    val targetDateMillis: Long,
    val iconName: String = "flag"
)

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey
    val category: String,
    val monthlyBudget: Double
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val userName: String = "User",
    val currencySymbol: String = "₹",
    val monthlyIncome: Double = 0.0,
    val monthlySavingsTarget: Double = 0.0,
    val isOnboardingCompleted: Boolean = false
)
