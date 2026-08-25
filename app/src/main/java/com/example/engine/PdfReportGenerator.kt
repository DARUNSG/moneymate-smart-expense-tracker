package com.example.engine

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.entity.TransactionEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

    fun generateMonthlyReport(
        context: Context,
        monthName: String, // e.g. "August 2026"
        currencySymbol: String,
        transactions: List<TransactionEntity>
    ): File? {
        val sortedTransactions = transactions.sortedBy { it.dateMillis }
        val totalIncome = sortedTransactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val totalExpenses = sortedTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val totalSavings = totalIncome - totalExpenses

        val pdfDocument = PdfDocument()
        val pageWidth = 595 // Standard A4 width in points (72 dpi)
        val pageHeight = 842 // Standard A4 height in points

        val titlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42) // Slate 900 / Dark Blue
            textSize = 18f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val subtitlePaint = Paint().apply {
            color = Color.rgb(100, 116, 139) // Slate 500
            textSize = 10f
            isAntiAlias = true
        }

        val cardBgPaint = Paint().apply {
            color = Color.rgb(241, 245, 249) // Slate 100
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        val primaryBrandPaint = Paint().apply {
            color = Color.rgb(14, 165, 233) // Sky Blue 500
            isAntiAlias = true
        }

        val darkBluePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            isAntiAlias = true
        }

        val textPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9.5f
            isAntiAlias = true
        }

        val textBoldPaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 9.5f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val headerTextPaint = Paint().apply {
            color = Color.rgb(255, 255, 255)
            textSize = 9f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val rowAltBgPaint = Paint().apply {
            color = Color.rgb(248, 250, 252) // Very light slate
            style = Paint.Style.FILL
        }

        val linePaint = Paint().apply {
            color = Color.rgb(226, 232, 240)
            strokeWidth = 0.8f
        }

        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)

        val itemsPerPage = 20
        val totalPages = if (sortedTransactions.isEmpty()) 1 else ((sortedTransactions.size + 15) / itemsPerPage) + 1
        var currentPageNum = 1
        var transactionIndex = 0

        while (transactionIndex < sortedTransactions.size || currentPageNum == 1) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, currentPageNum).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            var yPos = 36f

            // Top Header Bar
            val topBarRect = RectF(36f, yPos, (pageWidth - 36).toFloat(), yPos + 4f)
            canvas.drawRoundRect(topBarRect, 2f, 2f, primaryBrandPaint)
            yPos += 24f

            // App Title & Month
            canvas.drawText("MoneyMate – Monthly Financial Report", 36f, yPos, titlePaint)
            yPos += 14f
            canvas.drawText("Generated on ${SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.ENGLISH).format(Date())}", 36f, yPos, subtitlePaint)
            yPos += 20f

            if (currentPageNum == 1) {
                // Summary Box
                val summaryRect = RectF(36f, yPos, (pageWidth - 36).toFloat(), yPos + 75f)
                canvas.drawRoundRect(summaryRect, 8f, 8f, cardBgPaint)

                val colWidth = (pageWidth - 72) / 4f
                val boxY = yPos + 18f

                // Col 1: Month
                canvas.drawText("Month", 50f, boxY, subtitlePaint)
                canvas.drawText(monthName, 50f, boxY + 16f, textBoldPaint)

                // Col 2: Total Income
                canvas.drawText("Total Income", 50f + colWidth, boxY, subtitlePaint)
                canvas.drawText("$currencySymbol${formatAmount(totalIncome)}", 50f + colWidth, boxY + 16f, textBoldPaint)

                // Col 3: Total Expenses
                canvas.drawText("Total Expenses", 50f + colWidth * 2, boxY, subtitlePaint)
                canvas.drawText("$currencySymbol${formatAmount(totalExpenses)}", 50f + colWidth * 2, boxY + 16f, textBoldPaint)

                // Col 4: Total Savings & Count
                canvas.drawText("Total Savings (${sortedTransactions.size} txns)", 50f + colWidth * 3, boxY, subtitlePaint)
                val savingsColor = if (totalSavings >= 0) Color.rgb(2, 132, 199) else Color.rgb(220, 38, 38)
                val savingsPaint = Paint(textBoldPaint).apply { color = savingsColor }
                canvas.drawText("$currencySymbol${formatAmount(totalSavings)}", 50f + colWidth * 3, boxY + 16f, savingsPaint)

                yPos += 95f
            }

            // Transaction Details Section Header
            canvas.drawText("Transaction Details", 36f, yPos, titlePaint.apply { textSize = 13f })
            yPos += 16f

            // Table Header Bar
            val tableHeaderRect = RectF(36f, yPos, (pageWidth - 36).toFloat(), yPos + 22f)
            canvas.drawRoundRect(tableHeaderRect, 4f, 4f, darkBluePaint)

            val noX = 46f
            val dateX = 80f
            val titleX = 160f
            val catX = 330f
            val typeX = 420f
            val amountX = 480f

            canvas.drawText("No.", noX, yPos + 14f, headerTextPaint)
            canvas.drawText("Date", dateX, yPos + 14f, headerTextPaint)
            canvas.drawText("Transaction", titleX, yPos + 14f, headerTextPaint)
            canvas.drawText("Category", catX, yPos + 14f, headerTextPaint)
            canvas.drawText("Type", typeX, yPos + 14f, headerTextPaint)
            canvas.drawText("Amount", amountX, yPos + 14f, headerTextPaint)
            yPos += 26f

            val startIdx = transactionIndex
            val endIdx = (startIdx + (if (currentPageNum == 1) 18 else 24)).coerceAtMost(sortedTransactions.size)

            if (sortedTransactions.isEmpty()) {
                canvas.drawText("No transactions recorded for this period.", 50f, yPos + 20f, subtitlePaint)
                yPos += 40f
            } else {
                for (i in startIdx until endIdx) {
                    val txn = sortedTransactions[i]
                    val isAlt = (i % 2 == 1)

                    if (isAlt) {
                        val rowRect = RectF(36f, yPos - 2f, (pageWidth - 36).toFloat(), yPos + 18f)
                        canvas.drawRect(rowRect, rowAltBgPaint)
                    }

                    canvas.drawLine(36f, yPos + 18f, (pageWidth - 36).toFloat(), yPos + 18f, linePaint)

                    val rowNum = (i + 1).toString()
                    val dateStr = dateFormat.format(Date(txn.dateMillis))
                    val titleSnippet = if (txn.title.length > 24) txn.title.take(22) + ".." else txn.title
                    val catSnippet = if (txn.category.length > 14) txn.category.take(12) + ".." else txn.category
                    val isIncome = txn.type == "INCOME"
                    val amountStr = (if (isIncome) "+ " else "- ") + currencySymbol + formatAmount(txn.amount)

                    canvas.drawText(rowNum, noX, yPos + 12f, textPaint)
                    canvas.drawText(dateStr, dateX, yPos + 12f, textPaint)
                    canvas.drawText(titleSnippet, titleX, yPos + 12f, textBoldPaint)
                    canvas.drawText(catSnippet, catX, yPos + 12f, textPaint)
                    canvas.drawText(if (isIncome) "Income" else "Expense", typeX, yPos + 12f, textPaint)

                    val amtColor = if (isIncome) Color.rgb(2, 132, 199) else Color.rgb(15, 23, 42)
                    canvas.drawText(amountStr, amountX, yPos + 12f, textBoldPaint.apply { color = amtColor })

                    yPos += 22f
                }
                transactionIndex = endIdx
            }

            // Footer
            val footerY = pageHeight - 36f
            canvas.drawLine(36f, footerY - 10f, (pageWidth - 36).toFloat(), footerY - 10f, linePaint)
            canvas.drawText("MoneyMate App • Confidential Financial Record", 36f, footerY, subtitlePaint)
            canvas.drawText("Page $currentPageNum", (pageWidth - 80).toFloat(), footerY, subtitlePaint)

            pdfDocument.finishPage(page)
            currentPageNum++

            if (transactionIndex >= sortedTransactions.size) break
        }

        return try {
            val cacheDir = File(context.cacheDir, "reports")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val fileName = "MoneyMate_Report_${monthName.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
            val file = File(cacheDir, fileName)
            val fos = FileOutputStream(file)
            pdfDocument.writeTo(fos)
            fos.flush()
            fos.close()
            pdfDocument.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
            null
        }
    }

    fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "MoneyMate Financial Report")
            putExtra(Intent.EXTRA_TEXT, "Here is your monthly financial summary from MoneyMate.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share / Open PDF Report"))
    }

    private fun formatAmount(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            String.format(Locale.ENGLISH, "%,d", amount.toLong())
        } else {
            String.format(Locale.ENGLISH, "%,.2f", amount)
        }
    }
}
