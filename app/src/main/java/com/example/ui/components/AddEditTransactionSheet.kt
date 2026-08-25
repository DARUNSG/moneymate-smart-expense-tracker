package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTransactionSheet(
    existingTransaction: TransactionEntity? = null,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (title: String, amount: Double, type: String, category: String, dateMillis: Long, note: String) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null
) {
    var type by remember { mutableStateOf(existingTransaction?.type ?: "EXPENSE") }
    var amountText by remember { mutableStateOf(existingTransaction?.amount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "") }
    var title by remember { mutableStateOf(existingTransaction?.title ?: "") }
    var category by remember { mutableStateOf(existingTransaction?.category ?: (if (type == "INCOME") "Salary" else "Food")) }
    var dateMillis by remember { mutableStateOf(existingTransaction?.dateMillis ?: System.currentTimeMillis()) }
    var note by remember { mutableStateOf(existingTransaction?.note ?: "") }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val expenseCategories = listOf(
        "Food", "Transport", "Shopping", "Education", "Bills",
        "Entertainment", "Health", "Travel", "Subscriptions", "Other"
    )

    val incomeCategories = listOf(
        "Salary", "Pocket Money", "Freelance", "Business", "Gift", "Other"
    )

    val activeCategories = if (type == "INCOME") incomeCategories else expenseCategories

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CardBgLight,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Color(0xFFCBD5E1)) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = if (existingTransaction == null) "Add Transaction" else "Edit Transaction",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                color = Navy900,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Income / Expense Segmented Control
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = SurfaceSubtle
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                type = "EXPENSE"
                                if (!expenseCategories.contains(category)) category = "Food"
                            }
                            .testTag("type_expense_button"),
                        color = if (type == "EXPENSE") Navy900 else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Expense",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (type == "EXPENSE") Color.White else Slate500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                type = "INCOME"
                                if (!incomeCategories.contains(category)) category = "Salary"
                            }
                            .testTag("type_income_button"),
                        color = if (type == "INCOME") SkyBlue500 else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Income",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (type == "INCOME") Color.White else Slate500,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amount Input Field
            OutlinedTextField(
                value = amountText,
                onValueChange = { input ->
                    if (input.matches(Regex("""^\d*(\.\d{0,2})?$"""))) {
                        amountText = input
                    }
                },
                label = { Text("Amount", color = Slate500) },
                leadingIcon = {
                    Text(
                        text = currencySymbol,
                        style = MaterialTheme.typography.titleLarge,
                        color = Navy900,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                },
                placeholder = { Text("0.00", color = Slate400) },
                singleLine = true,
                textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Navy900),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SkyBlue500,
                    unfocusedBorderColor = CardBorderLight,
                    focusedContainerColor = CardBgLight,
                    unfocusedContainerColor = CardBgLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("amount_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Title / Merchant Input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title / Description", color = Slate500) },
                placeholder = { Text(if (type == "INCOME") "e.g. Salary, Client project" else "e.g. Lunch, Grocery, Bus", color = Slate400) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SkyBlue500,
                    unfocusedBorderColor = CardBorderLight,
                    focusedContainerColor = CardBgLight,
                    unfocusedContainerColor = CardBgLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("title_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category Selection Chips
            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                color = Slate700,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeCategories.forEach { cat ->
                    val isSelected = (cat == category)
                    FilterChip(
                        selected = isSelected,
                        onClick = { category = cat },
                        label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        leadingIcon = {
                            Icon(
                                imageVector = getCategoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isSelected) SkyBlue600 else Slate700
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SkyBlueLight,
                            selectedLabelColor = SkyBlue600,
                            containerColor = SurfaceSubtle,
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

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Date Selector
            Text(
                text = "Date",
                style = MaterialTheme.typography.labelLarge,
                color = Slate700,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            val now = System.currentTimeMillis()
            val oneDay = 24 * 60 * 60 * 1000L
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Pair("Today", now),
                    Pair("Yesterday", now - oneDay),
                    Pair("2 days ago", now - (2 * oneDay))
                ).forEach { (label, millis) ->
                    val isSelected = isSameDay(dateMillis, millis)
                    SuggestionChip(
                        onClick = { dateMillis = millis },
                        label = { Text(label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        shape = RoundedCornerShape(8.dp),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (isSelected) Navy900 else SurfaceSubtle,
                            labelColor = if (isSelected) Color.White else Navy900
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Notes
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Optional Note", color = Slate500) },
                placeholder = { Text("Add transaction details...", color = Slate400) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SkyBlue500,
                    unfocusedBorderColor = CardBorderLight,
                    focusedContainerColor = CardBgLight,
                    unfocusedContainerColor = CardBgLight
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            val isValid = (amountText.toDoubleOrNull() ?: 0.0) > 0
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val finalTitle = title.ifBlank { category }
                    onSave(finalTitle, amt, type, category, dateMillis, note)
                    onDismiss()
                },
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SkyBlue500,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (existingTransaction == null) "Save Transaction" else "Update Transaction",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (existingTransaction != null && onDelete != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_transaction_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ExpenseRed)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete Transaction", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    if (showDeleteConfirm && existingTransaction != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Transaction", color = Navy900, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove '${existingTransaction.title}' (${currencySymbol}${formatAmount(existingTransaction.amount)})?", color = Slate700) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingTransaction)
                        onDismiss()
                    }
                ) {
                    Text("Delete", color = ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel", color = Slate500)
                }
            }
        )
    }
}

private fun isSameDay(t1: Long, t2: Long): Boolean {
    val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
    val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
    return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
            c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
}
