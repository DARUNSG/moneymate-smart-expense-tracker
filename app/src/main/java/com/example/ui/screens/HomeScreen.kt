package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.data.local.entity.TransactionEntity
import com.example.ui.MoneyMateUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    uiState: MoneyMateUiState,
    onAddTransactionClick: () -> Unit,
    onSimulateSmsClick: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onGoToInbox: () -> Unit,
    onGoToGoals: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalIncome = uiState.allTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpenses = uiState.allTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val balance = totalIncome - totalExpenses
    val currency = uiState.userProfile.currencySymbol
    val recentTransactions = uiState.allTransactions.take(8)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High Density Header & Branding
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Minimal Navy Brand Logo
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Navy900,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Logo",
                                tint = SkyBlue500,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "MoneyMate",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 20.sp,
                                letterSpacing = (-0.3).sp
                            ),
                            color = Navy900,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "FINANCIAL CONTROL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.2.sp
                            ),
                            color = Slate400,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Header right action
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (uiState.pendingInboxCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = SkyBlue500,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(onClick = onGoToInbox)
                                .testTag("home_inbox_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Inbox,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${uiState.pendingInboxCount} new",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CardBgLight,
                        border = CardDefaults.outlinedCardBorder(),
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onSimulateSmsClick)
                            .testTag("home_scan_sms_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Simulate SMS",
                                tint = SkyBlue600,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Available Balance Card (Hero)
        item {
            BalanceCard(
                balance = balance,
                totalIncome = totalIncome,
                totalExpenses = totalExpenses,
                currencySymbol = currency,
                onAddClick = onAddTransactionClick,
                onScanSmsClick = onSimulateSmsClick
            )
        }

        // High Density Notice Banner (When Inbox has pending items)
        if (uiState.pendingInboxCount > 0) {
            item {
                InboxNoticeBanner(
                    pendingCount = uiState.pendingInboxCount,
                    onClick = onGoToInbox
                )
            }
        }

        // Quick Action Shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onAddTransactionClick)
                        .testTag("home_quick_add_btn"),
                    color = CardBgLight,
                    shape = RoundedCornerShape(14.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SkyBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = SkyBlue600,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Manual Entry",
                                style = MaterialTheme.typography.labelLarge,
                                color = Navy900,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Add transaction",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Slate400
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onSimulateSmsClick)
                        .testTag("home_quick_sms_btn"),
                    color = CardBgLight,
                    shape = RoundedCornerShape(14.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(SurfaceSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Sms,
                                contentDescription = null,
                                tint = Navy900,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Auto Recognize",
                                style = MaterialTheme.typography.labelLarge,
                                color = Navy900,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "From Bank SMS",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Slate400
                            )
                        }
                    }
                }
            }
        }

        // Monthly Savings Target Mini Progress
        if (uiState.userProfile.monthlySavingsTarget > 0) {
            item {
                MonthlySavingsTargetCard(
                    target = uiState.userProfile.monthlySavingsTarget,
                    saved = balance.coerceAtLeast(0.0),
                    currencySymbol = currency,
                    onEditTarget = onGoToGoals
                )
            }
        }

        // Insights & Budget Alerts
        if (uiState.insights.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Monthly Spending Insights",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        color = Navy900,
                        fontWeight = FontWeight.Bold
                    )
                    uiState.insights.take(2).forEach { insight ->
                        InsightBannerCard(insight = insight)
                    }
                }
            }
        }

        // Recent Transactions Section Header with "See All" pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    color = Navy900,
                    fontWeight = FontWeight.Bold
                )

                if (recentTransactions.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SkyBlueSubtle
                    ) {
                        Text(
                            text = "${uiState.allTransactions.size} total",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = SkyBlue600,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Recent Transactions List or Empty State
        if (recentTransactions.isEmpty()) {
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
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(SkyBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ReceiptLong,
                                contentDescription = null,
                                tint = SkyBlue600,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No transactions yet.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Navy900,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Add your first manual transaction or paste a bank SMS to get started.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onAddTransactionClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500),
                            modifier = Modifier.testTag("empty_add_first_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+ Add your first transaction", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            items(recentTransactions, key = { it.id }) { txn ->
                TransactionItemCard(
                    transaction = txn,
                    currencySymbol = currency,
                    onClick = { onTransactionClick(txn) }
                )
            }
        }
    }
}
