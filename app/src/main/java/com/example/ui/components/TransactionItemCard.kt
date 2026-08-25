package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.TransactionEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionItemCard(
    transaction: TransactionEntity,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val isIncome = transaction.type == "INCOME"
    val dateFormat = SimpleDateFormat("dd MMM", Locale.ENGLISH)
    val dateString = dateFormat.format(Date(transaction.dateMillis))
    val (catBg, catIconColor) = getCategoryBadgeColors(transaction.category, isIncome)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, CardBorderLight, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("transaction_item_${transaction.id}"),
        color = CardBgLight,
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // High Density 44dp Rounded-xl Icon Box with Category Tint
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = catBg,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = getCategoryIcon(transaction.category),
                            contentDescription = transaction.category,
                            tint = catIconColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Details (Title, Date • Category)
                Column {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        color = Slate900,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$dateString • ${transaction.category}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Slate400,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Amount: High Density Emerald for Income, Red for Expense
            Text(
                text = "${if (isIncome) "+ " else "- "}$currencySymbol${formatAmount(transaction.amount)}",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = if (isIncome) IncomeEmerald else ExpenseRed,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase(Locale.ROOT)) {
        "food", "groceries", "dining", "swiggy", "zomato" -> Icons.Default.Restaurant
        "transport", "fuel", "ride", "metro", "uber", "ola" -> Icons.Default.DirectionsCar
        "shopping", "clothing", "ecommerce", "amazon", "flipkart" -> Icons.Default.ShoppingBag
        "bills", "utilities", "electricity", "water", "recharge" -> Icons.Default.ReceiptLong
        "entertainment", "movies", "games", "netflix" -> Icons.Default.ConfirmationNumber
        "health", "pharmacy", "medical", "doctor" -> Icons.Default.LocalPharmacy
        "education", "books", "courses", "tuition" -> Icons.Default.School
        "travel", "flights", "hotels" -> Icons.Default.Flight
        "subscriptions", "streaming", "spotify" -> Icons.Default.Loyalty
        "salary", "payroll", "stipend" -> Icons.Default.AccountBalance
        "freelance", "business" -> Icons.Default.Work
        "pocket money", "gift", "rewards", "cashback" -> Icons.Default.CardGiftcard
        "savings", "investment" -> Icons.Default.Savings
        else -> Icons.Default.AttachMoney
    }
}

fun getCategoryBadgeColors(category: String, isIncome: Boolean): Pair<Color, Color> {
    if (isIncome) {
        return when (category.lowercase(Locale.ROOT)) {
            "salary", "payroll", "stipend" -> Pair(SalaryBlueBg, SalaryBlueIcon)
            "gift", "rewards", "cashback" -> Pair(FoodOrangeBg, FoodOrangeIcon)
            else -> Pair(HealthEmeraldBg, HealthEmeraldIcon)
        }
    }

    return when (category.lowercase(Locale.ROOT)) {
        "food", "groceries", "dining", "swiggy", "zomato" -> Pair(FoodOrangeBg, FoodOrangeIcon)
        "transport", "fuel", "ride", "metro", "uber", "ola" -> Pair(TransportPurpleBg, TransportPurpleIcon)
        "shopping", "clothing", "ecommerce", "amazon", "flipkart" -> Pair(ShoppingPinkBg, ShoppingPinkIcon)
        "education", "books", "courses", "tuition" -> Pair(SalaryBlueBg, SalaryBlueIcon)
        "bills", "utilities", "electricity", "water", "recharge" -> Pair(BillsAmberBg, BillsAmberIcon)
        "entertainment", "movies", "games", "netflix" -> Pair(EntertainmentVioletBg, EntertainmentVioletIcon)
        "health", "pharmacy", "medical", "doctor" -> Pair(HealthEmeraldBg, HealthEmeraldIcon)
        "travel", "flights", "hotels" -> Pair(SkyBlueLight, SkyBlue600)
        "subscriptions", "streaming", "spotify" -> Pair(EntertainmentVioletBg, EntertainmentVioletIcon)
        else -> Pair(Slate100, Slate600)
    }
}

