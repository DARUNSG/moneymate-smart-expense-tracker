package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.ui.MoneyMateUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun ReportsScreen(
    uiState: MoneyMateUiState,
    onSelectMonthOffset: (Int) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterTypeChange: (String) -> Unit,
    onFilterCategoryChange: (String) -> Unit,
    onDownloadPdfReport: (Context) -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currency = uiState.userProfile.currencySymbol

    // Filter transactions based on selected month offset
    val monthTransactions = remember(uiState.allTransactions, uiState.selectedMonthOffset) {
        if (uiState.selectedMonthOffset == 999) { // 999 = All time
            uiState.allTransactions
        } else {
            val cal = Calendar.getInstance().apply { add(Calendar.MONTH, uiState.selectedMonthOffset) }
            val targetMonth = cal.get(Calendar.MONTH)
            val targetYear = cal.get(Calendar.YEAR)
            val txnCal = Calendar.getInstance()
            uiState.allTransactions.filter { txn ->
                txnCal.timeInMillis = txn.dateMillis
                txnCal.get(Calendar.MONTH) == targetMonth && txnCal.get(Calendar.YEAR) == targetYear
            }
        }
    }

    // Apply Search and Filters
    val filteredTransactions = remember(monthTransactions, uiState.searchQuery, uiState.filterType, uiState.filterCategory) {
        monthTransactions.filter { txn ->
            val matchesQuery = uiState.searchQuery.isBlank() ||
                    txn.title.contains(uiState.searchQuery, ignoreCase = true) ||
                    txn.category.contains(uiState.searchQuery, ignoreCase = true) ||
                    txn.note.contains(uiState.searchQuery, ignoreCase = true)
            val matchesType = uiState.filterType == "ALL" || txn.type == uiState.filterType
            val matchesCategory = uiState.filterCategory == "ALL" || txn.category.equals(uiState.filterCategory, ignoreCase = true)
            matchesQuery && matchesType && matchesCategory
        }
    }

    val totalIncome = monthTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpenses = monthTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val totalSavings = totalIncome - totalExpenses
    val txnCount = monthTransactions.size

    val categoryExpenses = remember(monthTransactions) {
        monthTransactions.filter { it.type == "EXPENSE" }
            .groupBy { it.category }
            .mapValues { it.value.sumOf { txn -> txn.amount } }
    }

    val topCategory = categoryExpenses.maxByOrNull { it.value }
    val daysInPeriod = if (uiState.selectedMonthOffset == 999) 30 else Calendar.getInstance().get(Calendar.DAY_OF_MONTH).coerceAtLeast(1)
    val dailyAverageExpense = if (totalExpenses > 0) totalExpenses / daysInPeriod else 0.0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Screen Header & PDF Download Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Financial Reports",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = Navy900,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Insights, analytics & PDF export",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                }

                Button(
                    onClick = { onDownloadPdfReport(context) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                    modifier = Modifier.testTag("download_pdf_report_btn")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF Report", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Month Selector Tabs
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("Current Month", 0),
                    Pair("Previous Month", -1),
                    Pair("All Time", 999)
                ).forEach { (label, offset) ->
                    val isSelected = (uiState.selectedMonthOffset == offset)
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectMonthOffset(offset) },
                        label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyBlue500,
                            selectedLabelColor = Color.White,
                            containerColor = CardBgLight,
                            labelColor = Navy900
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = CardBorderLight,
                            selectedBorderColor = SkyBlue500
                        )
                    )
                }
            }
        }

        // Summary Cards Grid (2x3 Grid layout)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportMetricCard(
                        title = "Total Income",
                        value = "+$currency${formatAmount(totalIncome)}",
                        valueColor = IncomeEmerald,
                        icon = Icons.Default.ArrowDownward,
                        modifier = Modifier.weight(1f)
                    )
                    ReportMetricCard(
                        title = "Total Expenses",
                        value = "-$currency${formatAmount(totalExpenses)}",
                        valueColor = ExpenseRed,
                        icon = Icons.Default.ArrowUpward,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportMetricCard(
                        title = "Net Savings",
                        value = "$currency${formatAmount(totalSavings)}",
                        valueColor = if (totalSavings >= 0) IncomeEmerald else ExpenseRed,
                        icon = Icons.Default.Savings,
                        modifier = Modifier.weight(1f)
                    )
                    ReportMetricCard(
                        title = "Transactions",
                        value = "$txnCount total",
                        valueColor = Navy900,
                        icon = Icons.Default.ReceiptLong,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportMetricCard(
                        title = "Top Category",
                        value = topCategory?.key ?: "None",
                        subValue = if (topCategory != null) "$currency${formatAmount(topCategory.value)}" else null,
                        valueColor = Navy900,
                        icon = Icons.Default.PieChart,
                        modifier = Modifier.weight(1f)
                    )
                    ReportMetricCard(
                        title = "Daily Average",
                        value = "$currency${formatAmount(dailyAverageExpense)}/day",
                        valueColor = Navy900,
                        icon = Icons.Default.CalendarToday,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Visual Charts Section
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardBgLight),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Income vs Expenses",
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy900,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    IncomeVsExpenseBarChart(
                        income = totalIncome,
                        expense = totalExpenses,
                        currencySymbol = currency
                    )
                }
            }
        }

        // Category Spending Breakdown Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardBgLight),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Category-wise Spending",
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy900,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    CategorySpendingBreakdown(
                        categoryTotals = categoryExpenses,
                        totalExpense = totalExpenses,
                        currencySymbol = currency
                    )
                }
            }
        }

        // Weekly Spending Trend
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardBgLight),
                border = CardDefaults.outlinedCardBorder()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    MonthlyTrendBars(transactions = monthTransactions)
                }
            }
        }

        // Search & Filter Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Transaction History (${filteredTransactions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Navy900,
                    fontWeight = FontWeight.Bold
                )

                // Search field
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search by merchant, title, or category...", color = Slate400) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = Slate400) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = CardBgLight,
                        unfocusedContainerColor = CardBgLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_search_input")
                )

                // Type Filters (All, Expense, Income)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("ALL", "EXPENSE", "INCOME").forEach { type ->
                        val isSelected = uiState.filterType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { onFilterTypeChange(type) },
                            label = { Text(if (type == "ALL") "All Types" else type.lowercase().replaceFirstChar { it.uppercase() }, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy900,
                                selectedLabelColor = Color.White,
                                containerColor = SurfaceSubtle,
                                labelColor = Navy900
                            )
                        )
                    }
                }
            }
        }

        // Filtered Transactions List
        if (filteredTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBgLight),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No matching transactions found.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredTransactions, key = { it.id }) { txn ->
                TransactionItemCard(
                    transaction = txn,
                    currencySymbol = currency,
                    onClick = { onTransactionClick(txn) }
                )
            }
        }
    }
}

@Composable
private fun ReportMetricCard(
    title: String,
    value: String,
    subValue: String? = null,
    valueColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardBgLight),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SkyBlue500,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = valueColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            if (subValue != null) {
                Text(
                    text = subValue,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}
