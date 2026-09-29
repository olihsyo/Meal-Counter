package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.WarningOrange
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessHubScreen(
    viewModel: MainViewModel,
    onOpenDrawer: () -> Unit,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentMess by viewModel.currentMess.collectAsState()
    val pantryItems by viewModel.pantryItems.collectAsState()
    val lowStockCount = pantryItems.count { it.currentStock <= it.minThreshold }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Mess Operations Hub",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "মেস অ্যাক্টিভিটি, স্টক ও অ্যাকাউন্টস সেন্টার",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("hub_drawer_button")) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onNavigate("mess_settings") },
                        modifier = Modifier.testTag("hub_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Mess Settings")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Welcome Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Hub, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentMess?.name ?: "Mess Operations Hub",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "All pantry, vouchers, events & mess tools in one organized hub",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // SECTION 1: PANTRY & GROCERY MANAGEMENT
            item {
                HubSectionHeader(title = "Pantry & Bazaar Management", subtitle = "প্যান্ট্রি স্টক, ভাউচার ও রুটিন")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionCard(
                        title = "Mess Pantry & Stock Inventory",
                        subtitle = if (lowStockCount > 0) "$lowStockCount items need restock alert" else "Track Rice, Oil, Dal & Gas cylinder live",
                        icon = Icons.Default.Inventory,
                        iconColor = EmeraldPrimary,
                        badge = if (lowStockCount > 0) "$lowStockCount Low" else null,
                        badgeColor = if (lowStockCount > 0) MaterialTheme.colorScheme.error else null,
                        onClick = { onNavigate("pantry_stock") }
                    )

                    HubActionCard(
                        title = "Market Vouchers & Cash Memos",
                        subtitle = "Attach shop cash memos, receipts & purchase photos",
                        icon = Icons.Default.Receipt,
                        iconColor = WarningOrange,
                        onClick = { onNavigate("market_vouchers") }
                    )

                    HubActionCard(
                        title = "Bazaar Schedule & Duty",
                        subtitle = "Member bazaar rotation dates and who buys today",
                        icon = Icons.Default.Schedule,
                        iconColor = InfoBlue,
                        onClick = { onNavigate("bazaar_schedule") }
                    )

                    HubActionCard(
                        title = "Shared Shopping List",
                        subtitle = "Collaborative market list with instant check-off",
                        icon = Icons.Default.ShoppingCart,
                        iconColor = EmeraldPrimary,
                        onClick = { onNavigate("shopping_list") }
                    )

                    HubActionCard(
                        title = "Weekly Meal Routine",
                        subtitle = "7-day breakfast, lunch & dinner diet menu",
                        icon = Icons.Default.RestaurantMenu,
                        iconColor = AmberTertiary,
                        onClick = { onNavigate("meal_menu") }
                    )
                }
            }

            // SECTION 2: FINANCES, CLEARANCE & SPECIAL FUNDS
            item {
                HubSectionHeader(title = "Finances & Special Funds", subtitle = "ওয়ালেট, সিকিউরিটি ডিপোজিট ও ইউটিলিটি")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionCard(
                        title = "Member Wallet & Balance Ledger",
                        subtitle = "Individual member passbook, deposits & debit statement",
                        icon = Icons.Default.AccountBalanceWallet,
                        iconColor = EmeraldPrimary,
                        onClick = { onNavigate("wallet_ledger") }
                    )

                    HubActionCard(
                        title = "Security Deposit & Member Clearance",
                        subtitle = "Advance deposit reserve & leaving mess refund calculation",
                        icon = Icons.Default.Shield,
                        iconColor = InfoBlue,
                        onClick = { onNavigate("security_deposit") }
                    )

                    HubActionCard(
                        title = "Utility Bills & Meter Reading",
                        subtitle = "Electricity meter units calculation, WiFi, Gas & Water",
                        icon = Icons.Default.Bolt,
                        iconColor = AmberTertiary,
                        onClick = { onNavigate("utility_bills") }
                    )

                    HubActionCard(
                        title = "Feast & Event Celebration Fund",
                        subtitle = "Grand Friday Feast, Milad, Picnic & Per-Head contributions",
                        icon = Icons.Default.Celebration,
                        iconColor = WarningOrange,
                        onClick = { onNavigate("feast_fund") }
                    )

                    HubActionCard(
                        title = "Emergency & Medical Fund",
                        subtitle = "First aid medicines, plumbing & electrical repairs pool",
                        icon = Icons.Default.MedicalServices,
                        iconColor = MaterialTheme.colorScheme.error,
                        onClick = { onNavigate("emergency_fund") }
                    )

                    HubActionCard(
                        title = "Fixed Rent & Mess Costs",
                        subtitle = "Flat house rent, maid bill, cook salary & dustbin fees",
                        icon = Icons.Default.HomeWork,
                        iconColor = EmeraldPrimary,
                        onClick = { onNavigate("fixed_cost") }
                    )
                }
            }

            // SECTION 3: COMMUNITY & DISCIPLINE
            item {
                HubSectionHeader(title = "Mess Life & Administration", subtitle = "রুম বরাদ্দ, নীতিমালা, খালা হাজিরা ও নোটিশ")
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubActionCard(
                        title = "Room & Member Directory",
                        subtitle = "Room & seat allocation, direct dial phone & blood group",
                        icon = Icons.Default.Hotel,
                        iconColor = InfoBlue,
                        onClick = { onNavigate("member_directory") }
                    )

                    HubActionCard(
                        title = "Mess Rules & Penalty Tracker",
                        subtitle = "Gate closing, meal off deadline & late violation fines",
                        icon = Icons.Default.Gavel,
                        iconColor = WarningOrange,
                        onClick = { onNavigate("rules_penalty") }
                    )

                    HubActionCard(
                        title = "Cook / Maid Attendance",
                        subtitle = "Daily maid presence, leave days & cook salary tracker",
                        icon = Icons.Default.CleaningServices,
                        iconColor = AmberTertiary,
                        onClick = { onNavigate("maid_attendance") }
                    )

                    HubActionCard(
                        title = "Notices & Member Voting Polls",
                        subtitle = "Broadcast urgent mess announcements & decision polls",
                        icon = Icons.Default.Campaign,
                        iconColor = EmeraldPrimary,
                        onClick = { onNavigate("notice_polls") }
                    )
                }
            }

            // SECTION 4: EXPORT & STATEMENTS
            item {
                HubSectionHeader(title = "Data Export & Official Statements", subtitle = "পিডিএফ ও এক্সেল/সিএসভি স্টেটমেন্ট")
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HubExportMiniCard(
                        title = "Export CSV",
                        subtitle = "Full monthly sheet",
                        icon = Icons.Default.TableChart,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.exportMonthlyCsv(context) }
                    )
                    HubExportMiniCard(
                        title = "PDF Voucher",
                        subtitle = "Official statement",
                        icon = Icons.Default.PictureAsPdf,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.generatePdfVoucher(context) }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun HubSectionHeader(title: String, subtitle: String) {
    Column(modifier = Modifier.padding(top = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun HubActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    badge: String? = null,
    badgeColor: Color? = null,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    badge?.let { b ->
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = (badgeColor ?: MaterialTheme.colorScheme.primary).copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = b,
                                color = badgeColor ?: MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun HubExportMiniCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
