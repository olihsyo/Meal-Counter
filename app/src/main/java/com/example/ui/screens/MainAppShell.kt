package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.MealEntry
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AddGuestMealDialog
import com.example.ui.components.AddMealDialog
import com.example.ui.components.AddPaymentDialog
import com.example.ui.components.AppNavigationDrawerContent
import com.example.ui.components.FloatingCapsuleNavBar
import com.example.ui.components.MealOffOnQuickDialog
import com.example.ui.components.QuickActionBottomSheet
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun MainAppShell(
    viewModel: MainViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }

    val currentMess by viewModel.currentMess.collectAsState()
    val currentMember by viewModel.currentMember.collectAsState()
    val members by viewModel.members.collectAsState()
    val feedbackMessage by viewModel.feedbackMessage.collectAsState()

    var currentScreen by remember { mutableStateOf("home") }

    // Dialog & Bottom Sheet States
    val context = LocalContext.current
    var showQuickActionSheet by remember { mutableStateOf(false) }
    var showAddMealDialog by remember { mutableStateOf(false) }
    var editingMealEntry by remember { mutableStateOf<MealEntry?>(null) }
    var showAddExpenseDialog by remember { mutableStateOf(false) }
    var showAddPaymentDialog by remember { mutableStateOf(false) }
    var showMealOffOnDialog by remember { mutableStateOf(false) }
    var showGuestMealDialog by remember { mutableStateOf(false) }

    // Handle feedback message for snackbars
    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    // Android Hardware Back Button Handling
    BackHandler(enabled = currentScreen != "home" || drawerState.isOpen) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            currentScreen = "home"
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerShape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp)
            ) {
                AppNavigationDrawerContent(
                    currentScreen = currentScreen,
                    mess = currentMess,
                    currentMember = currentMember,
                    onNavigate = { destination ->
                        currentScreen = destination
                        coroutineScope.launch { drawerState.close() }
                    },
                    onLogout = {
                        coroutineScope.launch { drawerState.close() }
                        viewModel.authRepo.signOut()
                        onLogout()
                    }
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                val bottomNavDestinations = listOf("home", "meals", "expenses", "bills", "hub")
                if (currentScreen in bottomNavDestinations) {
                    FloatingCapsuleNavBar(
                        currentScreen = currentScreen,
                        onNavigate = { destination -> currentScreen = destination }
                    )
                }
            }
        ) { innerPadding ->
            if (currentScreen != "home") {
                BackHandler {
                    currentScreen = "home"
                }
            }

            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    "home" -> HomeScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        onOpenNotifications = { currentScreen = "notifications" },
                        onViewFullBill = { currentScreen = "bills" },
                        onNavigateToMeals = { currentScreen = "meals" },
                        onOpenQuickAction = { showQuickActionSheet = true },
                        onEditMeal = { meal ->
                            editingMealEntry = meal
                            showAddMealDialog = true
                        },
                        onNavigateToBazaar = { currentScreen = "bazaar_schedule" },
                        onNavigateToShopping = { currentScreen = "shopping_list" },
                        onNavigateToMealMenu = { currentScreen = "meal_menu" },
                        onOpenMealOffOn = { showMealOffOnDialog = true },
                        onOpenGuestMeal = { showGuestMealDialog = true },
                        onDownloadPdf = { viewModel.generatePdfVoucher(context) },
                        onNavigateToPantry = { currentScreen = "pantry_stock" },
                        onNavigateToVouchers = { currentScreen = "market_vouchers" },
                        onNavigateToWallet = { currentScreen = "wallet_ledger" },
                        onNavigateToFeast = { currentScreen = "feast_fund" },
                        onExportCsv = { viewModel.exportMonthlyCsv(context) },
                        onOpenSettings = { currentScreen = "mess_settings" }
                    )
                    "hub" -> MessHubScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        onNavigate = { destination -> currentScreen = destination }
                    )
                    "meals" -> MealsScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        onOpenAddMealDialog = { meal ->
                            editingMealEntry = meal
                            showAddMealDialog = true
                        }
                    )
                    "expenses" -> ExpensesScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        onOpenAddExpense = { showAddExpenseDialog = true }
                    )
                    "members" -> MembersScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "payments" -> PaymentsScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } },
                        onOpenAddPayment = { showAddPaymentDialog = true }
                    )
                    "bills" -> BillsScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "reports" -> ReportsScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "notifications" -> NotificationsScreen(
                        viewModel = viewModel,
                        onBack = { currentScreen = "home" }
                    )
                    "mess_settings", "account_settings", "help", "about" -> SettingsScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "bazaar_schedule" -> BazaarRosterScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "shopping_list" -> ShoppingListScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "meal_menu" -> MealMenuScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "fixed_cost" -> FixedCostScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "maid_attendance" -> MaidAttendanceScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "notice_polls" -> NoticePollScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "pantry_stock" -> PantryStockScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "market_vouchers" -> MarketVouchersScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "security_deposit" -> SecurityDepositScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "feast_fund" -> FeastFundScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "wallet_ledger" -> WalletLedgerScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "member_directory" -> MemberDirectoryScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "rules_penalty" -> RulesPenaltyScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "utility_bills" -> UtilityBillsScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "emergency_fund" -> EmergencyFundScreen(
                        viewModel = viewModel,
                        onOpenDrawer = { coroutineScope.launch { drawerState.open() } }
                    )
                    "create_mess" -> CreateMessScreen(
                        onBack = { currentScreen = "home" },
                        onCreateMess = { name, address, currency, startDay ->
                            viewModel.createMess(name, address, currency, startDay)
                            currentScreen = "home"
                        }
                    )
                    "join_mess" -> JoinMessScreen(
                        onBack = { currentScreen = "home" },
                        onJoinMess = { code ->
                            viewModel.joinMess(code)
                            currentScreen = "home"
                        }
                    )
                }
            }
        }
    }

    // Quick Action Bottom Sheet
    if (showQuickActionSheet) {
        QuickActionBottomSheet(
            onDismiss = { showQuickActionSheet = false },
            onAddMeal = { showAddMealDialog = true },
            onAddExpense = { showAddExpenseDialog = true },
            onAddPayment = { showAddPaymentDialog = true }
        )
    }

    // Add Meal Dialog
    if (showAddMealDialog) {
        AddMealDialog(
            members = members,
            initialMeal = editingMealEntry,
            onDismiss = {
                showAddMealDialog = false
                editingMealEntry = null
            },
            onSave = { meal ->
                viewModel.saveMeal(meal)
                showAddMealDialog = false
                editingMealEntry = null
            }
        )
    }

    // Add Expense Dialog
    if (showAddExpenseDialog) {
        AddExpenseDialog(
            members = members,
            onDismiss = { showAddExpenseDialog = false },
            onSave = { amount, category, item, dateStr, paidBy, method, note ->
                viewModel.addExpense(amount, category, item, dateStr, paidBy, method, note)
                showAddExpenseDialog = false
            }
        )
    }

    // Add Payment Dialog
    if (showAddPaymentDialog) {
        AddPaymentDialog(
            members = members,
            onDismiss = { showAddPaymentDialog = false },
            onSave = { member, amount, dateStr, method, reference ->
                viewModel.recordPayment(member, amount, dateStr, method, reference)
                showAddPaymentDialog = false
            }
        )
    }
}
