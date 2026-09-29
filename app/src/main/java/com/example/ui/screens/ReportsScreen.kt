package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.CalculationEngine
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MemberStatRow
import com.example.ui.theme.DueRed
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentMess by viewModel.currentMess.collectAsState()
    val memberBills by viewModel.memberBills.collectAsState()
    val monthExpenses by viewModel.monthExpenses.collectAsState()
    val monthPayments by viewModel.monthPayments.collectAsState()
    val summary by viewModel.dashboardSummary.collectAsState()
    val currency = currentMess?.currency ?: "৳"

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Monthly", "Meals", "Expenses", "Payments")

    fun shareReport() {
        val sb = StringBuilder()
        sb.append("=== ${currentMess?.name ?: "Mess"} Accounting Report ===\n")
        sb.append("Month: September 2026\n")
        sb.append("Total Meals: ${CalculationEngine.formatMeals(summary.totalMeals)}\n")
        sb.append("Total Expense: ${CalculationEngine.formatAmount(currency, summary.totalExpense)}\n")
        sb.append("Meal Rate: ${CalculationEngine.formatAmount(currency, summary.mealRate)}\n\n")
        sb.append("--- Member Bills ---\n")
        memberBills.forEach { b ->
            val dueOrSurplus = if (b.dueAmount > 0.0) "Due: ${CalculationEngine.formatAmount(currency, b.dueAmount)}"
            else "Surplus: ${CalculationEngine.formatAmount(currency, b.surplusAmount)}"
            sb.append("${b.memberName}: Meals ${CalculationEngine.formatMeals(b.totalMeals)} | Bill ${CalculationEngine.formatAmount(currency, b.mealCost)} | Paid ${CalculationEngine.formatAmount(currency, b.paidAmount)} | $dueOrSurplus\n")
        }
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, sb.toString())
            type = "text/plain"
        }
        context.startActivity(Intent.createChooser(sendIntent, "Share Mess Report"))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mess Reports Center") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.exportMonthlyCsv(context) },
                        modifier = Modifier.testTag("reports_export_csv_button")
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = "Export CSV Report")
                    }
                    IconButton(
                        onClick = { viewModel.generatePdfVoucher(context) },
                        modifier = Modifier.testTag("reports_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Download PDF Statement")
                    }
                    IconButton(
                        onClick = { shareReport() },
                        modifier = Modifier.testTag("reports_share_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Report")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.background
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTabIndex) {
                    0 -> {
                        // Monthly Summary Report
                        item {
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text(
                                        text = "Official Monthly Accounting Report",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    MemberStatRow("Total Mess Expenses:", CalculationEngine.formatAmount(currency, summary.totalExpense))
                                    MemberStatRow("Total Eligible Meals:", CalculationEngine.formatMeals(summary.totalMeals))
                                    MemberStatRow("Calculated Meal Rate:", CalculationEngine.formatAmount(currency, summary.mealRate))
                                    MemberStatRow("Total Deposits Collected:", CalculationEngine.formatAmount(currency, monthPayments.sumOf { it.amount }))
                                    val totalDue = memberBills.sumOf { it.dueAmount }
                                    MemberStatRow("Total Outstanding Due:", CalculationEngine.formatAmount(currency, totalDue), DueRed)
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Member Bill Summaries",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        items(memberBills) { bill ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(bill.memberName, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                                        val status = if (bill.dueAmount > 0.0) "Due: ${CalculationEngine.formatAmount(currency, bill.dueAmount)}"
                                        else "+${CalculationEngine.formatAmount(currency, bill.surplusAmount)}"
                                        Text(status, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = if (bill.dueAmount > 0.0) DueRed else SuccessGreen)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "${CalculationEngine.formatMeals(bill.totalMeals)} meals • Cost ${CalculationEngine.formatAmount(currency, bill.mealCost)} • Paid ${CalculationEngine.formatAmount(currency, bill.paidAmount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // Meals Report
                        items(memberBills) { bill ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(bill.memberName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("Member count share: ${String.format("%.1f", (bill.totalMeals / summary.totalMeals.coerceAtLeast(1.0)) * 100)}%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("${CalculationEngine.formatMeals(bill.totalMeals)} Meals", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    2 -> {
                        // Expense Report
                        items(monthExpenses) { exp ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(exp.itemName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("${exp.category.displayName} • ${exp.dateStr} • Paid by ${exp.paidByName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(CalculationEngine.formatAmount(currency, exp.amount), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }

                    3 -> {
                        // Payment Report
                        items(monthPayments) { pay ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(pay.memberName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("${pay.dateStr} • ${pay.paymentMethod} • ${pay.referenceNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("+${CalculationEngine.formatAmount(currency, pay.amount)}", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = SuccessGreen)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { shareReport() },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("export_reports_button")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Export / Share Full Mess Summary")
                    }
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }
}
