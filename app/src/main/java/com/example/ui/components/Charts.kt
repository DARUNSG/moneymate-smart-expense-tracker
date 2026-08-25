package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.*
import java.util.Calendar
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun IncomeVsExpenseBarChart(
    income: Double,
    expense: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val total = (income + expense).coerceAtLeast(1.0)
    val incomeRatio = (income / total).toFloat()
    val expenseRatio = (expense / total).toFloat()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(IncomeEmerald)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Income ($currencySymbol${formatAmount(income)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Navy900,
                    fontWeight = FontWeight.Medium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(ExpenseRed)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Expense ($currencySymbol${formatAmount(expense)})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Navy900,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Split Bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
        ) {
            val width = size.width
            val height = size.height
            val incomeWidth = width * incomeRatio

            // Income segment
            if (incomeRatio > 0) {
                drawRoundRect(
                    color = IncomeEmerald,
                    topLeft = Offset(0f, 0f),
                    size = Size(incomeWidth, height),
                    cornerRadius = CornerRadius(0f, 0f)
                )
            }

            // Expense segment
            if (expenseRatio > 0) {
                drawRoundRect(
                    color = ExpenseRed,
                    topLeft = Offset(incomeWidth, 0f),
                    size = Size(width - incomeWidth, height),
                    cornerRadius = CornerRadius(0f, 0f)
                )
            }
        }
    }
}

@Composable
fun CategorySpendingBreakdown(
    categoryTotals: Map<String, Double>,
    totalExpense: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    if (categoryTotals.isEmpty() || totalExpense <= 0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No category expense data for this period.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500
            )
        }
        return
    }

    val sortedCategories = categoryTotals.entries.sortedByDescending { it.value }
    val brandColors = listOf(
        SkyBlue500,
        Navy900,
        SkyBlue600,
        Slate700,
        Color(0xFFF59E0B), // Food / Amber
        Color(0xFF6366F1), // Bills / Indigo
        Color(0xFF8B5CF6), // Shopping / Purple
        Color(0xFFF43F5E)  // Health / Rose
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        sortedCategories.take(6).forEachIndexed { index, entry ->
            val color = brandColors[index % brandColors.size]
            val pct = ((entry.value / totalExpense) * 100).roundToInt()
            val ratio = (entry.value / totalExpense).toFloat().coerceIn(0f, 1f)

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = entry.key,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Navy900,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "$currencySymbol${formatAmount(entry.value)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Navy900,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "($pct%)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate400
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                ) {
                    drawRect(color = SurfaceSubtle, size = size)
                    drawRect(
                        color = color,
                        size = Size(size.width * ratio, size.height)
                    )
                }
            }
        }
    }
}

@Composable
fun MonthlyTrendBars(
    transactions: List<TransactionEntity>,
    modifier: Modifier = Modifier
) {
    val expenseTxns = transactions.filter { it.type == "EXPENSE" }
    if (expenseTxns.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No spending trend to display.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500
            )
        }
        return
    }

    // Group expenses into 4 weekly buckets
    val cal = Calendar.getInstance()
    val weeklyTotals = DoubleArray(4) { 0.0 }

    for (txn in expenseTxns) {
        cal.timeInMillis = txn.dateMillis
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val bucket = ((day - 1) / 8).coerceIn(0, 3)
        weeklyTotals[bucket] += txn.amount
    }

    val maxVal = weeklyTotals.maxOrNull()?.coerceAtLeast(100.0) ?: 100.0

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Spending Trend (Weeks 1 to 4)",
            style = MaterialTheme.typography.labelLarge,
            color = Slate500
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            val weekLabels = listOf("W1 (1-7)", "W2 (8-15)", "W3 (16-23)", "W4 (24+)")
            weeklyTotals.forEachIndexed { idx, amount ->
                val ratio = (amount / maxVal).toFloat().coerceIn(0.08f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = formatAmount(amount),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Navy900,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .fillMaxHeight(ratio * 0.75f)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(if (idx == 3) SkyBlue500 else Navy900)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = weekLabels[idx],
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Slate400
                    )
                }
            }
        }
    }
}
