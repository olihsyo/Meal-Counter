package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Member
import com.example.data.model.Mess

@Composable
fun AppNavigationDrawerContent(
    currentScreen: String,
    mess: Mess?,
    currentMember: Member?,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .width(320.dp)
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Mess Brand & User Header
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = (currentMember?.name?.take(1) ?: "M").uppercase(),
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = currentMember?.name ?: "Rahim Ahmed",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = currentMember?.role?.name ?: "ADMIN",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = mess?.name ?: "Chattogram Bachelor Mess",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Code: ${mess?.inviteCode ?: "CHATG1"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation Items
        DrawerItem(
            label = "Home / Dashboard",
            icon = Icons.Default.Home,
            selected = currentScreen == "home",
            onClick = { onNavigate("home") }
        )
        DrawerItem(
            label = "Meals",
            icon = Icons.Default.Restaurant,
            selected = currentScreen == "meals",
            onClick = { onNavigate("meals") }
        )
        DrawerItem(
            label = "Expenses",
            icon = Icons.Default.ShoppingBag,
            selected = currentScreen == "expenses",
            onClick = { onNavigate("expenses") }
        )
        DrawerItem(
            label = "Members",
            icon = Icons.Default.People,
            selected = currentScreen == "members",
            onClick = { onNavigate("members") }
        )
        DrawerItem(
            label = "Payments",
            icon = Icons.Default.AccountBalanceWallet,
            selected = currentScreen == "payments",
            onClick = { onNavigate("payments") }
        )
        DrawerItem(
            label = "Bills",
            icon = Icons.Default.ReceiptLong,
            selected = currentScreen == "bills",
            onClick = { onNavigate("bills") }
        )
        DrawerItem(
            label = "Reports & Analytics",
            icon = Icons.Default.BarChart,
            selected = currentScreen == "reports",
            onClick = { onNavigate("reports") }
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "OPERATIONS & HUB",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        DrawerItem(
            label = "Mess Operations Hub",
            icon = Icons.Default.Hub,
            selected = currentScreen == "hub",
            onClick = { onNavigate("hub") }
        )
        DrawerItem(
            label = "Mess Pantry & Stock",
            icon = Icons.Default.Inventory,
            selected = currentScreen == "pantry_stock",
            onClick = { onNavigate("pantry_stock") }
        )
        DrawerItem(
            label = "Market Vouchers & Memos",
            icon = Icons.Default.Receipt,
            selected = currentScreen == "market_vouchers",
            onClick = { onNavigate("market_vouchers") }
        )
        DrawerItem(
            label = "Member Wallet & Ledger",
            icon = Icons.Default.AccountBalanceWallet,
            selected = currentScreen == "wallet_ledger",
            onClick = { onNavigate("wallet_ledger") }
        )
        DrawerItem(
            label = "Notices & Polls",
            icon = Icons.Default.Campaign,
            selected = currentScreen == "notice_polls",
            onClick = { onNavigate("notice_polls") }
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "SYSTEM & PREFERENCES",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )

        DrawerItem(
            label = "Notifications",
            icon = Icons.Default.Notifications,
            selected = currentScreen == "notifications",
            onClick = { onNavigate("notifications") }
        )
        DrawerItem(
            label = "Mess Settings",
            icon = Icons.Default.Settings,
            selected = currentScreen == "mess_settings",
            onClick = { onNavigate("mess_settings") }
        )
        DrawerItem(
            label = "Account Settings",
            icon = Icons.Default.ManageAccounts,
            selected = currentScreen == "account_settings",
            onClick = { onNavigate("account_settings") }
        )
        DrawerItem(
            label = "Help & Support",
            icon = Icons.Default.HelpOutline,
            selected = currentScreen == "help",
            onClick = { onNavigate("help") }
        )
        DrawerItem(
            label = "About Meal Counter",
            icon = Icons.Default.Info,
            selected = currentScreen == "about",
            onClick = { onNavigate("about") }
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
        Spacer(modifier = Modifier.height(6.dp))

        DrawerItem(
            label = "Mess Settings",
            icon = Icons.Default.Settings,
            selected = currentScreen == "mess_settings",
            onClick = { onNavigate("mess_settings") }
        )
        DrawerItem(
            label = "Account Settings",
            icon = Icons.Default.ManageAccounts,
            selected = currentScreen == "account_settings",
            onClick = { onNavigate("account_settings") }
        )
        DrawerItem(
            label = "Help & Support",
            icon = Icons.Default.HelpOutline,
            selected = currentScreen == "help",
            onClick = { onNavigate("help") }
        )
        DrawerItem(
            label = "About",
            icon = Icons.Default.Info,
            selected = currentScreen == "about",
            onClick = { onNavigate("about") }
        )

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        DrawerItem(
            label = "Log Out",
            icon = Icons.Default.Logout,
            selected = false,
            onClick = onLogout
        )
    }
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp)
            )
        },
        selected = selected,
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .padding(vertical = 2.dp)
            .testTag("drawer_item_${label.lowercase().replace(" ", "_").replace("/", "_")}")
    )
}
