package com.example

import com.example.data.local.entity.CategoryBudgetEntity
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.TransactionEntity
import com.example.engine.FinancialAdvisor
import com.example.engine.InsightType
import com.example.engine.TransactionParser
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testTransactionParserDebitSms() {
        val message = "Dear Customer, INR 750.00 spent on your Credit Card ending 4821 at Swiggy on 25-Aug-2026. Avail bal INR 34,200.00."
        val result = TransactionParser.parse(message)

        assertNotNull(result)
        assertEquals(750.0, result!!.amount, 0.001)
        assertEquals("EXPENSE", result.type)
        assertEquals("Swiggy", result.merchantOrTitle)
        assertEquals("Food", result.category)
    }

    @Test
    fun testTransactionParserUpiPayment() {
        val message = "Paid Rs 120.00 to Uber India via UPI. Ref No 491028374."
        val result = TransactionParser.parse(message)

        assertNotNull(result)
        assertEquals(120.0, result!!.amount, 0.001)
        assertEquals("EXPENSE", result.type)
        assertEquals("Uber India", result.merchantOrTitle)
        assertEquals("Transport", result.category)
    }

    @Test
    fun testTransactionParserSalaryCredit() {
        val message = "Your Salary of INR 25,000.00 has been credited to A/c ending 9120 on 01-Aug-2026. Ref 9283741."
        val result = TransactionParser.parse(message)

        assertNotNull(result)
        assertEquals(25000.0, result!!.amount, 0.001)
        assertEquals("INCOME", result.type)
        assertEquals("Salary", result.category)
    }

    @Test
    fun testFinancialAdvisorBudgetWarning() {
        val txns = listOf(
            TransactionEntity(title = "Dinner", amount = 4500.0, type = "EXPENSE", category = "Food", dateMillis = System.currentTimeMillis()),
            TransactionEntity(title = "Lunch", amount = 1000.0, type = "EXPENSE", category = "Food", dateMillis = System.currentTimeMillis())
        )
        val budgets = listOf(
            CategoryBudgetEntity(category = "Food", monthlyBudget = 5000.0)
        )

        val insights = FinancialAdvisor.generateInsights(
            currentMonthTransactions = txns,
            previousMonthTransactions = emptyList(),
            goals = emptyList(),
            budgets = budgets,
            monthlySavingsTarget = 5000.0,
            currencySymbol = "₹"
        )

        assertTrue(insights.any { it.type == InsightType.WARNING && it.title.contains("Food") })
    }
}
