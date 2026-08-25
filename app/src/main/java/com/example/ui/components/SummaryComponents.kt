package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.FinancialInsight
import com.example.engine.InsightType
import com.example.ui.theme.*

@Composable
fun BalanceCard(
    balance: Double,
    totalIncome: Double,
    totalExpenses: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    onAddClick: () -> Unit = {},
    onScanSmsClick: () -> Unit = {}
) {
    val (integerPart, decimalPart) = formatAmountSplit(balance)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("balance_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Navy900),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            SkyBlue500.copy(alpha = 0.18f),
                            Navy900
                        ),
                        radius = 450f
                    )
                )
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Label
                Text(
                    text = "Available Balance",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = SkyBlue400.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                // High Density Display Balance: Integer large & bold, decimals slightly lighter
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$currencySymbol$integerPart",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 36.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = ".$decimalPart",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        color = Color.White.copy(alpha = 0.65f),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp, start = 1.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // High Density Grid Split: Income & Expenses
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Income Mini Box
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.10f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SkyBlue400.copy(alpha = 0.20f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDownward,
                                        contentDescription = "Income",
                                        tint = SkyBlue400,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "INCOME",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = SkyBlue400,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$currencySymbol${formatAmount(totalIncome)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Expenses Mini Box
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.10f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFF87171).copy(alpha = 0.20f), // Red-400 / 20
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = "Expenses",
                                        tint = Color(0xFFF87171),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "EXPENSES",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        letterSpacing = 0.5.sp
                                    ),
                                    color = Color(0xFFFCA5A5), // Red-300
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$currencySymbol${formatAmount(totalExpenses)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InboxNoticeBanner(
    pendingCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (pendingCount <= 0) return

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, SkyBorderSubtle, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("inbox_notice_banner"),
        shape = RoundedCornerShape(16.dp),
        color = SkyBlueSubtle
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(SkyBlue500),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            val annotatedText = buildAnnotatedString {
                append("You have ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold, color = Navy900)) {
                    append("$pendingCount new")
                }
                append(" transaction${if (pendingCount != 1) "s" else ""} waiting for verification in your Inbox.")
            }

            Text(
                text = annotatedText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = Color(0xFF0369A1), // Sky-800
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Go",
                tint = SkyBlue600,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun MonthlySavingsTargetCard(
    target: Double,
    saved: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    onEditTarget: () -> Unit = {}
) {
    if (target <= 0) return

    val progress = (saved / target).coerceIn(0.0, 1.0).toFloat()
    val percentage = (progress * 100).toInt()
    val remaining = (target - saved).coerceAtLeast(0.0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("savings_target_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBgLight),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(SkyBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Savings,
                            contentDescription = "Savings Target",
                            tint = SkyBlue600,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Monthly Savings Target",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        color = Navy900,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SkyBlueLight
                ) {
                    Text(
                        text = "$percentage%",
                        style = MaterialTheme.typography.labelMedium,
                        color = SkyBlue600,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = SkyBlue500,
                trackColor = SurfaceSubtle
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Saved $currencySymbol${formatAmount(saved)} of $currencySymbol${formatAmount(target)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = if (remaining > 0) "$currencySymbol${formatAmount(remaining)} left" else "Achieved! 🎯",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (remaining > 0) Navy900 else IncomeEmerald,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun InsightBannerCard(
    insight: FinancialInsight,
    modifier: Modifier = Modifier
) {
    val (bgColor, borderColor, iconColor, icon) = when (insight.type) {
        InsightType.WARNING -> Quad(Color(0xFFFEF2F2), Color(0xFFFEE2E2), ExpenseRed, Icons.Default.Warning)
        InsightType.SUCCESS -> Quad(SkyBlueSubtle, SkyBorderSubtle, IncomeEmerald, Icons.Default.CheckCircle)
        InsightType.ADVICE -> Quad(SkyBlueSubtle, SkyBorderSubtle, SkyBlue500, Icons.Default.Lightbulb)
        InsightType.INFO -> Quad(SurfaceSubtle, CardBorderLight, Navy900, Icons.Default.Info)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = insight.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                    color = Navy900,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = insight.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = Slate700
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

fun formatAmount(amount: Double): String {
    return if (amount % 1.0 == 0.0) {
        String.format("%,d", amount.toLong())
    } else {
        String.format("%,.2f", amount)
    }
}

fun formatAmountSplit(amount: Double): Pair<String, String> {
    val fullFormatted = String.format("%,.2f", amount)
    val parts = fullFormatted.split(".")
    return if (parts.size == 2) {
        Pair(parts[0], parts[1])
    } else {
        Pair(parts[0], "00")
    }
}

