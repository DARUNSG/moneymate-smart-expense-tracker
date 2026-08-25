package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.MoneyMateDatabase
import com.example.data.local.entity.CategoryBudgetEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.InboxItemEntity
import com.example.data.local.entity.TransactionEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.repository.MoneyMateRepository
import com.example.engine.FinancialAdvisor
import com.example.engine.FinancialInsight
import com.example.engine.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class NavSection {
    HOME, INBOX, GOALS, REPORTS
}

data class MoneyMateUiState(
    val userProfile: UserProfileEntity = UserProfileEntity(userName = "Alex", currencySymbol = "₹", monthlyIncome = 35000.0, monthlySavingsTarget = 8000.0, isOnboardingCompleted = true),
    val allTransactions: List<TransactionEntity> = emptyList(),
    val pendingInboxItems: List<InboxItemEntity> = emptyList(),
    val pendingInboxCount: Int = 0,
    val goals: List<GoalEntity> = emptyList(),
    val budgets: List<CategoryBudgetEntity> = emptyList(),
    val currentTab: NavSection = NavSection.HOME,
    val selectedMonthOffset: Int = 0, // 0 = current month, -1 = previous month, etc.
    val searchQuery: String = "",
    val filterType: String = "ALL", // "ALL", "EXPENSE", "INCOME"
    val filterCategory: String = "ALL",
    val insights: List<FinancialInsight> = emptyList(),
    val isLoading: Boolean = false,
    val snackbarMessage: String? = null,
    val generatedPdfFile: File? = null
)

class MoneyMateViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MoneyMateRepository
    private val _uiState = MutableStateFlow(MoneyMateUiState())
    val uiState: StateFlow<MoneyMateUiState> = _uiState.asStateFlow()

    init {
        val db = MoneyMateDatabase.getInstance(application)
        repository = MoneyMateRepository(db)

        viewModelScope.launch {
            combine(
                repository.userProfile,
                repository.allTransactions,
                repository.pendingInboxItems,
                repository.allGoals,
                repository.allBudgets
            ) { profile, txns, inbox, goalsList, budgetsList ->
                val activeProfile = profile ?: UserProfileEntity(isOnboardingCompleted = false)
                
                // Calculate monthly insights
                val currentMonthTxns = filterTxnsForMonthOffset(txns, 0)
                val prevMonthTxns = filterTxnsForMonthOffset(txns, -1)
                val generatedInsights = FinancialAdvisor.generateInsights(
                    currentMonthTransactions = currentMonthTxns,
                    previousMonthTransactions = prevMonthTxns,
                    goals = goalsList,
                    budgets = budgetsList,
                    monthlySavingsTarget = activeProfile.monthlySavingsTarget,
                    currencySymbol = activeProfile.currencySymbol
                )

                _uiState.update { current ->
                    current.copy(
                        userProfile = activeProfile,
                        allTransactions = txns,
                        pendingInboxItems = inbox,
                        pendingInboxCount = inbox.size,
                        goals = goalsList,
                        budgets = budgetsList,
                        insights = generatedInsights
                    )
                }
            }.collect()
        }

        // Initialize sample demo data if first run ever
        viewModelScope.launch {
            val existing = repository.getUserProfileSnapshot()
            if (existing == null) {
                seedInitialDemoData()
            }
        }
    }

    fun setTab(tab: NavSection) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setSelectedMonthOffset(offset: Int) {
        _uiState.update { it.copy(selectedMonthOffset = offset) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setFilterType(type: String) {
        _uiState.update { it.copy(filterType = type) }
    }

    fun setFilterCategory(category: String) {
        _uiState.update { it.copy(filterCategory = category) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    // Onboarding
    fun completeOnboarding(name: String, currency: String, income: Double, savingsTarget: Double, initialBalance: Double) {
        viewModelScope.launch {
            val profile = UserProfileEntity(
                id = 1,
                userName = name.ifBlank { "User" },
                currencySymbol = currency.ifBlank { "₹" },
                monthlyIncome = income,
                monthlySavingsTarget = savingsTarget,
                isOnboardingCompleted = true
            )
            repository.saveUserProfile(profile)

            if (initialBalance > 0) {
                repository.addTransaction(
                    TransactionEntity(
                        title = "Starting Balance",
                        amount = initialBalance,
                        type = "INCOME",
                        category = "Salary",
                        dateMillis = System.currentTimeMillis(),
                        note = "Initial account balance set during onboarding",
                        source = "MANUAL"
                    )
                )
            }

            // Setup a default initial savings goal
            repository.addGoal(
                GoalEntity(
                    name = "Emergency Fund",
                    targetAmount = (income * 3).coerceAtLeast(30000.0),
                    currentSaved = (initialBalance * 0.3).coerceAtLeast(5000.0),
                    targetDateMillis = System.currentTimeMillis() + (120L * 24 * 60 * 60 * 1000L),
                    iconName = "shield"
                )
            )

            // Setup default budgets
            repository.setBudget(CategoryBudgetEntity(category = "Food", monthlyBudget = 6000.0))
            repository.setBudget(CategoryBudgetEntity(category = "Shopping", monthlyBudget = 4000.0))
            repository.setBudget(CategoryBudgetEntity(category = "Transport", monthlyBudget = 2500.0))

            showMessage("Welcome to MoneyMate, ${profile.userName}!")
        }
    }

    // Transactions
    fun addTransaction(title: String, amount: Double, type: String, category: String, dateMillis: Long, note: String) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    title = title.ifBlank { if (type == "INCOME") "Income" else "Expense" },
                    amount = amount,
                    type = type,
                    category = category,
                    dateMillis = dateMillis,
                    note = note,
                    source = "MANUAL"
                )
            )
            showMessage("Transaction saved successfully")
        }
    }

    fun updateTransaction(txn: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(txn)
            showMessage("Transaction updated")
        }
    }

    fun deleteTransaction(txn: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(txn)
            showMessage("Transaction removed")
        }
    }

    // Automatic Transaction Recognition Engine (SMS / Notification / Clipboard)
    fun processIncomingMessageText(text: String) {
        viewModelScope.launch {
            val result = repository.processIncomingText(text)
            if (result != null) {
                if (result.isDuplicate) {
                    showMessage("Detected potential duplicate transaction in Inbox")
                } else {
                    showMessage("New transaction detected and added to Inbox!")
                }
            } else {
                showMessage("Could not detect financial transaction in text. Check amount or format.")
            }
        }
    }

    fun approveInboxItem(item: InboxItemEntity, customTitle: String? = null, customCategory: String? = null, customAmount: Double? = null) {
        viewModelScope.launch {
            repository.approveInboxItem(item, customTitle, customCategory, customAmount)
            showMessage("Transaction approved and added to Home")
        }
    }

    fun discardInboxItem(id: Long) {
        viewModelScope.launch {
            repository.discardInboxItem(id)
            showMessage("Transaction discarded")
        }
    }

    fun approveAllPendingInbox() {
        viewModelScope.launch {
            val count = _uiState.value.pendingInboxCount
            repository.approveAllPendingInbox()
            showMessage("Approved $count detected transactions")
        }
    }

    fun clearAllPendingInbox() {
        viewModelScope.launch {
            repository.clearAllPendingInbox()
            showMessage("Inbox cleared")
        }
    }

    // Goals
    fun addGoal(name: String, targetAmount: Double, currentSaved: Double, targetDateMillis: Long, iconName: String = "flag") {
        viewModelScope.launch {
            repository.addGoal(
                GoalEntity(
                    name = name,
                    targetAmount = targetAmount,
                    currentSaved = currentSaved,
                    targetDateMillis = targetDateMillis,
                    iconName = iconName
                )
            )
            showMessage("Goal '$name' created")
        }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.updateGoal(goal)
            showMessage("Goal updated")
        }
    }

    fun contributeToGoal(goal: GoalEntity, addedAmount: Double) {
        viewModelScope.launch {
            val updated = goal.copy(currentSaved = (goal.currentSaved + addedAmount).coerceAtMost(goal.targetAmount * 2))
            repository.updateGoal(updated)
            showMessage("Added ${_uiState.value.userProfile.currencySymbol}$addedAmount to ${goal.name}!")
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
            showMessage("Goal removed")
        }
    }

    // Budgets
    fun setCategoryBudget(category: String, amount: Double) {
        viewModelScope.launch {
            repository.setBudget(CategoryBudgetEntity(category = category, monthlyBudget = amount))
            showMessage("Budget for $category set to ${_uiState.value.userProfile.currencySymbol}$amount")
        }
    }

    fun removeCategoryBudget(category: String) {
        viewModelScope.launch {
            repository.removeBudget(category)
            showMessage("Budget for $category removed")
        }
    }

    // PDF Generation
    fun generateAndSharePdf(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            val state = _uiState.value
            val offset = state.selectedMonthOffset
            val txnsForMonth = filterTxnsForMonthOffset(state.allTransactions, offset)
            val monthLabel = getMonthNameForOffset(offset)

            val pdfFile = PdfReportGenerator.generateMonthlyReport(
                context = context,
                monthName = monthLabel,
                currencySymbol = state.userProfile.currencySymbol,
                transactions = txnsForMonth
            )

            if (pdfFile != null && pdfFile.exists()) {
                launch(Dispatchers.Main) {
                    PdfReportGenerator.sharePdf(context, pdfFile)
                    showMessage("PDF Report generated successfully!")
                }
            } else {
                launch(Dispatchers.Main) {
                    showMessage("Failed to generate PDF report")
                }
            }
        }
    }

    // Sample Data Seeder for immediate rich experience
    fun seedInitialDemoData() {
        viewModelScope.launch {
            val profile = UserProfileEntity(
                id = 1,
                userName = "Alex",
                currencySymbol = "₹",
                monthlyIncome = 45000.0,
                monthlySavingsTarget = 10000.0,
                isOnboardingCompleted = true
            )
            repository.saveUserProfile(profile)

            val now = System.currentTimeMillis()
            val oneDay = 24 * 60 * 60 * 1000L

            // Initial transactions for current month
            val sampleTxns = listOf(
                TransactionEntity(title = "Monthly Salary", amount = 45000.0, type = "INCOME", category = "Salary", dateMillis = now - 24 * oneDay, note = "Direct payroll deposit", source = "SMS"),
                TransactionEntity(title = "Swiggy Dinner", amount = 420.0, type = "EXPENSE", category = "Food", dateMillis = now - 1 * oneDay, note = "Pizza & drink", source = "UPI"),
                TransactionEntity(title = "Uber Ride to Office", amount = 180.0, type = "EXPENSE", category = "Transport", dateMillis = now - 2 * oneDay, note = "Morning cab", source = "UPI"),
                TransactionEntity(title = "Amazon Gadgets", amount = 2499.0, type = "EXPENSE", category = "Shopping", dateMillis = now - 4 * oneDay, note = "Headphones", source = "SMS"),
                TransactionEntity(title = "Electricity Bill", amount = 1350.0, type = "EXPENSE", category = "Bills", dateMillis = now - 6 * oneDay, note = "BESCOM utility", source = "SMS"),
                TransactionEntity(title = "Freelance UI Design", amount = 8500.0, type = "INCOME", category = "Freelance", dateMillis = now - 8 * oneDay, note = "Landing page project", source = "MANUAL"),
                TransactionEntity(title = "Blinkit Groceries", amount = 890.0, type = "EXPENSE", category = "Food", dateMillis = now - 10 * oneDay, note = "Weekly veggies & snacks", source = "UPI"),
                TransactionEntity(title = "Netflix Premium", amount = 649.0, type = "EXPENSE", category = "Subscriptions", dateMillis = now - 14 * oneDay, note = "Family plan", source = "SMS"),
                TransactionEntity(title = "Fuel Indian Oil", amount = 1200.0, type = "EXPENSE", category = "Transport", dateMillis = now - 16 * oneDay, note = "Bike tank full", source = "UPI"),
                TransactionEntity(title = "PVR Cinema Tickets", amount = 750.0, type = "EXPENSE", category = "Entertainment", dateMillis = now - 19 * oneDay, note = "Weekend movie", source = "UPI")
            )

            sampleTxns.forEach { repository.addTransaction(it) }

            // Initial detected Inbox items waiting for user verification
            val sampleInboxMessages = listOf(
                "Dear Customer, INR 750.00 spent on your Credit Card ending 4821 at Swiggy on 25-Aug-2026. Avail balance INR 34,200.00.",
                "A/C *9120 debited by Rs. 240.00 on 25-Aug-2026 for UPI/Ola Cabs/ola@icici. Ref 391827461.",
                "INR 12,000.00 credited to A/c ending 9120 on 24-Aug-2026 by NEFT/Freelance Client Payout."
            )

            sampleInboxMessages.forEach { repository.processIncomingText(it) }

            // Initial Goals
            repository.addGoal(
                GoalEntity(
                    name = "New Laptop",
                    targetAmount = 60000.0,
                    currentSaved = 25000.0,
                    targetDateMillis = now + 90 * oneDay,
                    iconName = "laptop"
                )
            )
            repository.addGoal(
                GoalEntity(
                    name = "Goa Vacation",
                    targetAmount = 20000.0,
                    currentSaved = 14000.0,
                    targetDateMillis = now + 45 * oneDay,
                    iconName = "beach"
                )
            )

            // Initial Budgets
            repository.setBudget(CategoryBudgetEntity(category = "Food", monthlyBudget = 6000.0))
            repository.setBudget(CategoryBudgetEntity(category = "Shopping", monthlyBudget = 5000.0))
            repository.setBudget(CategoryBudgetEntity(category = "Transport", monthlyBudget = 3000.0))
            repository.setBudget(CategoryBudgetEntity(category = "Entertainment", monthlyBudget = 2000.0))
        }
    }

    private fun filterTxnsForMonthOffset(txns: List<TransactionEntity>, offset: Int): List<TransactionEntity> {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, offset)
        val targetMonth = cal.get(Calendar.MONTH)
        val targetYear = cal.get(Calendar.YEAR)

        val txnCal = Calendar.getInstance()
        return txns.filter { txn ->
            txnCal.timeInMillis = txn.dateMillis
            txnCal.get(Calendar.MONTH) == targetMonth && txnCal.get(Calendar.YEAR) == targetYear
        }
    }

    fun getMonthNameForOffset(offset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.MONTH, offset)
        return SimpleDateFormat("MMMM yyyy", Locale.ENGLISH).format(cal.time)
    }
}
