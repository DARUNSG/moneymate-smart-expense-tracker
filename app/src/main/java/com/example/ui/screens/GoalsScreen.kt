package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.CategoryBudgetEntity
import com.example.data.local.entity.GoalEntity
import com.example.engine.FinancialInsight
import com.example.engine.InsightType
import com.example.ui.MoneyMateUiState
import com.example.ui.components.formatAmount
import com.example.ui.components.getCategoryIcon
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun GoalsScreen(
    uiState: MoneyMateUiState,
    onAddGoalClick: () -> Unit,
    onEditGoalClick: (GoalEntity) -> Unit,
    onContributeToGoal: (GoalEntity, Double) -> Unit,
    onDeleteGoal: (GoalEntity) -> Unit,
    onSetBudgetClick: () -> Unit,
    onDeleteBudget: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val currency = uiState.userProfile.currencySymbol
    val goals = uiState.goals
    val budgets = uiState.budgets

    val totalIncome = uiState.allTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpense = uiState.allTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val currentSaved = (totalIncome - totalExpense).coerceAtLeast(0.0)

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    // Calculate current spending by category
    val currentExpensesByCategory = uiState.allTransactions
        .filter { it.type == "EXPENSE" }
        .groupBy { it.category }
        .mapValues { it.value.sumOf { txn -> txn.amount } }

    var contributingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var contributeAmountText by remember { mutableStateOf("1000") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Savings & Goals",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = Navy900,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Plan your targets & track progress",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                }

                Button(
                    onClick = onAddGoalClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500),
                    modifier = Modifier.testTag("add_goal_header_btn")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Goal", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Monthly Savings Target Card
        if (uiState.userProfile.monthlySavingsTarget > 0) {
            val target = uiState.userProfile.monthlySavingsTarget
            val progress = (currentSaved / target).coerceIn(0.0, 1.0).toFloat()
            val pct = (progress * 100).roundToInt()
            val remaining = (target - currentSaved).coerceAtLeast(0.0)

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goals_monthly_target_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Navy900)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Monthly Savings Target",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF94A3B8)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "$currency${formatAmount(currentSaved)} / $currency${formatAmount(target)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SkyBlue500.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "$pct% achieved",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SkyBlue400,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SkyBlue400,
                            trackColor = Navy800
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = if (remaining > 0) "$currency${formatAmount(remaining)} remaining to hit monthly target" else "🎉 Congratulations! Monthly target achieved!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }
        }

        // Smart Goal & Spending Advice
        if (uiState.insights.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Smart Financial Advice",
                        style = MaterialTheme.typography.titleMedium,
                        color = Navy900,
                        fontWeight = FontWeight.Bold
                    )

                    uiState.insights.forEach { insight ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardBgLight),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = if (insight.type == InsightType.WARNING) Icons.Default.WarningAmber else Icons.Default.TipsAndUpdates,
                                    contentDescription = null,
                                    tint = if (insight.type == InsightType.WARNING) Color(0xFFB45309) else SkyBlue500,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = insight.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                        color = Navy900,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = insight.description,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                        color = Slate700
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active Savings Goals Section
        item {
            Text(
                text = "Active Goals (${goals.size})",
                style = MaterialTheme.typography.titleMedium,
                color = Navy900,
                fontWeight = FontWeight.Bold
            )
        }

        if (goals.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBgLight),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Savings,
                            contentDescription = null,
                            tint = SkyBlue500,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No savings goals created yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Navy900
                        )
                        Text(
                            text = "Set a goal for a laptop, trip, or emergency fund to stay motivated.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate500
                        )
                    }
                }
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                val progress = if (goal.targetAmount > 0) (goal.currentSaved / goal.targetAmount).coerceIn(0.0, 1.0).toFloat() else 0f
                val pct = (progress * 100).roundToInt()
                val remaining = (goal.targetAmount - goal.currentSaved).coerceAtLeast(0.0)

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_card_${goal.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBgLight),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SkyBlueLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = SkyBlue600,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = goal.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Navy900,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Target: ${dateFormat.format(Date(goal.targetDateMillis))}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate400
                                    )
                                }
                            }

                            IconButton(onClick = { onEditGoalClick(goal) }) {
                                Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Saved $currency${formatAmount(goal.currentSaved)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Navy900,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Target: $currency${formatAmount(goal.targetAmount)} ($pct%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate400
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = SkyBlue500,
                            trackColor = SurfaceSubtle
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (remaining > 0) "$currency${formatAmount(remaining)} remaining" else "Goal Completed! 🎉",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (remaining > 0) Slate700 else SkyBlue600,
                                fontWeight = FontWeight.SemiBold
                            )

                            FilledTonalButton(
                                onClick = { contributingGoal = goal },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = SkyBlueLight,
                                    contentColor = SkyBlue600
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("add_savings_btn_${goal.id}")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("+ Add Savings", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Category Budgets Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Category Budgets",
                    style = MaterialTheme.typography.titleMedium,
                    color = Navy900,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onSetBudgetClick, modifier = Modifier.testTag("set_budget_btn")) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+ Set Budget", color = SkyBlue600, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (budgets.isNotEmpty()) {
            items(budgets, key = { it.category }) { budget ->
                val spent = currentExpensesByCategory[budget.category] ?: 0.0
                val progress = if (budget.monthlyBudget > 0) (spent / budget.monthlyBudget).coerceIn(0.0, 1.0).toFloat() else 0f
                val pct = if (budget.monthlyBudget > 0) ((spent / budget.monthlyBudget) * 100).roundToInt() else 0
                val isExceeded = spent > budget.monthlyBudget
                val isWarning = !isExceeded && pct >= 80

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBgLight),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceSubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getCategoryIcon(budget.category),
                                        contentDescription = null,
                                        tint = Navy900,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = budget.category,
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                    color = Navy900,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "$currency${formatAmount(spent)} / $currency${formatAmount(budget.monthlyBudget)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isExceeded) ExpenseRed else Navy900,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onDeleteBudget(budget.category) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = if (isExceeded) ExpenseRed else if (isWarning) BillsAmberIcon else SkyBlue500,
                            trackColor = SurfaceSubtle
                        )

                        if (isExceeded) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "⚠️ Exceeded by $currency${formatAmount(spent - budget.monthlyBudget)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ExpenseRed
                            )
                        } else if (isWarning) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "⚠️ You have used $pct% of your ${budget.category} budget.",
                                style = MaterialTheme.typography.labelSmall,
                                color = BillsAmberIcon
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Savings to Goal Dialog
    if (contributingGoal != null) {
        val goal = contributingGoal!!
        AlertDialog(
            onDismissRequest = { contributingGoal = null },
            title = { Text("Add Savings to ${goal.name}") },
            text = {
                Column {
                    Text("Enter amount to allocate from your savings:", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = contributeAmountText,
                        onValueChange = { if (it.matches(Regex("""^\d*(\.\d{0,2})?$"""))) contributeAmountText = it },
                        label = { Text("Amount") },
                        leadingIcon = { Text(currency, fontWeight = FontWeight.Bold) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = contributeAmountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            onContributeToGoal(goal, amt)
                            contributingGoal = null
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500)
                ) {
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { contributingGoal = null }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
