package com.example.service

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.model.BillSummary
import com.example.data.model.Mess
import com.example.data.model.MessDashboardSummary
import com.example.engine.CalculationEngine
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfVoucherService {

    fun generateAndSharePdfVoucher(
        context: Context,
        mess: Mess?,
        monthStr: String,
        summary: MessDashboardSummary,
        memberBills: List<BillSummary>,
        fixedRentPerMember: Double = 0.0
    ): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 page
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val paint = Paint()
        val textPaint = Paint().apply {
            isAntiAlias = true
            textSize = 12f
            color = Color.DKGRAY
        }

        // Header Background Banner
        paint.color = Color.rgb(10, 104, 71) // Emerald Primary
        canvas.drawRect(0f, 0f, 595f, 90f, paint)

        // Header Text
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        canvas.drawText("MEAL COUNTER — MONTHLY MESS STATEMENT", 30f, 40f, titlePaint)

        val subTitlePaint = Paint().apply {
            color = Color.rgb(200, 235, 217)
            textSize = 12f
            isAntiAlias = true
        }
        val messName = mess?.name ?: "Chattogram Bachelor Mess"
        canvas.drawText("$messName  |  Period: $monthStr", 30f, 65f, subTitlePaint)

        // Summary Box
        paint.color = Color.rgb(243, 248, 244)
        canvas.drawRoundRect(30f, 105f, 565f, 175f, 12f, 12f, paint)

        val boldPaint = Paint().apply {
            isAntiAlias = true
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.BLACK
        }

        canvas.drawText("Total Mess Meals: ${CalculationEngine.formatMeals(summary.totalMeals)}", 45f, 130f, boldPaint)
        canvas.drawText("Total Expenses: ৳${String.format("%.2f", summary.totalExpense)}", 45f, 155f, boldPaint)

        canvas.drawText("Calculated Meal Rate: ৳${String.format("%.2f", summary.mealRate)}", 300f, 130f, boldPaint)
        canvas.drawText("Total Active Members: ${memberBills.size}", 300f, 155f, boldPaint)

        // Table Header
        var currentY = 210f
        paint.color = Color.rgb(228, 236, 229)
        canvas.drawRect(30f, currentY, 565f, currentY + 25f, paint)

        val tableHeaderPaint = Paint().apply {
            isAntiAlias = true
            textSize = 10f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = Color.BLACK
        }

        canvas.drawText("Member Name", 40f, currentY + 16f, tableHeaderPaint)
        canvas.drawText("Meals", 170f, currentY + 16f, tableHeaderPaint)
        canvas.drawText("Meal Cost", 230f, currentY + 16f, tableHeaderPaint)
        canvas.drawText("Rent/Fixed", 310f, currentY + 16f, tableHeaderPaint)
        canvas.drawText("Deposits", 390f, currentY + 16f, tableHeaderPaint)
        canvas.drawText("Net Due / (+Surplus)", 465f, currentY + 16f, tableHeaderPaint)

        currentY += 25f

        // Table Rows
        val rowPaint = Paint().apply {
            isAntiAlias = true
            textSize = 10f
            color = Color.rgb(30, 30, 30)
        }

        val linePaint = Paint().apply {
            color = Color.rgb(220, 225, 220)
            strokeWidth = 1f
        }

        memberBills.forEach { bill ->
            currentY += 22f
            canvas.drawText(bill.memberName.take(18), 40f, currentY, rowPaint)
            canvas.drawText(CalculationEngine.formatMeals(bill.totalMeals), 170f, currentY, rowPaint)
            canvas.drawText("৳${String.format("%.1f", bill.mealCost)}", 230f, currentY, rowPaint)
            canvas.drawText("৳${String.format("%.1f", fixedRentPerMember)}", 310f, currentY, rowPaint)
            canvas.drawText("৳${String.format("%.1f", bill.paidAmount)}", 390f, currentY, rowPaint)

            val netTotalCost = bill.mealCost + fixedRentPerMember
            val netDifference = netTotalCost - bill.paidAmount
            val statusText = if (netDifference > 0) "Due: ৳${String.format("%.1f", netDifference)}"
            else "+৳${String.format("%.1f", -netDifference)}"
            canvas.drawText(statusText, 465f, currentY, rowPaint)

            canvas.drawLine(30f, currentY + 6f, 565f, currentY + 6f, linePaint)
        }

        // Signature & Footer
        currentY += 60f
        canvas.drawLine(40f, currentY, 180f, currentY, linePaint)
        canvas.drawText("Mess Manager Signature", 40f, currentY + 15f, textPaint)

        canvas.drawLine(400f, currentY, 540f, currentY, linePaint)
        canvas.drawText("Date & Official Stamp", 400f, currentY + 15f, textPaint)

        val footerDate = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Generated by Meal Counter Mobile App on $footerDate", 30f, 810f, textPaint)

        pdfDocument.finishPage(page)

        return try {
            val file = File(context.cacheDir, "Mess_Statement_${monthStr.replace("-", "_")}.pdf")
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)
            pdfDocument.close()
            outputStream.flush()
            outputStream.close()

            // Launch Share Intent
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$messName Statement ($monthStr)")
                putExtra(Intent.EXTRA_TEXT, "Here is the official monthly mess accounting PDF statement for $messName.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Mess Statement PDF"))
            file
        } catch (e: Exception) {
            Log.e("PdfVoucherService", "Failed to generate PDF: ${e.message}")
            pdfDocument.close()
            null
        }
    }
}
