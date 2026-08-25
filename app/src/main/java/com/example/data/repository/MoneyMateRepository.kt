package com.example.data.repository

import com.example.data.local.MoneyMateDatabase
import com.example.data.local.entity.CategoryBudgetEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.InboxItemEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.engine.ParsedTransactionResult
import com.example.engine.TransactionParser
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import kotlin.math.abs

class MoneyMateRepository(private val database: MoneyMateDatabase) {

    private val transactionDao = database.transactionDao()
    private val inboxDao = database.inboxDao()
    private val goalDao = database.goalDao()
    private val budgetDao = database.budgetDao()
    private val userProfileDao = database.userProfileDao()

    val allTransactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
    val pendingInboxItems: Flow<List<InboxItemEntity>> = inboxDao.getPendingInboxItems()
    val pendingInboxCount: Flow<Int> = inboxDao.getPendingCount()
    val allGoals: Flow<List<GoalEntity>> = goalDao.getAllGoals()
    val allBudgets: Flow<List<CategoryBudgetEntity>> = budgetDao.getAllBudgets()
    val userProfile: Flow<UserProfileEntity?> = userProfileDao.getUserProfile()

    suspend fun getUserProfileSnapshot(): UserProfileEntity? = userProfileDao.getUserProfileSnapshot()

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        userProfileDao.saveUserProfile(profile)
    }

    suspend fun addTransaction(transaction: TransactionEntity): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionEntity) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        transactionDao.deleteTransactionById(id)
    }

    // Process incoming raw message / SMS / notification text into Inbox
    suspend fun processIncomingText(rawText: String): InboxItemEntity? {
        val parsed = TransactionParser.parse(rawText) ?: return null

        // Duplicate Check: look for existing transactions with same amount and close timestamp (same day)
        val existingTxns = transactionDao.getAllTransactionsSnapshot()
        val pendingInbox = inboxDao.getPendingSnapshot()

        var isDuplicate = false
        var duplicateReason: String? = null

        val sameAmountTxn = existingTxns.find { txn ->
            abs(txn.amount - parsed.amount) < 0.01 && isSameDay(txn.dateMillis, parsed.dateMillis) &&
                    (txn.title.contains(parsed.merchantOrTitle, ignoreCase = true) || parsed.merchantOrTitle.contains(txn.title, ignoreCase = true))
        }

        if (sameAmountTxn != null) {
            isDuplicate = true
            duplicateReason = "Matches existing transaction '${sameAmountTxn.title}' (${formatAmount(sameAmountTxn.amount)})"
        } else {
            val sameInbox = pendingInbox.find { item ->
                abs(item.extractedAmount - parsed.amount) < 0.01 &&
                        (item.extractedTitle.equals(parsed.merchantOrTitle, ignoreCase = true) || item.merchant.equals(parsed.merchantOrTitle, ignoreCase = true))
            }
            if (sameInbox != null) {
                isDuplicate = true
                duplicateReason = "Similar detected transaction already pending in Inbox"
            }
        }

        val inboxItem = InboxItemEntity(
            rawText = rawText,
            extractedTitle = parsed.merchantOrTitle,
            extractedAmount = parsed.amount,
            extractedType = parsed.type,
            extractedCategory = parsed.category,
            extractedDateMillis = parsed.dateMillis,
            merchant = parsed.merchantOrTitle,
            accountInfo = parsed.accountInfo,
            isDuplicate = isDuplicate,
            duplicateReason = duplicateReason,
            status = "PENDING"
        )

        val id = inboxDao.insertInboxItem(inboxItem)
        return inboxItem.copy(id = id)
    }

    suspend fun approveInboxItem(item: InboxItemEntity, customTitle: String? = null, customCategory: String? = null, customAmount: Double? = null): Long {
        val finalTitle = customTitle ?: item.extractedTitle
        val finalCategory = customCategory ?: item.extractedCategory
        val finalAmount = customAmount ?: item.extractedAmount

        val transaction = TransactionEntity(
            title = finalTitle,
            amount = finalAmount,
            type = item.extractedType,
            category = finalCategory,
            dateMillis = item.extractedDateMillis,
            note = if (item.accountInfo != null) "Verified via ${item.accountInfo}" else "Verified from Inbox",
            source = if (item.rawText.contains("UPI", ignoreCase = true)) "UPI" else "SMS",
            rawMessageSnippet = item.rawText.take(100)
        )

        val txnId = transactionDao.insertTransaction(transaction)
        inboxDao.updateStatus(item.id, "APPROVED")
        return txnId
    }

    suspend fun discardInboxItem(id: Long) {
        inboxDao.updateStatus(id, "DISCARDED")
        inboxDao.deleteInboxItem(id)
    }

    suspend fun clearAllPendingInbox() {
        inboxDao.clearPendingInbox()
    }

    suspend fun approveAllPendingInbox() {
        val pending = inboxDao.getPendingSnapshot()
        for (item in pending) {
            val transaction = TransactionEntity(
                title = item.extractedTitle,
                amount = item.extractedAmount,
                type = item.extractedType,
                category = item.extractedCategory,
                dateMillis = item.extractedDateMillis,
                note = if (item.accountInfo != null) "Auto-approved (${item.accountInfo})" else "Auto-approved from Inbox",
                source = "SMS",
                rawMessageSnippet = item.rawText.take(100)
            )
            transactionDao.insertTransaction(transaction)
            inboxDao.updateStatus(item.id, "APPROVED")
        }
    }

    // Goals
    suspend fun addGoal(goal: GoalEntity): Long = goalDao.insertGoal(goal)
    suspend fun updateGoal(goal: GoalEntity) = goalDao.updateGoal(goal)
    suspend fun deleteGoal(goal: GoalEntity) = goalDao.deleteGoal(goal)

    // Budgets
    suspend fun setBudget(budget: CategoryBudgetEntity) = budgetDao.insertBudget(budget)
    suspend fun removeBudget(category: String) = budgetDao.deleteBudget(category)

    private fun isSameDay(t1: Long, t2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    private fun formatAmount(amount: Double): String {
        return if (amount % 1.0 == 0.0) String.format("%,d", amount.toLong()) else String.format("%,.2f", amount)
    }
}
