package com.example.service

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import com.example.data.model.BillSummary
import com.example.data.model.Expense
import com.example.data.model.MealEntry
import com.example.data.model.Mess
import com.example.data.model.MessDashboardSummary
import com.example.engine.CalculationEngine
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CsvExportService {

    fun generateAndShareCsvReport(
        context: Context,
        mess: Mess?,
        monthStr: String,
        summary: MessDashboardSummary,
        memberBills: List<BillSummary>,
        meals: List<MealEntry>,
        expenses: List<Expense>
    ): File? {
        val messName = mess?.name ?: "Meal Counter Mess"
        val csvBuilder = StringBuilder()

        // Header
        csvBuilder.append("=== MEAL COUNTER MESS ACCOUNTING REPORT ===\n")
        csvBuilder.append("Mess Name,\"$messName\"\n")
        csvBuilder.append("Month,\"$monthStr\"\n")
        csvBuilder.append("Generated On,\"${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())}\"\n\n")

        // 1. Dashboard Summary
        csvBuilder.append("--- SUMMARY OVERVIEW ---\n")
        csvBuilder.append("Metric,Value\n")
        csvBuilder.append("Total Meals,${CalculationEngine.formatMeals(summary.totalMeals)}\n")
        csvBuilder.append("Total Grocery/Expenses,৳${String.format(Locale.US, "%.2f", summary.totalExpense)}\n")
        csvBuilder.append("Calculated Meal Rate,৳${String.format(Locale.US, "%.2f", summary.mealRate)}\n")
        csvBuilder.append("Total Members,${summary.memberCount}\n\n")

        // 2. Member Bills
        csvBuilder.append("--- MEMBER BILL SUMMARY ---\n")
        csvBuilder.append("Member Name,Role,Total Meals,Meal Rate,Meal Cost,Paid/Deposit,Due Balance,Surplus Balance,Final Status\n")
        for (bill in memberBills) {
            val status = if (bill.dueAmount > 0.01) "DUE: ৳${String.format(Locale.US, "%.2f", bill.dueAmount)}" else "PAID / CLEAR"
            csvBuilder.append("\"${bill.memberName}\",")
                .append("${bill.role.name},")
                .append("${CalculationEngine.formatMeals(bill.totalMeals)},")
                .append("৳${String.format(Locale.US, "%.2f", bill.mealRate)},")
                .append("৳${String.format(Locale.US, "%.2f", bill.mealCost)},")
                .append("৳${String.format(Locale.US, "%.2f", bill.paidAmount)},")
                .append("৳${String.format(Locale.US, "%.2f", bill.dueAmount)},")
                .append("৳${String.format(Locale.US, "%.2f", bill.surplusAmount)},")
                .append("\"$status\"\n")
        }
        csvBuilder.append("\n")

        // 3. Expenses Breakdown
        csvBuilder.append("--- BAZAAR & EXPENSES BREAKDOWN ---\n")
        csvBuilder.append("Date,Item Description,Category,Paid By,Payment Method,Amount,Note\n")
        for (exp in expenses.sortedByDescending { it.dateStr }) {
            csvBuilder.append("\"${exp.dateStr}\",")
                .append("\"${exp.itemName.replace("\"", "\"\"")}\",")
                .append("\"${exp.category.displayName}\",")
                .append("\"${exp.paidByName}\",")
                .append("\"${exp.paymentMethod}\",")
                .append("৳${String.format(Locale.US, "%.2f", exp.amount)},")
                .append("\"${exp.note.replace("\"", "\"\"")}\"\n")
        }
        csvBuilder.append("\n")

        // 4. Daily Meal Records
        csvBuilder.append("--- DAILY MEAL ENTRIES ---\n")
        csvBuilder.append("Date,Member Name,Breakfast,Lunch,Dinner,Daily Total,Note\n")
        for (meal in meals.sortedByDescending { it.dateStr }) {
            csvBuilder.append("\"${meal.dateStr}\",")
                .append("\"${meal.memberName}\",")
                .append("${meal.breakfast},")
                .append("${meal.lunch},")
                .append("${meal.dinner},")
                .append("${meal.total},")
                .append("\"${meal.note.replace("\"", "\"\"")}\"\n")
        }

        return try {
            val file = File(context.cacheDir, "Mess_Report_${monthStr.replace("-", "_")}.csv")
            val outputStream = FileOutputStream(file)
            outputStream.write(csvBuilder.toString().toByteArray(Charsets.UTF_8))
            outputStream.flush()
            outputStream.close()

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$messName Monthly Accounting CSV ($monthStr)")
                putExtra(Intent.EXTRA_TEXT, "Here is the official monthly mess accounting CSV data export for $messName ($monthStr).")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Mess CSV Report"))
            file
        } catch (e: Exception) {
            Log.e("CsvExportService", "Failed to generate CSV: ${e.message}")
            null
        }
    }
}
