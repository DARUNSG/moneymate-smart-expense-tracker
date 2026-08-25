package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.GoalEntity
import com.example.data.local.entity.InboxItemEntity
import com.example.ui.theme.*

@Composable
fun EditInboxItemDialog(
    item: InboxItemEntity,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onApprove: (customTitle: String, customCategory: String, customAmount: Double) -> Unit
) {
    var title by remember { mutableStateOf(item.extractedTitle) }
    var category by remember { mutableStateOf(item.extractedCategory) }
    var amountText by remember { mutableStateOf(item.extractedAmount.toString()) }

    val categories = if (item.extractedType == "INCOME") {
        listOf("Salary", "Pocket Money", "Freelance", "Business", "Gift", "Other")
    } else {
        listOf("Food", "Transport", "Shopping", "Education", "Bills", "Entertainment", "Health", "Travel", "Subscriptions", "Other")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Detected Transaction",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                color = Navy900,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        if (input.matches(Regex("""^\d*(\.\d{0,2})?$"""))) amountText = input
                    },
                    label = { Text("Amount", color = Slate500) },
                    leadingIcon = { Text(currencySymbol, fontWeight = FontWeight.Bold, color = Navy900) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Merchant", color = Slate500) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    color = Slate700,
                    fontWeight = FontWeight.SemiBold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = cat == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { category = cat },
                            label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                            shape = RoundedCornerShape(8.dp),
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: item.extractedAmount
                    onApprove(title.ifBlank { item.extractedTitle }, category, amt)
                    onDismiss()
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500)
            ) {
                Text("Approve & Save", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate500)
            }
        },
        containerColor = CardBgLight,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun AddGoalDialog(
    existingGoal: GoalEntity? = null,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (name: String, targetAmount: Double, currentSaved: Double, targetDays: Int) -> Unit
) {
    var name by remember { mutableStateOf(existingGoal?.name ?: "") }
    var targetText by remember { mutableStateOf(existingGoal?.targetAmount?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "") }
    var savedText by remember { mutableStateOf(existingGoal?.currentSaved?.let { if (it % 1.0 == 0.0) it.toLong().toString() else it.toString() } ?: "0") }
    var targetMonths by remember { mutableStateOf("3") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existingGoal == null) "New Savings Goal" else "Edit Goal",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                color = Navy900,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Goal Name", color = Slate500) },
                    placeholder = { Text("e.g. New Laptop, Vacation, Emergency Fund", color = Slate400) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("goal_name_input")
                )

                OutlinedTextField(
                    value = targetText,
                    onValueChange = { input ->
                        if (input.matches(Regex("""^\d*(\.\d{0,2})?$"""))) targetText = input
                    },
                    label = { Text("Target Amount", color = Slate500) },
                    leadingIcon = { Text(currencySymbol, fontWeight = FontWeight.Bold, color = Navy900) },
                    placeholder = { Text("50000", color = Slate400) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("goal_target_input")
                )

                OutlinedTextField(
                    value = savedText,
                    onValueChange = { input ->
                        if (input.matches(Regex("""^\d*(\.\d{0,2})?$"""))) savedText = input
                    },
                    label = { Text("Already Saved", color = Slate500) },
                    leadingIcon = { Text(currencySymbol, fontWeight = FontWeight.Bold, color = Navy900) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("goal_saved_input")
                )

                OutlinedTextField(
                    value = targetMonths,
                    onValueChange = { input ->
                        if (input.matches(Regex("""^\d{0,2}$"""))) targetMonths = input
                    },
                    label = { Text("Target Timeline (Months)", color = Slate500) },
                    placeholder = { Text("3", color = Slate400) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            val target = targetText.toDoubleOrNull() ?: 0.0
            val months = (targetMonths.toIntOrNull() ?: 3).coerceAtLeast(1)

            Button(
                onClick = {
                    if (name.isNotBlank() && target > 0) {
                        val saved = savedText.toDoubleOrNull() ?: 0.0
                        onSave(name, target, saved, months * 30)
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank() && target > 0,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500),
                modifier = Modifier.testTag("save_goal_button")
            ) {
                Text("Save Goal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate500)
            }
        },
        containerColor = CardBgLight,
        shape = RoundedCornerShape(20.dp)
    )
}

@Composable
fun SetBudgetDialog(
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (category: String, amount: Double) -> Unit
) {
    val categories = listOf("Food", "Transport", "Shopping", "Entertainment", "Bills", "Subscriptions", "Health", "Education", "Travel", "Other")
    var selectedCategory by remember { mutableStateOf("Food") }
    var budgetText by remember { mutableStateOf("5000") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Set Monthly Category Budget",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                color = Navy900,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Select Category", style = MaterialTheme.typography.labelMedium, color = Slate700, fontWeight = FontWeight.SemiBold)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = cat == selectedCategory
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                            shape = RoundedCornerShape(8.dp),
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

                OutlinedTextField(
                    value = budgetText,
                    onValueChange = { input ->
                        if (input.matches(Regex("""^\d*(\.\d{0,2})?$"""))) budgetText = input
                    },
                    label = { Text("Monthly Limit for $selectedCategory", color = Slate500) },
                    leadingIcon = { Text(currencySymbol, fontWeight = FontWeight.Bold, color = Navy900) },
                    placeholder = { Text("5000", color = Slate400) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("budget_amount_input")
                )

                Text(
                    text = "You will receive subtle warnings when your spending in $selectedCategory reaches 80% or exceeds this limit.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500
                )
            }
        },
        confirmButton = {
            val limit = budgetText.toDoubleOrNull() ?: 0.0
            Button(
                onClick = {
                    if (limit > 0) {
                        onSave(selectedCategory, limit)
                        onDismiss()
                    }
                },
                enabled = limit > 0,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500),
                modifier = Modifier.testTag("save_budget_button")
            ) {
                Text("Set Budget", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Slate500)
            }
        },
        containerColor = CardBgLight,
        shape = RoundedCornerShape(20.dp)
    )
}
