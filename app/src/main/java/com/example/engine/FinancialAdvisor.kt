package com.example.engine

import com.example.data.local.entity.CategoryBudgetEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.TransactionEntity
import java.util.Calendar
import kotlin.math.roundToInt

data class FinancialInsight(
    val title: String,
    val description: String,
    val type: InsightType, // ADVICE, WARNING, SUCCESS, INFO
    val actionSuggestion: String? = null
)

enum class InsightType {
    ADVICE, WARNING, SUCCESS, INFO
}

object FinancialAdvisor {

    fun generateInsights(
        currentMonthTransactions: List<TransactionEntity>,
        previousMonthTransactions: List<TransactionEntity>,
        goals: List<GoalEntity>,
        budgets: List<CategoryBudgetEntity>,
        monthlySavingsTarget: Double,
        currencySymbol: String
    ): List<FinancialInsight> {
        val insights = mutableListOf<FinancialInsight>()

        val totalIncome = currentMonthTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExpense = currentMonthTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val netSavings = totalIncome - totalExpense

        // 1. Savings Target Advice
        if (monthlySavingsTarget > 0) {
            if (netSavings >= monthlySavingsTarget) {
                insights.add(
                    FinancialInsight(
                        title = "Monthly Target Reached",
                        description = "You've saved $currencySymbol${formatAmount(netSavings)}, exceeding your target of $currencySymbol${formatAmount(monthlySavingsTarget)}!",
                        type = InsightType.SUCCESS
                    )
                )
            } else {
                val gap = monthlySavingsTarget - netSavings
                val pct = if (totalIncome > 0) ((netSavings / monthlySavingsTarget) * 100).coerceAtLeast(0.0).roundToInt() else 0
                insights.add(
                    FinancialInsight(
                        title = "Savings Target Pace ($pct%)",
                        description = "You are $currencySymbol${formatAmount(gap)} away from your monthly savings target. Reducing discretionary spending this week will help you reach it.",
                        type = InsightType.ADVICE,
                        actionSuggestion = "Cut unnecessary expenses"
                    )
                )
            }
        }

        // 2. Budget Warnings
        val expensesByCategory = currentMonthTransactions
            .filter { it.type == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        for (budget in budgets) {
            val spent = expensesByCategory[budget.category] ?: 0.0
            if (spent > budget.monthlyBudget) {
                val exceeded = spent - budget.monthlyBudget
                insights.add(
                    FinancialInsight(
                        title = "${budget.category} Budget Exceeded",
                        description = "Your ${budget.category} spending is $currencySymbol${formatAmount(exceeded)} above this month's budget.",
                        type = InsightType.WARNING
                    )
                )
            } else if (budget.monthlyBudget > 0 && (spent / budget.monthlyBudget) >= 0.8) {
                val pct = ((spent / budget.monthlyBudget) * 100).roundToInt()
                insights.add(
                    FinancialInsight(
                        title = "${budget.category} Budget Alert",
                        description = "You have used $pct% of your ${budget.category} budget ($currencySymbol${formatAmount(spent)} of $currencySymbol${formatAmount(budget.monthlyBudget)}).",
                        type = InsightType.WARNING
                    )
                )
            }
        }

        // 3. Highest Spending Category Insight
        if (expensesByCategory.isNotEmpty()) {
            val topCategory = expensesByCategory.maxByOrNull { it.value }
            if (topCategory != null && totalExpense > 0) {
                val pct = ((topCategory.value / totalExpense) * 100).roundToInt()
                insights.add(
                    FinancialInsight(
                        title = "Top Spending: ${topCategory.key}",
                        description = "${topCategory.key} accounts for $pct% ($currencySymbol${formatAmount(topCategory.value)}) of all expenses this month.",
                        type = InsightType.INFO
                    )
                )
            }
        }

        // 4. Month-over-Month Comparison
        val prevTotalExpense = previousMonthTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        if (prevTotalExpense > 0 && totalExpense > 0) {
            val diff = totalExpense - prevTotalExpense
            if (diff > 0) {
                insights.add(
                    FinancialInsight(
                        title = "Spending Trend",
                        description = "You spent $currencySymbol${formatAmount(diff)} more compared to the same period last month.",
                        type = InsightType.ADVICE
                    )
                )
            } else {
                insights.add(
                    FinancialInsight(
                        title = "Great Spending Discipline",
                        description = "You spent $currencySymbol${formatAmount(-diff)} less than last month. Keep up the great work!",
                        type = InsightType.SUCCESS
                    )
                )
            }
        }

        // 5. Goal Advice
        for (goal in goals) {
            val remaining = goal.targetAmount - goal.currentSaved
            if (remaining > 0) {
                val now = System.currentTimeMillis()
                val daysLeft = ((goal.targetDateMillis - now) / (1000 * 60 * 60 * 24)).coerceAtLeast(1)
                val monthsLeft = (daysLeft / 30.0).coerceAtLeast(0.5)
                val requiredMonthly = remaining / monthsLeft
                insights.add(
                    FinancialInsight(
                        title = "Goal: ${goal.name}",
                        description = "To reach $currencySymbol${formatAmount(goal.targetAmount)} in $daysLeft days, save approx $currencySymbol${formatAmount(requiredMonthly)} per month.",
                        type = InsightType.ADVICE
                    )
                )
                break // show advice for at most 1 primary goal to avoid clutter
            }
        }

        return insights
    }

    private fun formatAmount(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            String.format("%,d", amount.toLong())
        } else {
            String.format("%,.2f", amount)
        }
    }
}
