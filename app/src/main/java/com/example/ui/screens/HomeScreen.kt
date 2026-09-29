package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MealEntry
import com.example.engine.CalculationEngine
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MyCurrentBillCard
import com.example.ui.components.StatCard
import com.example.ui.components.TodayMealRow
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.WarningOrange
import com.example.ui.viewmodel.MainViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onOpenNotifications: () -> Unit,
    onViewFullBill: () -> Unit,
    onNavigateToMeals: () -> Unit,
    onOpenQuickAction: () -> Unit,
    onEditMeal: (MealEntry) -> Unit,
    onNavigateToBazaar: () -> Unit = {},
    onNavigateToShopping: () -> Unit = {},
    onNavigateToMealMenu: () -> Unit = {},
    onOpenMealOffOn: () -> Unit = {},
    onOpenGuestMeal: () -> Unit = {},
    onDownloadPdf: () -> Unit = {},
    onNavigateToPantry: () -> Unit = {},
    onNavigateToVouchers: () -> Unit = {},
    onNavigateToWallet: () -> Unit = {},
    onNavigateToFeast: () -> Unit = {},
    onExportCsv: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentMess by viewModel.currentMess.collectAsState()
    val currentMember by viewModel.currentMember.collectAsState()
    val summary by viewModel.dashboardSummary.collectAsState()
    val todaysMeals by viewModel.todaysMeals.collectAsState()
    val bazaarSchedule by viewModel.bazaarSchedule.collectAsState()
    val messBudget by viewModel.messBudget.collectAsState()
    val currency = currentMess?.currency ?: "৳"

    val todayStr = remember { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()) }
    val todayBazaarDuty = bazaarSchedule.firstOrNull { it.dateStr == todayStr }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 5..11 -> "Good Morning 👋"
            in 12..16 -> "Good Afternoon 👋"
            else -> "Good Evening 👋"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentMess?.name ?: "Chattogram Bachelor Mess",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("home_hamburger_menu_button")
                    ) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button")
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Mess Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenQuickAction,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("home_fab_quick_action")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Quick Add", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Month Badge Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Accounting: September 2026",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "Active Mess",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Feature 1: Today's Bazaar Duty Ticker
            item {
                Card(
                    onClick = onNavigateToBazaar,
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth().testTag("home_bazaar_duty_ticker")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(EmeraldPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Today's Bazaar Duty:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(todayBazaarDuty?.memberName ?: "No one assigned today", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
                        }
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                            Text("View Duty", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
            }

            // Operations Shortcuts Section - Horizontally scrollable dock for optimal mobile display
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick Actions & Operations",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    androidx.compose.foundation.lazy.LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item { HomeShortcutChip("Meal Off/On", Icons.Default.ToggleOn) { onOpenMealOffOn() } }
                        item { HomeShortcutChip("PDF Voucher", Icons.Default.PictureAsPdf) { onDownloadPdf() } }
                        item { HomeShortcutChip("Export CSV", Icons.Default.TableChart) { onExportCsv() } }
                        item { HomeShortcutChip("Guest Meal", Icons.Default.PersonAdd) { onOpenGuestMeal() } }
                        item { HomeShortcutChip("Diet Routine", Icons.Default.RestaurantMenu) { onNavigateToMealMenu() } }
                        item { HomeShortcutChip("Pantry Stock", Icons.Default.Inventory) { onNavigateToPantry() } }
                        item { HomeShortcutChip("Vouchers", Icons.Default.Receipt) { onNavigateToVouchers() } }
                        item { HomeShortcutChip("Shopping", Icons.Default.ShoppingCart) { onNavigateToShopping() } }
                        item { HomeShortcutChip("My Wallet", Icons.Default.AccountBalance) { onNavigateToWallet() } }
                        item { HomeShortcutChip("Feast Fund", Icons.Default.Celebration) { onNavigateToFeast() } }
                    }
                }
            }

            // PRIMARY 4 STAT CARDS (PRD Section 9)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "Total Meals",
                            value = CalculationEngine.formatMeals(summary.totalMeals),
                            icon = Icons.Default.Fastfood,
                            iconColor = EmeraldPrimary,
                            bgColor = EmeraldPrimary.copy(alpha = 0.12f),
                            modifier = Modifier.weight(1f)
                        )

                        StatCard(
                            title = "Total Expense",
                            value = CalculationEngine.formatAmount(currency, summary.totalExpense),
                            icon = Icons.Default.MonetizationOn,
                            iconColor = WarningOrange,
                            bgColor = WarningOrange.copy(alpha = 0.12f),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            title = "Meal Rate",
                            value = CalculationEngine.formatAmount(currency, summary.mealRate),
                            icon = Icons.Default.ReceiptLong,
                            iconColor = AmberTertiary,
                            bgColor = AmberTertiary.copy(alpha = 0.12f),
                            modifier = Modifier.weight(1f)
                        )

                        StatCard(
                            title = "Mess Members",
                            value = "${summary.memberCount} Active",
                            icon = Icons.Default.Group,
                            iconColor = InfoBlue,
                            bgColor = InfoBlue.copy(alpha = 0.12f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Feature 8: Monthly Budget Progress Card
            item {
                val budget = messBudget.monthlyBudget
                val spent = summary.totalExpense
                val progress = (spent / budget.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                val isNearLimit = progress >= 0.8f
                val isExceeded = spent > budget

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isExceeded) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth().testTag("home_monthly_budget_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Monthly Mess Budget",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val tagText = if (isExceeded) "Budget Exceeded!" else if (isNearLimit) "80%+ Used" else "On Track"
                            val tagColor = if (isExceeded) com.example.ui.theme.DueRed else if (isNearLimit) WarningOrange else com.example.ui.theme.SuccessGreen
                            Surface(shape = RoundedCornerShape(6.dp), color = tagColor.copy(alpha = 0.15f)) {
                                Text(tagText, color = tagColor, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (isExceeded) com.example.ui.theme.DueRed else if (isNearLimit) WarningOrange else EmeraldPrimary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Spent: ${CalculationEngine.formatAmount(currency, spent)}", style = MaterialTheme.typography.bodySmall)
                            Text("Budget: ${CalculationEngine.formatAmount(currency, budget)}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }

            // MY CURRENT BILL CARD (PRD Section 10)
            item {
                MyCurrentBillCard(
                    currency = currency,
                    totalMeals = summary.myMeals,
                    mealRate = summary.mealRate,
                    mealCost = summary.myMealCost,
                    paid = summary.myPaid,
                    due = summary.myDue,
                    surplus = summary.mySurplus,
                    onViewFullBill = onViewFullBill
                )
            }

            // TODAY'S MEALS SECTION (PRD Section 11)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Today's Meals",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Breakfast (B), Lunch (L), Dinner (D)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    TextButton(
                        onClick = onNavigateToMeals,
                        modifier = Modifier.testTag("home_view_all_meals_button")
                    ) {
                        Text("View Matrix")
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (todaysMeals.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Default.Restaurant,
                        title = "No Meals Logged Today",
                        description = "Tap '+' to enter daily meals for mess members.",
                        actionButtonText = "Record Today's Meals",
                        onActionClick = onOpenQuickAction
                    )
                }
            } else {
                items(todaysMeals) { meal ->
                    TodayMealRow(
                        meal = meal,
                        onEditMeal = { onEditMeal(meal) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}

@Composable
fun HomeShortcutChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier.widthIn(min = 86.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
        }
    }
}

