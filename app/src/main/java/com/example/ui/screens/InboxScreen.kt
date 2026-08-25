package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.example.data.local.entity.InboxItemEntity
import com.example.ui.MoneyMateUiState
import com.example.ui.components.formatAmount
import com.example.ui.components.getCategoryIcon
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InboxScreen(
    uiState: MoneyMateUiState,
    onApproveItem: (InboxItemEntity) -> Unit,
    onDiscardItem: (InboxItemEntity) -> Unit,
    onEditItem: (InboxItemEntity) -> Unit,
    onApproveAll: () -> Unit,
    onClearAll: () -> Unit,
    onSimulateSmsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currency = uiState.userProfile.currencySymbol
    val items = uiState.pendingInboxItems
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Screen Header
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Inbox Verification",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                            color = Navy900,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${items.size} detected transaction${if (items.size != 1) "s" else ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate500
                        )
                    }

                    FilledTonalButton(
                        onClick = onSimulateSmsClick,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = SkyBlueLight,
                            contentColor = SkyBlue600
                        ),
                        modifier = Modifier.testTag("inbox_simulate_sms_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Paste SMS", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Informational Notice
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceSubtle
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = SkyBlue600,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Inbox verifies detected transactions before they affect your balances and reports. Tap Approve to add.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate700,
                            lineHeight = 15.sp
                        )
                    }
                }
            }
        }

        // Batch Action Buttons
        if (items.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApproveAll,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("inbox_approve_all_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500)
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Approve All (${items.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onClearAll,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("inbox_clear_all_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700)
                    ) {
                        Icon(Icons.Default.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Discard All", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Empty State
        if (items.isEmpty()) {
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
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SkyBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = SkyBlue600,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "You're all caught up!",
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                            color = Navy900,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "No pending detected transactions waiting for verification.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate500
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onSimulateSmsClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Navy900),
                            modifier = Modifier.testTag("empty_inbox_simulate_btn")
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simulate / Paste Bank SMS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Detected Transaction Cards
            items(items, key = { it.id }) { item ->
                val isIncome = item.extractedType == "INCOME"

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inbox_item_${item.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBgLight),
                    border = if (item.isDuplicate) CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFF59E0B))) else CardDefaults.outlinedCardBorder(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Top Header: Category icon, Merchant, Amount
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isIncome) SkyBlueLight else SurfaceSubtle),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = getCategoryIcon(item.extractedCategory),
                                        contentDescription = null,
                                        tint = if (isIncome) SkyBlue600 else Navy900,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = item.extractedTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Navy900,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = dateFormat.format(Date(item.extractedDateMillis)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Slate400
                                        )
                                        Text(text = "•", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                        Text(
                                            text = item.extractedCategory,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate700
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = (if (isIncome) "+ " else "- ") + currency + formatAmount(item.extractedAmount),
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                                    color = if (isIncome) IncomeEmerald else ExpenseRed,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (isIncome) "Income" else "Expense",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isIncome) IncomeEmerald else Slate400,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        // Duplicate Warning Indicator
                        if (item.isDuplicate) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WarningAmber,
                                        contentDescription = null,
                                        tint = Color(0xFFB45309),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.duplicateReason ?: "This transaction may already exist.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF92400E)
                                    )
                                }
                            }
                        }

                        // Raw Message Snippet Preview
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceSubtle
                        ) {
                            Text(
                                text = "💬 \"${item.rawText.take(120)}${if (item.rawText.length > 120) "..." else ""}\"",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Slate500,
                                modifier = Modifier.padding(8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Action Buttons: Approve | Discard | Edit
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onApproveItem(item) },
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(40.dp)
                                    .testTag("inbox_approve_btn_${item.id}"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve", fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = { onDiscardItem(item) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("inbox_discard_btn_${item.id}"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate700)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Discard")
                            }

                            IconButton(
                                onClick = { onEditItem(item) },
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("inbox_edit_btn_${item.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit details",
                                    tint = Slate600
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
