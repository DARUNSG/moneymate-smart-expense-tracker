package com.example.engine

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

data class ParsedTransactionResult(
    val amount: Double,
    val type: String, // "EXPENSE" or "INCOME"
    val merchantOrTitle: String,
    val category: String,
    val dateMillis: Long,
    val accountInfo: String? = null,
    val rawSnippet: String,
    val confidence: Float = 1.0f
)

object TransactionParser {

    private val EXPENSE_KEYWORDS = listOf(
        "debited", "spent", "paid", "sent to", "withdrawn", "charged", "dr", "purchase of",
        "transferred to", "payment to", "deducted", "used at", "order placed"
    )

    private val INCOME_KEYWORDS = listOf(
        "credited", "received", "deposited", "cr", "salary", "cashback", "refund",
        "added to account", "received from", "transfer from", "bonus", "reward"
    )

    // Common Indian & Global Merchants to Category mappings
    private val MERCHANT_CATEGORY_MAP = mapOf(
        "swiggy" to Pair("Food", "Swiggy"),
        "zomato" to Pair("Food", "Zomato"),
        "blinkit" to Pair("Food", "Blinkit Groceries"),
        "zepto" to Pair("Food", "Zepto Groceries"),
        "instamart" to Pair("Food", "Instamart"),
        "bigbasket" to Pair("Food", "BigBasket"),
        "starbucks" to Pair("Food", "Starbucks"),
        "mcdonald" to Pair("Food", "McDonald's"),
        "kfc" to Pair("Food", "KFC"),
        "domino" to Pair("Food", "Domino's Pizza"),
        "pizza hut" to Pair("Food", "Pizza Hut"),
        "uber" to Pair("Transport", "Uber Ride"),
        "ola" to Pair("Transport", "Ola Cabs"),
        "rapido" to Pair("Transport", "Rapido Bike"),
        "metro" to Pair("Transport", "Metro Transit"),
        "petrol" to Pair("Transport", "Fuel / Petrol"),
        "fuel" to Pair("Transport", "Fuel Station"),
        "indian oil" to Pair("Transport", "Indian Oil"),
        "bharat petroleum" to Pair("Transport", "Bharat Petroleum"),
        "hpcl" to Pair("Transport", "HP Petrol"),
        "irctc" to Pair("Travel", "IRCTC Train Ticket"),
        "makemytrip" to Pair("Travel", "MakeMyTrip"),
        "cleartrip" to Pair("Travel", "Cleartrip"),
        "indigo" to Pair("Travel", "IndiGo Airlines"),
        "air india" to Pair("Travel", "Air India"),
        "amazon" to Pair("Shopping", "Amazon"),
        "flipkart" to Pair("Shopping", "Flipkart"),
        "myntra" to Pair("Shopping", "Myntra"),
        "ajio" to Pair("Shopping", "Ajio"),
        "nykaa" to Pair("Shopping", "Nykaa"),
        "zara" to Pair("Shopping", "Zara"),
        "h&m" to Pair("Shopping", "H&M"),
        "airtel" to Pair("Bills", "Airtel Bill / Recharge"),
        "jio" to Pair("Bills", "Jio Recharge"),
        "vi" to Pair("Bills", "Vodafone Idea"),
        "bescom" to Pair("Bills", "Electricity Bill"),
        "adani electricity" to Pair("Bills", "Electricity Bill"),
        "tata power" to Pair("Bills", "Electricity Bill"),
        "gas" to Pair("Bills", "Gas Utility"),
        "netflix" to Pair("Subscriptions", "Netflix"),
        "spotify" to Pair("Subscriptions", "Spotify"),
        "prime" to Pair("Subscriptions", "Amazon Prime"),
        "hotstar" to Pair("Subscriptions", "Disney+ Hotstar"),
        "youtube" to Pair("Subscriptions", "YouTube Premium"),
        "apple.com" to Pair("Subscriptions", "Apple Services"),
        "google play" to Pair("Subscriptions", "Google Play"),
        "pvr" to Pair("Entertainment", "PVR Cinemas"),
        "inox" to Pair("Entertainment", "INOX Movies"),
        "bookmyshow" to Pair("Entertainment", "BookMyShow"),
        "apollo" to Pair("Health", "Apollo Pharmacy"),
        "1mg" to Pair("Health", "Tata 1mg"),
        "netmeds" to Pair("Health", "Netmeds Pharmacy"),
        "pharmeasy" to Pair("Health", "PharmEasy"),
        "udemy" to Pair("Education", "Udemy Course"),
        "coursera" to Pair("Education", "Coursera"),
        "salary" to Pair("Salary", "Monthly Salary"),
        "payroll" to Pair("Salary", "Company Payroll"),
        "stipend" to Pair("Salary", "Internship Stipend"),
        "freelance" to Pair("Freelance", "Freelance Client"),
        "upwork" to Pair("Freelance", "Upwork Payout"),
        "fiverr" to Pair("Freelance", "Fiverr Payout"),
        "pocket money" to Pair("Pocket Money", "Pocket Money")
    )

    fun parse(rawText: String): ParsedTransactionResult? {
        val text = rawText.trim()
        if (text.isEmpty()) return null

        val lower = text.lowercase(Locale.ROOT)

        // 1. Extract Amount
        val amount = extractAmount(text) ?: return null

        // 2. Extract Type (Expense vs Income)
        val type = extractType(lower)

        // 3. Extract Merchant / Title and Category
        val (category, title) = extractCategoryAndTitle(text, lower, type)

        // 4. Extract Account / Card info
        val accountInfo = extractAccountInfo(text)

        // 5. Extract Date (or default to current timestamp)
        val dateMillis = extractDate(text) ?: System.currentTimeMillis()

        return ParsedTransactionResult(
            amount = amount,
            type = type,
            merchantOrTitle = title,
            category = category,
            dateMillis = dateMillis,
            accountInfo = accountInfo,
            rawSnippet = if (text.length > 120) text.take(117) + "..." else text
        )
    }

    private fun extractAmount(text: String): Double? {
        // Match ₹500, Rs. 500, Rs 500, INR 500, Rs.50,000.00, INR 12,345.50
        val patterns = listOf(
            Pattern.compile("""(?:₹|Rs\.?|INR|inr|rs)\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?)"""),
            Pattern.compile("""(?:amount|amt|sum of|value)\s*(?:is|:)?\s*(?:₹|Rs\.?|INR)?\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?)""", Pattern.CASE_INSENSITIVE),
            Pattern.compile("""([0-9]{1,3}(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?)\s*(?:INR|Rs|rupees|bucks)""", Pattern.CASE_INSENSITIVE)
        )

        for (pattern in patterns) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                val rawNumber = matcher.group(1)?.replace(",", "") ?: continue
                val parsed = rawNumber.toDoubleOrNull()
                if (parsed != null && parsed > 0) {
                    return parsed
                }
            }
        }

        // Fallback: standalone number if contains "debited" or "credited"
        val fallbackPattern = Pattern.compile("""(?:debited|credited|spent|paid|received)\s+(?:by|for|with)?\s*([0-9]+(?:\.[0-9]{1,2})?)""", Pattern.CASE_INSENSITIVE)
        val fallbackMatcher = fallbackPattern.matcher(text)
        if (fallbackMatcher.find()) {
            val num = fallbackMatcher.group(1)?.toDoubleOrNull()
            if (num != null && num > 0) return num
        }

        return null
    }

    private fun extractType(lowerText: String): String {
        var expenseScore = 0
        var incomeScore = 0

        for (kw in EXPENSE_KEYWORDS) {
            if (lowerText.contains(kw)) expenseScore += 2
        }

        for (kw in INCOME_KEYWORDS) {
            if (lowerText.contains(kw)) incomeScore += 2
        }

        return if (incomeScore > expenseScore) "INCOME" else "EXPENSE"
    }

    private fun extractCategoryAndTitle(rawText: String, lowerText: String, type: String): Pair<String, String> {
        // Check for known merchants in text
        for ((key, pair) in MERCHANT_CATEGORY_MAP) {
            if (lowerText.contains(key)) {
                return pair
            }
        }

        // Regex for "to <Merchant>" or "at <Merchant>" or "via <App>"
        val toAtPattern = Pattern.compile("""(?:to|at|paid to|transferred to|vpa|info:)\s+([A-Za-z0-9\s&'-]{3,25})(?:\s+on|\s+via|\s+ref|\s+using|\.|\z)""", Pattern.CASE_INSENSITIVE)
        val matcher = toAtPattern.matcher(rawText)
        if (matcher.find()) {
            val rawName = matcher.group(1)?.trim()?.replace(Regex("""\s+"""), " ")
            if (!rawName.isNullOrEmpty() && rawName.length > 2) {
                val cleanName = rawName.split(" ").take(3).joinToString(" ").capitalizeWords()
                val inferredCategory = inferCategoryFromKeyword(cleanName.lowercase(Locale.ROOT), type)
                return Pair(inferredCategory, cleanName)
            }
        }

        // Default categories & title based on type
        return if (type == "INCOME") {
            if (lowerText.contains("salary")) {
                Pair("Salary", "Salary Credit")
            } else if (lowerText.contains("cashback") || lowerText.contains("reward")) {
                Pair("Gift", "Cashback Reward")
            } else if (lowerText.contains("refund")) {
                Pair("Other", "Refund Received")
            } else {
                Pair("Income", "Payment Received")
            }
        } else {
            Pair("Other", "General Expense")
        }
    }

    private fun inferCategoryFromKeyword(keyword: String, type: String): String {
        if (type == "INCOME") return "Income"
        return when {
            keyword.contains("food") || keyword.contains("cafe") || keyword.contains("restaurant") || keyword.contains("bake") || keyword.contains("kitchen") -> "Food"
            keyword.contains("ride") || keyword.contains("cab") || keyword.contains("taxi") || keyword.contains("bus") || keyword.contains("toll") -> "Transport"
            keyword.contains("mart") || keyword.contains("store") || keyword.contains("shop") || keyword.contains("mall") -> "Shopping"
            keyword.contains("bill") || keyword.contains("power") || keyword.contains("elect") || keyword.contains("recharge") -> "Bills"
            keyword.contains("movie") || keyword.contains("play") || keyword.contains("game") -> "Entertainment"
            keyword.contains("clinic") || keyword.contains("med") || keyword.contains("hospital") || keyword.contains("care") -> "Health"
            keyword.contains("flight") || keyword.contains("air") || keyword.contains("hotel") || keyword.contains("trip") -> "Travel"
            keyword.contains("sub") || keyword.contains("cloud") || keyword.contains("plus") -> "Subscriptions"
            else -> "Other"
        }
    }

    private fun extractAccountInfo(text: String): String? {
        val pattern = Pattern.compile("""(?:A/c|Acct|Account|Card|ending|A/C)\s*(?:no\.?)?\s*(?:ending\s*)?[Xx*]*([0-9]{3,4})""", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(text)
        return if (matcher.find()) {
            "A/c ending in " + matcher.group(1)
        } else {
            val upiPattern = Pattern.compile("""UPI Ref(?:\s*no\.?)?\s*([0-9]{6,12})""", Pattern.CASE_INSENSITIVE)
            val upiMatcher = upiPattern.matcher(text)
            if (upiMatcher.find()) "UPI Ref: " + upiMatcher.group(1) else null
        }
    }

    private fun extractDate(text: String): Long? {
        // Matches dates like 24-Aug-2026, 24/08/2026, 24 Aug 2026
        val dateFormats = listOf(
            SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd/MM/yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH),
            SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH)
        )

        val datePattern = Pattern.compile("""([0-9]{1,2}[-/\s][A-Za-z]{3,9}[-/\s][0-9]{4}|[0-9]{1,2}[-/\s][0-9]{1,2}[-/\s][0-9]{4})""")
        val matcher = datePattern.matcher(text)
        if (matcher.find()) {
            val dateStr = matcher.group(1)?.replace("/", "-")?.replace(" ", "-") ?: return null
            for (format in dateFormats) {
                try {
                    val d = format.parse(dateStr)
                    if (d != null) return d.time
                } catch (_: Exception) { }
            }
        }
        return null
    }

    private fun String.capitalizeWords(): String = split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
    }
}
