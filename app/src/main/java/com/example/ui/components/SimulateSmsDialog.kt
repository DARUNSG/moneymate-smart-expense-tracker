package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun SimulateSmsDialog(
    onDismiss: () -> Unit,
    onParseText: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }

    val sampleSmsList = listOf(
        Pair("Swiggy ₹750", "Dear Customer, INR 750.00 spent on your Credit Card ending 4821 at Swiggy on 25-Aug-2026. Avail balance INR 34,200.00."),
        Pair("Salary ₹25,000", "Your Salary of INR 25,000.00 has been credited to A/c ending 9120 on 01-Aug-2026. Ref 9283741."),
        Pair("Uber ₹120", "Paid Rs 120.00 to Uber India via UPI. Ref No 491028374."),
        Pair("HDFC ₹500", "INR 500.00 debited from A/c **4321 on 25-Aug-2026 for transaction at Starbucks."),
        Pair("Amazon ₹2,499", "Your A/C *5678 is debited for INR 2,499.00 on 24-Aug-2026 towards Amazon Order."),
        Pair("PhonePe ₹350", "Paid ₹350 to Domino's Pizza on PhonePe. Txn ID: T260825120394."),
        Pair("Cashback ₹50", "You received cashback of Rs. 50 in your wallet for UPI payment.")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = SkyBlue500,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Automatic Recognition",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = Navy900,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Paste any Bank SMS, UPI notification, or credit/debit card message to automatically extract amount, type, merchant, and category.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Slate500
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Try with sample bank SMS:",
                    style = MaterialTheme.typography.labelMedium,
                    color = Navy900,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sampleSmsList.forEach { (label, message) ->
                        SuggestionChip(
                            onClick = { rawText = message },
                            label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                            shape = RoundedCornerShape(8.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = SurfaceSubtle,
                                labelColor = Navy900
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text("e.g. INR 500 debited from A/c *1234 for Swiggy...", color = Slate400) },
                    minLines = 4,
                    maxLines = 6,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SkyBlue500,
                        unfocusedBorderColor = CardBorderLight,
                        focusedContainerColor = CardBgLight,
                        unfocusedContainerColor = CardBgLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sms_input_field")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "🔒 Privacy: All text analysis is performed 100% locally on your device. Detected transactions go to Inbox for your verification before being added.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    lineHeight = 15.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (rawText.isNotBlank()) {
                        onParseText(rawText)
                        onDismiss()
                    }
                },
                enabled = rawText.isNotBlank(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyBlue500),
                modifier = Modifier.testTag("detect_sms_button")
            ) {
                Text("Process to Inbox", fontWeight = FontWeight.Bold)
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
