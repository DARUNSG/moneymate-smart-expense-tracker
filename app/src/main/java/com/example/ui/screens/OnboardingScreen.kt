package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Savings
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
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onComplete: (name: String, currency: String, income: Double, savingsTarget: Double, initialBalance: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf("₹") }
    var incomeText by remember { mutableStateOf("") }
    var savingsTargetText by remember { mutableStateOf("") }
    var initialBalanceText by remember { mutableStateOf("") }

    val currencyList = listOf("₹", "$", "€", "£", "AED", "SGD", "¥")

    Surface(
        modifier = modifier.fillMaxSize(),
        color = AppBgLight
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Logo & Welcome Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Navy900,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "M",
                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp),
                            color = SkyBlue400,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "MoneyMate",
                        style = MaterialTheme.typography.titleLarge,
                        color = Navy900,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Smart Personal Money Tracking",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate500
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Welcome aboard!",
                style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp),
                color = Navy900,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Let's personalize your money management experience in 30 seconds.",
                style = MaterialTheme.typography.bodyMedium,
                color = Slate500
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 1. Name
            Text(text = "What should we call you?", style = MaterialTheme.typography.labelLarge, color = Navy900)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("e.g. Alex, Rahul, Sarah", color = Slate400) },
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
                    .testTag("onboarding_name_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Preferred Currency
            Text(text = "Preferred Currency", style = MaterialTheme.typography.labelLarge, color = Navy900)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                currencyList.forEach { cur ->
                    val isSelected = cur == selectedCurrency
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCurrency = cur },
                        label = { Text(cur, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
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

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Monthly Income / Allowance
            Text(text = "Estimated Monthly Income / Allowance", style = MaterialTheme.typography.labelLarge, color = Navy900)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = incomeText,
                onValueChange = { if (it.matches(Regex("""^\d*(\.\d{0,2})?$"""))) incomeText = it },
                placeholder = { Text("e.g. 45000", color = Slate400) },
                leadingIcon = { Text(selectedCurrency, fontWeight = FontWeight.Bold, color = Navy900) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SkyBlue500,
                    unfocusedBorderColor = CardBorderLight,
                    focusedContainerColor = CardBgLight,
                    unfocusedContainerColor = CardBgLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_income_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 4. Monthly Savings Target
            Text(text = "Monthly Savings Target", style = MaterialTheme.typography.labelLarge, color = Navy900)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = savingsTargetText,
                onValueChange = { if (it.matches(Regex("""^\d*(\.\d{0,2})?$"""))) savingsTargetText = it },
                placeholder = { Text("e.g. 10000", color = Slate400) },
                leadingIcon = { Text(selectedCurrency, fontWeight = FontWeight.Bold, color = Navy900) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SkyBlue500,
                    unfocusedBorderColor = CardBorderLight,
                    focusedContainerColor = CardBgLight,
                    unfocusedContainerColor = CardBgLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_target_input")
            )

            Spacer(modifier = Modifier.height(18.dp))

            // 5. Initial Balance
            Text(text = "Current Bank / Cash Balance (Optional)", style = MaterialTheme.typography.labelLarge, color = Navy900)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = initialBalanceText,
                onValueChange = { if (it.matches(Regex("""^\d*(\.\d{0,2})?$"""))) initialBalanceText = it },
                placeholder = { Text("e.g. 25000 (leave 0 if new)", color = Slate400) },
                leadingIcon = { Text(selectedCurrency, fontWeight = FontWeight.Bold, color = Navy900) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SkyBlue500,
                    unfocusedBorderColor = CardBorderLight,
                    focusedContainerColor = CardBgLight,
                    unfocusedContainerColor = CardBgLight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_balance_input")
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Submit Button
            Button(
                onClick = {
                    val income = incomeText.toDoubleOrNull() ?: 0.0
                    val target = savingsTargetText.toDoubleOrNull() ?: 0.0
                    val initial = initialBalanceText.toDoubleOrNull() ?: 0.0
                    onComplete(name.ifBlank { "User" }, selectedCurrency, income, target, initial)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_submit_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500)
            ) {
                Text(
                    text = "Get Started with MoneyMate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
