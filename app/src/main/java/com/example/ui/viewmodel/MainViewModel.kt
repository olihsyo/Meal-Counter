package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BillSummary
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.MealEntry
import com.example.data.model.Member
import com.example.data.model.Mess
import com.example.data.model.MessDashboardSummary
import com.example.data.model.NotificationItem
import com.example.data.model.Payment
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.model.BazaarScheduleItem
import com.example.data.model.ShoppingListItem
import com.example.data.model.DayMealMenu
import com.example.data.model.MealToggleRequest
import com.example.data.model.FixedBillItem
import com.example.data.model.GuestMealEntry
import com.example.data.model.MessBudget
import com.example.data.model.MaidProfile
import com.example.data.model.MaidAttendanceRecord
import com.example.data.model.MessNotice
import com.example.data.model.MessPoll
import com.example.data.model.PollOption
import com.example.data.model.PantryStockItem
import com.example.data.model.MarketVoucherMemo
import com.example.data.model.SecurityDepositEntry
import com.example.data.model.FeastEvent
import com.example.data.model.FeastMemberContribution
import com.example.data.model.MemberWalletLedger
import com.example.data.model.MemberRoomDetails
import com.example.data.model.MessRule
import com.example.data.model.PenaltyRecord
import com.example.data.model.UtilityMeterBill
import com.example.data.model.EmergencyFundEntry
import com.example.service.PdfVoucherService
import com.example.service.CsvExportService
import android.content.Context
import com.example.data.repository.AuthRepository
import com.example.data.repository.MessRepository
import com.example.engine.CalculationEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    val authRepo = AuthRepository(application)
    val messRepo = MessRepository(application)

    // Current Active Mess ID
    private val _currentMessId = MutableStateFlow("demo_mess_ctg")
    val currentMessId: StateFlow<String> = _currentMessId.asStateFlow()

    // Current Selected Month (e.g. "2026-09")
    private val _selectedMonth = MutableStateFlow(
        SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(Date())
    )
    val selectedMonth: StateFlow<String> = _selectedMonth.asStateFlow()

    // Feedback message for Snackbars
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    // App Preferences
    private val _language = MutableStateFlow("en") // "en" or "bn"
    val language: StateFlow<String> = _language.asStateFlow()

    private val _themeMode = MutableStateFlow("system") // "system", "light", "dark"
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    // Notifications
    private val _notifications = MutableStateFlow(
        listOf(
            NotificationItem("notif_1", "Meal Reminder", "Please confirm dinner meals before 8:00 PM.", System.currentTimeMillis() - 3600000, false, "REMINDER"),
            NotificationItem("notif_2", "Payment Recorded", "Rahim Ahmed recorded ৳3,000 via bKash.", System.currentTimeMillis() - 86400000, false, "PAYMENT"),
            NotificationItem("notif_3", "New Grocery Added", "Rice & Lentils (৳1,250) added by Rahim.", System.currentTimeMillis() - 86400000 * 2, true, "EXPENSE")
        )
    )
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    // Feature 1: Bazaar Schedule
    private val _bazaarSchedule = MutableStateFlow(
        listOf(
            BazaarScheduleItem("bz_1", "m1", "Rahim Ahmed", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()), false, "Rice, Fish & Spices"),
            BazaarScheduleItem("bz_2", "m2", "Karim Ullah", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() + 86400000L)), false, "Vegetables & Eggs"),
            BazaarScheduleItem("bz_3", "m3", "Hasan Mahmud", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() + 86400000L * 2)), false, "Chicken & Oil"),
            BazaarScheduleItem("bz_4", "m4", "Tariqul Islam", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() + 86400000L * 3)), false, "Lentils & Onions")
        )
    )
    val bazaarSchedule: StateFlow<List<BazaarScheduleItem>> = _bazaarSchedule.asStateFlow()

    // Feature 2: Shared Grocery Shopping List
    private val _shoppingList = MutableStateFlow(
        listOf(
            ShoppingListItem("sh_1", "Miniket Rice (50 kg)", "1 Bag", 4500.0, "Rahim", false),
            ShoppingListItem("sh_2", "Soybean Oil (Teer / Fresh)", "5 Liters", 880.0, "Karim", false),
            ShoppingListItem("sh_3", "Farm Eggs", "2 Crates", 640.0, "Hasan", true),
            ShoppingListItem("sh_4", "Potatoes & Onions", "5 kg each", 420.0, "Tariqul", false),
            ShoppingListItem("sh_5", "Broiler Chicken", "3 kg", 600.0, "Sohel", false)
        )
    )
    val shoppingList: StateFlow<List<ShoppingListItem>> = _shoppingList.asStateFlow()

    // Feature 3: Weekly Meal Menu / Diet Chart
    private val _weeklyMenu = MutableStateFlow(
        listOf(
            DayMealMenu("Saturday", "শনিবার", "Khichuri & Boiled Egg", "Rui Fish Curry, Dal & Rice", "Chicken Curry & Mixed Veg"),
            DayMealMenu("Sunday", "রবিবার", "Paratha & Mixed Sabji", "Beef Bhuna, Salad & Rice", "Egg Curry, Potato Bharta & Dal"),
            DayMealMenu("Monday", "সোমবার", "Roti & Fried Egg", "Katla Fish, Bitter Gourd & Dal", "Pangash Fish / Chicken Bhuna"),
            DayMealMenu("Tuesday", "মঙ্গলবার", "Dim Khichuri", "Chicken Jhol, Spinach & Rice", "Egg Omelette, Dal & Begun Bhaji"),
            DayMealMenu("Wednesday", "বুধবার", "Paratha & Dal Bhaji", "Rui Fish Curry, Rice & Salad", "Beef Curry & Rice"),
            DayMealMenu("Thursday", "বৃহস্পতিবার", "Roti & Halwa / Egg", "Vegetable Rice & Fish Curry", "Special Fried Rice / Kichuri"),
            DayMealMenu("Friday", "শুক্রবার", "Shahi Paratha & Tea", "Chicken Biryani & Borhani", "Light Dinner: Dal, Rice & Egg")
        )
    )
    val weeklyMenu: StateFlow<List<DayMealMenu>> = _weeklyMenu.asStateFlow()

    // Feature 4: Meal Off/On Requests
    private val _mealToggleRequests = MutableStateFlow(
        listOf(
            MealToggleRequest("req_1", "m2", "Karim Ullah", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()), "LUNCH", false),
            MealToggleRequest("req_2", "m3", "Hasan Mahmud", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()), "BREAKFAST", false)
        )
    )
    val mealToggleRequests: StateFlow<List<MealToggleRequest>> = _mealToggleRequests.asStateFlow()

    // Feature 6: Fixed Costs & Room Rent
    private val _fixedBills = MutableStateFlow(
        listOf(
            FixedBillItem("fb_1", "Flat / House Rent", "বাড়ি ভাড়া", 16000.0, "home"),
            FixedBillItem("fb_2", "Electricity & Gas Bill", "বিদ্যুৎ ও গ্যাস বিল", 2500.0, "bolt"),
            FixedBillItem("fb_3", "Broadband High-Speed WiFi", "ইন্টারনেট বিল", 1000.0, "wifi"),
            FixedBillItem("fb_4", "Waste & Security Service", "ময়লা ও দারোয়ান বিল", 500.0, "cleaning_services")
        )
    )
    val fixedBills: StateFlow<List<FixedBillItem>> = _fixedBills.asStateFlow()

    // Feature 7: Guest Meals
    private val _guestMeals = MutableStateFlow(
        listOf(
            GuestMealEntry("gm_1", "m1", "Rahim Ahmed", "Uncle Faruk", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()), 2.0, "Dinner guest"),
            GuestMealEntry("gm_2", "m2", "Karim Ullah", "Friend Tanvir", SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()), 1.0, "Lunch guest")
        )
    )
    val guestMeals: StateFlow<List<GuestMealEntry>> = _guestMeals.asStateFlow()

    // Feature 8: Budget Alert
    private val _messBudget = MutableStateFlow(MessBudget(monthlyBudget = 35000.0, warningThresholdPercent = 80))
    val messBudget: StateFlow<MessBudget> = _messBudget.asStateFlow()

    // Feature 9: Maid / Cook Attendance
    private val _maidProfile = MutableStateFlow(
        MaidProfile(
            name = "Morium Khala",
            monthlySalary = 3500.0,
            attendanceRecords = listOf(
                MaidAttendanceRecord("2026-09-01", "PRESENT"),
                MaidAttendanceRecord("2026-09-02", "PRESENT"),
                MaidAttendanceRecord("2026-09-03", "PRESENT"),
                MaidAttendanceRecord("2026-09-04", "PRESENT"),
                MaidAttendanceRecord("2026-09-05", "ABSENT", "Sick leave"),
                MaidAttendanceRecord("2026-09-06", "PRESENT"),
                MaidAttendanceRecord("2026-09-07", "PRESENT"),
                MaidAttendanceRecord("2026-09-08", "PRESENT"),
                MaidAttendanceRecord("2026-09-09", "HALF_DAY", "Early leave"),
                MaidAttendanceRecord("2026-09-10", "PRESENT")
            )
        )
    )
    val maidProfile: StateFlow<MaidProfile> = _maidProfile.asStateFlow()

    // Feature 10: Notices & Polls
    private val _notices = MutableStateFlow(
        listOf(
            MessNotice("not_1", "Monthly Mess Meeting", "All members are requested to attend the monthly accounting meeting on Friday evening at 8:00 PM.", "2026-09-28", "Rahim (Admin)", true),
            MessNotice("not_2", "Khala Salary Due", "Please submit your monthly contribution before the 5th of next month to pay the cook on time.", "2026-09-25", "Rahim (Admin)", false)
        )
    )
    val notices: StateFlow<List<MessNotice>> = _notices.asStateFlow()

    private val _polls = MutableStateFlow(
        listOf(
            MessPoll(
                id = "poll_1",
                question = "What should be our Friday Special Feast Menu?",
                options = listOf(
                    PollOption(1, "Chicken Biryani with Borhani", 5),
                    PollOption(2, "Khichuri with Beef Bhuna", 3),
                    PollOption(3, "Polao with Roast & Borhani", 1)
                ),
                userVotedOptionId = 1,
                dateStr = "2026-09-29"
            ),
            MessPoll(
                id = "poll_2",
                question = "Should we upgrade WiFi package to 100 Mbps?",
                options = listOf(
                    PollOption(1, "Yes (Extra ৳50 per member)", 6),
                    PollOption(2, "No, current speed is fine", 2)
                ),
                userVotedOptionId = null,
                dateStr = "2026-09-27"
            )
        )
    )
    val polls: StateFlow<List<MessPoll>> = _polls.asStateFlow()

    // NEW FEATURE 1: Pantry & Stock Inventory
    private val _pantryItems = MutableStateFlow(
        listOf(
            PantryStockItem("p1", "Miniket Rice (চাল)", "মিনিকেট চাল", "Grain", 32.5, "kg", 10.0, "2026-09-28", "Rahim"),
            PantryStockItem("p2", "Soybean Oil (তীর তেল)", "সয়াবিন তেল", "Oil", 7.5, "Litre", 3.0, "2026-09-27", "Karim"),
            PantryStockItem("p3", "Masoor Lentils (মসুর ডাল)", "মসুর ডাল", "Grain", 5.0, "kg", 2.0, "2026-09-26", "Hasan"),
            PantryStockItem("p4", "Potatoes (আলু)", "দেশি গোল আলু", "Vegetable", 14.0, "kg", 4.0, "2026-09-28", "Rahim"),
            PantryStockItem("p5", "Onions (পেঁয়াজ)", "দেশি পেঁয়াজ", "Vegetable", 6.5, "kg", 2.5, "2026-09-28", "Rahim"),
            PantryStockItem("p6", "LP Gas Cylinder (ওমেরা)", "গ্যাস সিলিন্ডার", "Fuel", 1.0, "Cylinder", 1.0, "2026-09-20", "Manager"),
            PantryStockItem("p7", "Table Salt (লবণ)", "আয়োডিনযুক্ত লবণ", "Spice", 3.0, "kg", 1.0, "2026-09-15", "Rahim"),
            PantryStockItem("p8", "Mixed Spices & Garlic (মসলা)", "হলুদ, মরিচ ও রসুন", "Spice", 1.8, "kg", 0.8, "2026-09-24", "Karim")
        )
    )
    val pantryItems: StateFlow<List<PantryStockItem>> = _pantryItems.asStateFlow()

    // NEW FEATURE 2: Market Voucher & Memo Attachment
    private val _marketVouchers = MutableStateFlow(
        listOf(
            MarketVoucherMemo("v1", "exp_1", "Karwan Bazar Wholesale", 1850.0, "2026-09-28", "50kg Rice sack memo #421", null, true, "Verified cash receipt"),
            MarketVoucherMemo("v2", "exp_2", "Fresh Meat & Poultry Hub", 1450.0, "2026-09-27", "4kg Beef & 2 Broiler Chicken", null, true, "Cash memo signed by shopkeeper"),
            MarketVoucherMemo("v3", "exp_3", "Kazir Dewri Grocery", 880.0, "2026-09-26", "Teer 5L Soybean Oil & Dal", null, true, "Printed pos invoice")
        )
    )
    val marketVouchers: StateFlow<List<MarketVoucherMemo>> = _marketVouchers.asStateFlow()

    // NEW FEATURE 3: Security Deposit & Member Clearance
    private val _securityDeposits = MutableStateFlow(
        listOf(
            SecurityDepositEntry("sd1", "m1", "Rahim Ahmed", "101", "Bed A", 5000.0, "2026-01-01", "bKash", "ACTIVE", 0.0, 5000.0),
            SecurityDepositEntry("sd2", "m2", "Karim Ullah", "101", "Bed B", 5000.0, "2026-01-10", "Nagad", "ACTIVE", 0.0, 5000.0),
            SecurityDepositEntry("sd3", "m3", "Hasan Mahmud", "102", "Bed A", 5000.0, "2026-02-01", "Bank Transfer", "ACTIVE", 0.0, 5000.0),
            SecurityDepositEntry("sd4", "m4", "Tariqul Islam", "102", "Bed B", 5000.0, "2026-03-01", "Cash", "ACTIVE", 0.0, 5000.0),
            SecurityDepositEntry("sd5", "m5", "Sohel Rana", "103", "Single Bed", 4000.0, "2026-04-15", "bKash", "CLEARANCE_PENDING", 450.0, 3550.0)
        )
    )
    val securityDeposits: StateFlow<List<SecurityDepositEntry>> = _securityDeposits.asStateFlow()

    // NEW FEATURE 4: Feast & Special Dinner Fund Event
    private val _feastEvents = MutableStateFlow(
        listOf(
            FeastEvent(
                id = "fst_1",
                title = "Monthly Grand Friday Feast",
                dateStr = "2026-10-03",
                description = "Mutton Kacchi Biryani, Borhani, Chicken Roast & Firni",
                perHeadContribution = 350.0,
                totalCollected = 1400.0,
                totalExpense = 1350.0,
                menuItems = listOf("Kacchi Biryani", "Chicken Roast", "Shahi Borhani", "Egg Jali Kebab", "Firni Dessert"),
                contributions = listOf(
                    FeastMemberContribution("m1", "Rahim Ahmed", 350.0, true),
                    FeastMemberContribution("m2", "Karim Ullah", 350.0, true),
                    FeastMemberContribution("m3", "Hasan Mahmud", 350.0, true),
                    FeastMemberContribution("m4", "Tariqul Islam", 350.0, true),
                    FeastMemberContribution("m5", "Sohel Rana", 350.0, false)
                ),
                isCompleted = false
            )
        )
    )
    val feastEvents: StateFlow<List<FeastEvent>> = _feastEvents.asStateFlow()

    // NEW FEATURE 6: Member Wallet & Balance Ledger
    private val _walletLedger = MutableStateFlow(
        listOf(
            MemberWalletLedger("wl_1", "m1", "Rahim Ahmed", "2026-09-01", "DEPOSIT", 3000.0, 3000.0, "Monthly advance deposit"),
            MemberWalletLedger("wl_2", "m1", "Rahim Ahmed", "2026-09-15", "DEPOSIT", 2000.0, 5000.0, "Mid-month top up"),
            MemberWalletLedger("wl_3", "m2", "Karim Ullah", "2026-09-02", "DEPOSIT", 3500.0, 3500.0, "Monthly advance deposit via bKash"),
            MemberWalletLedger("wl_4", "m3", "Hasan Mahmud", "2026-09-03", "DEPOSIT", 3000.0, 3000.0, "Monthly advance deposit via Cash"),
            MemberWalletLedger("wl_5", "m4", "Tariqul Islam", "2026-09-02", "DEPOSIT", 2500.0, 2500.0, "Monthly advance deposit")
        )
    )
    val walletLedger: StateFlow<List<MemberWalletLedger>> = _walletLedger.asStateFlow()

    // NEW FEATURE 7: Room & Bed Allocation / Member Directory
    private val _roomAllocations = MutableStateFlow(
        listOf(
            MemberRoomDetails("m1", "Rahim Ahmed", "Room 101", "Bed A (Window)", "Master Single", "01711-223344", "01811-998877 (Father)", "B+", "Feni"),
            MemberRoomDetails("m2", "Karim Ullah", "Room 101", "Bed B (Door)", "Single Bed", "01822-334455", "01922-887766 (Brother)", "O+", "Cumilla"),
            MemberRoomDetails("m3", "Hasan Mahmud", "Room 102", "Bed A (Balcony)", "Single Bed", "01933-445566", "01733-776655 (Uncle)", "A+", "Noakhali"),
            MemberRoomDetails("m4", "Tariqul Islam", "Room 102", "Bed B", "Single Bed", "01644-556677", "01544-665544 (Father)", "AB+", "Sylhet"),
            MemberRoomDetails("m5", "Sohel Rana", "Room 103", "Seat 1 (Corner)", "Attached Bath Bed", "01555-667788", "01355-554433 (Brother)", "O+", "Dhaka")
        )
    )
    val roomAllocations: StateFlow<List<MemberRoomDetails>> = _roomAllocations.asStateFlow()

    // NEW FEATURE 8: Mess Rules & Penalty Tracker
    private val _messRules = MutableStateFlow(
        listOf(
            MessRule("r1", "Meal Off Deadline (রাতের খাবার অফ)", "রাত ৮টার মধ্যে মিল অফ করতে হবে", "Meal cancellation must be submitted in app before 8:00 PM for dinner and 10:00 PM for next day lunch.", 50.0, "Meal Timing"),
            MessRule("r2", "Guest Meal Intimation (গেস্ট মিল নোটিশ)", "কমপক্ষে ৪ ঘণ্টা আগে জানাতে হবে", "Inform manager min 4 hours prior so cook can purchase extra ingredients.", 50.0, "Meal Timing"),
            MessRule("r3", "Mess Gate Closing (গেট বন্ধের সময়)", "রাত ১১:৩০ মিনিটে মেইন গেট বন্ধ", "All members must enter before 11:30 PM for building security.", 100.0, "Security"),
            MessRule("r4", "Kitchen & Dining Cleanliness (ডাইনিং পরিচ্ছন্নতা)", "খাবার পর প্লেট ধোয়া ও টেবিল পরিষ্কার", "Clean your dishes and keep the dining table tidy after eating.", 30.0, "Cleanliness"),
            MessRule("r5", "Monthly Bill Clearance (মাসিক বিল পরিশোধ)", "প্রতি মাসের ৭ তারিখের মধ্যে পরিশোধ", "Clear previous month's final bill within the 7th of current month.", 100.0, "Discipline")
        )
    )
    val messRules: StateFlow<List<MessRule>> = _messRules.asStateFlow()

    private val _penalties = MutableStateFlow(
        listOf(
            PenaltyRecord("pen_1", "m2", "Karim Ullah", "Late Meal Cancellation", 50.0, "2026-09-24", "Turned off meal after 9:30 PM", true),
            PenaltyRecord("pen_2", "m4", "Tariqul Islam", "Kitchen Cleanliness", 30.0, "2026-09-27", "Left dirty utensils in sink", false)
        )
    )
    val penalties: StateFlow<List<PenaltyRecord>> = _penalties.asStateFlow()

    // NEW FEATURE 9: Utility Bill Breakdown & Meter Reading
    private val _utilityMeterBills = MutableStateFlow(
        listOf(
            UtilityMeterBill("ub_1", "Electricity (বিদ্যুৎ)", "ডেসকো/বিপিডিপি বিদ্যুৎ বিল", 2480.0, 2795.0, 315.0, 8.50, 2677.5, "2026-09", "2026-10-10", false),
            UtilityMeterBill("ub_2", "Broadband WiFi (ইন্টারনেট)", "১০০ এমবিপিএস অপটিকাল ফাইবার", 0.0, 0.0, 0.0, 0.0, 1000.0, "2026-09", "2026-10-05", true),
            UtilityMeterBill("ub_3", "LP Gas Cylinder (সিলিন্ডার)", "১২ কেজি ওমেরা এলপি গ্যাস", 0.0, 0.0, 0.0, 0.0, 1450.0, "2026-09", "2026-09-20", true),
            UtilityMeterBill("ub_4", "WASA Water (পানি বিল)", "সিটি করপোরেশন পানি বিল", 0.0, 0.0, 0.0, 0.0, 600.0, "2026-09", "2026-10-12", false),
            UtilityMeterBill("ub_5", "Waste Management (ময়লা বিল)", "ওয়ার্ড বর্জ্য ব্যবস্থাপনা বিল", 0.0, 0.0, 0.0, 0.0, 300.0, "2026-09", "2026-10-05", true)
        )
    )
    val utilityMeterBills: StateFlow<List<UtilityMeterBill>> = _utilityMeterBills.asStateFlow()

    // NEW FEATURE 10: Emergency & Medical Fund
    private val _emergencyFundEntries = MutableStateFlow(
        listOf(
            EmergencyFundEntry("em_1", "2026-09-01", "CONTRIBUTION", 2500.0, "Monthly Initial Mess Emergency Pool", "Rahim", "৳500 from each member"),
            EmergencyFundEntry("em_2", "2026-09-12", "SPEND", 350.0, "First Aid Box Medicines & Savlon", "Karim", "Paracetamol, Savlon, Bandages & ORSaline"),
            EmergencyFundEntry("em_3", "2026-09-18", "SPEND", 420.0, "Main Switch Fuse & Bathroom Pipe Repair", "Rahim", "Plumber & electrical spares"),
            EmergencyFundEntry("em_4", "2026-09-25", "CONTRIBUTION", 1000.0, "Guest Extra Contribution Surplus", "Rahim", "Surplus from guest stay added to emergency pool")
        )
    )
    val emergencyFundEntries: StateFlow<List<EmergencyFundEntry>> = _emergencyFundEntries.asStateFlow()

    // Reactive streams based on currentMessId
    val currentMess: StateFlow<Mess?> = _currentMessId.flatMapLatest { messId ->
        if (messId.isEmpty()) flowOf(null) else messRepo.getMess(messId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val members: StateFlow<List<Member>> = _currentMessId.flatMapLatest { messId ->
        if (messId.isEmpty()) flowOf(emptyList()) else messRepo.getMembers(messId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val meals: StateFlow<List<MealEntry>> = _currentMessId.flatMapLatest { messId ->
        if (messId.isEmpty()) flowOf(emptyList()) else messRepo.getMeals(messId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenses: StateFlow<List<Expense>> = _currentMessId.flatMapLatest { messId ->
        if (messId.isEmpty()) flowOf(emptyList()) else messRepo.getExpenses(messId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<Payment>> = _currentMessId.flatMapLatest { messId ->
        if (messId.isEmpty()) flowOf(emptyList()) else messRepo.getPayments(messId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered by selected month
    val monthMeals: StateFlow<List<MealEntry>> = combine(meals, selectedMonth) { allMeals, month ->
        allMeals.filter { it.dateStr.startsWith(month) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthExpenses: StateFlow<List<Expense>> = combine(expenses, selectedMonth) { allExpenses, month ->
        allExpenses.filter { it.dateStr.startsWith(month) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monthPayments: StateFlow<List<Payment>> = combine(payments, selectedMonth) { allPayments, month ->
        allPayments.filter { it.dateStr.startsWith(month) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active User as Member
    val currentMember: StateFlow<Member?> = combine(authRepo.currentUser, members) { user, memberList ->
        if (user == null) {
            memberList.firstOrNull { it.role == UserRole.ADMIN } ?: memberList.firstOrNull()
        } else {
            memberList.firstOrNull { it.userId == user.id } ?: memberList.firstOrNull { it.email == user.email } ?: memberList.firstOrNull()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Today's Meals
    val todaysMeals: StateFlow<List<MealEntry>> = meals.map { list ->
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        list.filter { it.dateStr == todayStr }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Top-Level Dashboard Summary
    val dashboardSummary: StateFlow<MessDashboardSummary> = combine(
        currentMember,
        members,
        monthMeals,
        monthExpenses,
        monthPayments
    ) { curMember, memList, mMeals, mExp, mPay ->
        CalculationEngine.computeDashboardSummary(
            currentMemberId = curMember?.id,
            members = memList,
            meals = mMeals,
            expenses = mExp,
            payments = mPay
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MessDashboardSummary())

    // All Member Bills
    val memberBills: StateFlow<List<BillSummary>> = combine(
        members,
        monthMeals,
        monthExpenses,
        monthPayments
    ) { memList, mMeals, mExp, mPay ->
        CalculationEngine.generateAllMemberBills(
            members = memList,
            meals = mMeals,
            expenses = mExp,
            payments = mPay
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            messRepo.populateDemoDataIfEmpty()
        }
    }

    fun selectMess(messId: String) {
        _currentMessId.value = messId
    }

    fun setSelectedMonth(monthStr: String) {
        _selectedMonth.value = monthStr
    }

    fun setLanguage(lang: String) {
        _language.value = lang
    }

    fun setThemeMode(mode: String) {
        _themeMode.value = mode
    }

    fun showFeedback(msg: String) {
        _feedbackMessage.value = msg
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun createMess(name: String, address: String, currency: String, monthStartDay: Int) {
        viewModelScope.launch {
            val user = authRepo.currentUser.value ?: User(id = "user_${System.currentTimeMillis()}", name = "Mess Admin")
            val mess = messRepo.createMess(
                name = name,
                address = address,
                currency = currency.ifBlank { "৳" },
                monthStartDate = monthStartDay,
                creator = user
            )
            _currentMessId.value = mess.id
            showFeedback("✓ Mess created successfully")
        }
    }

    fun joinMess(inviteCode: String) {
        viewModelScope.launch {
            // Check invite code
            val code = inviteCode.trim().uppercase(Locale.getDefault())
            if (code == "CHATG1" || code.startsWith("MC")) {
                _currentMessId.value = "demo_mess_ctg"
                showFeedback("✓ Joined mess successfully")
            } else {
                showFeedback("Invalid or expired invite code")
            }
        }
    }

    fun saveMeal(meal: MealEntry) {
        viewModelScope.launch {
            messRepo.saveMealEntry(meal)
            showFeedback("✓ Meal updated")
        }
    }

    fun saveBatchMeals(meals: List<MealEntry>) {
        viewModelScope.launch {
            messRepo.saveBatchMeals(meals)
            showFeedback("✓ Daily meals saved successfully")
        }
    }

    fun addExpense(
        amount: Double,
        category: ExpenseCategory,
        itemName: String,
        dateStr: String,
        paidByMember: Member?,
        paymentMethod: String,
        note: String
    ) {
        viewModelScope.launch {
            val expense = Expense(
                id = "exp_${System.currentTimeMillis()}",
                messId = _currentMessId.value,
                amount = amount,
                category = category,
                itemName = itemName,
                dateStr = dateStr,
                paidByMemberId = paidByMember?.id ?: "",
                paidByName = paidByMember?.name ?: "Unknown",
                paymentMethod = paymentMethod,
                note = note
            )
            messRepo.addExpense(expense)
            showFeedback("✓ Expense added successfully")
        }
    }

    fun recordPayment(
        member: Member,
        amount: Double,
        dateStr: String,
        method: String,
        reference: String
    ) {
        viewModelScope.launch {
            val payment = Payment(
                id = "pay_${System.currentTimeMillis()}",
                messId = _currentMessId.value,
                memberId = member.id,
                memberName = member.name,
                amount = amount,
                dateStr = dateStr,
                paymentMethod = method,
                referenceNote = reference
            )
            messRepo.recordPayment(payment)
            showFeedback("✓ Payment recorded successfully")
        }
    }

    fun addMember(name: String, email: String, phone: String, role: UserRole) {
        viewModelScope.launch {
            val member = Member(
                id = "mem_${System.currentTimeMillis()}",
                messId = _currentMessId.value,
                userId = "user_${System.currentTimeMillis()}",
                name = name,
                email = email,
                phone = phone,
                role = role,
                isActive = true,
                joinedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            )
            messRepo.addMember(member)
            showFeedback("✓ Member added successfully")
        }
    }

    fun closeCurrentMonth() {
        viewModelScope.launch {
            messRepo.closeMonth(_currentMessId.value)
            showFeedback("✓ Month closed and archived successfully")
        }
    }

    // Feature 1: Bazaar Actions
    fun toggleBazaarDutyCompleted(id: String) {
        val updated = _bazaarSchedule.value.map { item ->
            if (item.id == id) item.copy(isCompleted = !item.isCompleted) else item
        }
        _bazaarSchedule.value = updated
        showFeedback("✓ Bazaar status updated")
    }

    fun addBazaarDuty(member: Member, dateStr: String, note: String) {
        val newItem = BazaarScheduleItem(
            id = "bz_${System.currentTimeMillis()}",
            memberId = member.id,
            memberName = member.name,
            dateStr = dateStr,
            isCompleted = false,
            note = note
        )
        _bazaarSchedule.value = _bazaarSchedule.value + newItem
        showFeedback("✓ Added to bazaar schedule")
    }

    // Feature 2: Shopping List Actions
    fun addShoppingItem(name: String, quantity: String, estPrice: Double, category: ExpenseCategory) {
        val user = currentMember.value?.name ?: "Member"
        val newItem = ShoppingListItem(
            id = "sh_${System.currentTimeMillis()}",
            itemName = name,
            quantity = quantity,
            estimatedPrice = estPrice,
            addedByName = user,
            isBought = false,
            category = category
        )
        _shoppingList.value = _shoppingList.value + newItem
        showFeedback("✓ Added to shopping list")
    }

    fun toggleShoppingItemBought(id: String) {
        val updated = _shoppingList.value.map { item ->
            if (item.id == id) item.copy(isBought = !item.isBought) else item
        }
        _shoppingList.value = updated
    }

    fun convertShoppingItemToExpense(item: ShoppingListItem, actualAmount: Double, paidBy: Member?, method: String) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        addExpense(
            amount = actualAmount,
            category = item.category,
            itemName = "${item.itemName} (${item.quantity})",
            dateStr = todayStr,
            paidByMember = paidBy,
            paymentMethod = method,
            note = "Bought from Shopping List"
        )
        _shoppingList.value = _shoppingList.value.filter { it.id != item.id }
        showFeedback("✓ Converted item to Mess Expense")
    }

    // Feature 3: Weekly Menu Action
    fun updateDayMenu(dayName: String, breakfast: String, lunch: String, dinner: String) {
        val updated = _weeklyMenu.value.map { day ->
            if (day.dayName == dayName) day.copy(breakfast = breakfast, lunch = lunch, dinner = dinner)
            else day
        }
        _weeklyMenu.value = updated
        showFeedback("✓ Meal menu updated")
    }

    // Feature 4: Meal Toggle Request Action
    fun submitMealToggleRequest(mealType: String, isEating: Boolean, dateStr: String) {
        val member = currentMember.value ?: return
        val newReq = MealToggleRequest(
            id = "req_${System.currentTimeMillis()}",
            memberId = member.id,
            memberName = member.name,
            dateStr = dateStr,
            mealType = mealType,
            isEating = isEating
        )
        _mealToggleRequests.value = listOf(newReq) + _mealToggleRequests.value

        // Also adjust the meal record for this member on this date if eating is turned off!
        val existingMeal = meals.value.firstOrNull { it.memberId == member.id && it.dateStr == dateStr }
        val updatedMeal = if (existingMeal != null) {
            when (mealType.uppercase()) {
                "BREAKFAST" -> existingMeal.copy(breakfast = if (isEating) 0.5 else 0.0)
                "LUNCH" -> existingMeal.copy(lunch = if (isEating) 1.0 else 0.0)
                "DINNER" -> existingMeal.copy(dinner = if (isEating) 1.0 else 0.0)
                else -> existingMeal
            }
        } else {
            MealEntry(
                messId = _currentMessId.value,
                memberId = member.id,
                memberName = member.name,
                dateStr = dateStr,
                breakfast = if (mealType.equals("BREAKFAST", true) && !isEating) 0.0 else 0.5,
                lunch = if (mealType.equals("LUNCH", true) && !isEating) 0.0 else 1.0,
                dinner = if (mealType.equals("DINNER", true) && !isEating) 0.0 else 1.0
            )
        }
        saveMeal(updatedMeal)
        val statusText = if (isEating) "ON (Enabled)" else "OFF (Cancelled)"
        showFeedback("✓ $mealType set to $statusText for $dateStr")
    }

    // Feature 5: Native PDF Voucher Generation
    fun generatePdfVoucher(context: Context) {
        val fixedTotal = fixedBills.value.sumOf { it.totalAmount }
        val memberCount = members.value.size.coerceAtLeast(1)
        val fixedPerMember = fixedTotal / memberCount

        PdfVoucherService.generateAndSharePdfVoucher(
            context = context,
            mess = currentMess.value,
            monthStr = selectedMonth.value,
            summary = dashboardSummary.value,
            memberBills = memberBills.value,
            fixedRentPerMember = fixedPerMember
        )
    }

    // Feature 6: Fixed Bills & Rent Actions
    fun addFixedBill(title: String, titleBn: String, amount: Double) {
        val newBill = FixedBillItem(
            id = "fb_${System.currentTimeMillis()}",
            title = title,
            titleBn = titleBn,
            totalAmount = amount
        )
        _fixedBills.value = _fixedBills.value + newBill
        showFeedback("✓ Added fixed cost item")
    }

    // Feature 7: Guest Meals Action
    fun addGuestMeal(guestName: String, hostMember: Member, dateStr: String, count: Double, note: String) {
        val entry = GuestMealEntry(
            id = "gm_${System.currentTimeMillis()}",
            hostMemberId = hostMember.id,
            hostMemberName = hostMember.name,
            guestName = guestName,
            dateStr = dateStr,
            guestMealsCount = count,
            note = note
        )
        _guestMeals.value = listOf(entry) + _guestMeals.value

        // Add to host member's meals count automatically!
        val existing = meals.value.firstOrNull { it.memberId == hostMember.id && it.dateStr == dateStr }
        val updated = if (existing != null) {
            existing.copy(dinner = existing.dinner + count, total = existing.total + count, note = "Includes guest: $guestName")
        } else {
            MealEntry(
                messId = _currentMessId.value,
                memberId = hostMember.id,
                memberName = hostMember.name,
                dateStr = dateStr,
                lunch = 0.0,
                dinner = count,
                total = count,
                note = "Guest meal: $guestName"
            )
        }
        saveMeal(updated)
        showFeedback("✓ Guest meal (+${CalculationEngine.formatMeals(count)}) added to ${hostMember.name}'s account")
    }

    // Feature 8: Budget Action
    fun updateMonthlyBudget(newBudget: Double) {
        _messBudget.value = _messBudget.value.copy(monthlyBudget = newBudget)
        showFeedback("✓ Monthly budget set to ৳${String.format("%.0f", newBudget)}")
    }

    // Feature 9: Maid Attendance Action
    fun logMaidAttendance(dateStr: String, status: String, note: String) {
        val currentRecords = _maidProfile.value.attendanceRecords.toMutableList()
        currentRecords.removeAll { it.dateStr == dateStr }
        currentRecords.add(MaidAttendanceRecord(dateStr, status, note))
        _maidProfile.value = _maidProfile.value.copy(attendanceRecords = currentRecords)
        showFeedback("✓ Cook attendance recorded ($status)")
    }

    // Feature 10: Notices & Polls Actions
    fun postNotice(title: String, content: String, isImportant: Boolean) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val user = currentMember.value?.name ?: "Admin"
        val notice = MessNotice(
            id = "not_${System.currentTimeMillis()}",
            title = title,
            content = content,
            dateStr = todayStr,
            postedBy = user,
            isImportant = isImportant
        )
        _notices.value = listOf(notice) + _notices.value
        showFeedback("✓ Notice posted to Mess Board")
    }

    fun votePoll(pollId: String, optionId: Int) {
        val updated = _polls.value.map { poll ->
            if (poll.id == pollId) {
                val updatedOptions = poll.options.map { opt ->
                    if (opt.id == optionId) opt.copy(voteCount = opt.voteCount + 1)
                    else if (poll.userVotedOptionId == opt.id) opt.copy(voteCount = (opt.voteCount - 1).coerceAtLeast(0))
                    else opt
                }
                poll.copy(options = updatedOptions, userVotedOptionId = optionId)
            } else poll
        }
        _polls.value = updated
        showFeedback("✓ Your vote has been recorded")
    }

    // ==========================================
    // 10 NEW MESS ENHANCEMENT ACTION HANDLERS
    // ==========================================

    // 1. Pantry & Stock Inventory Actions
    fun addPantryItem(name: String, nameBn: String, category: String, initialStock: Double, unit: String, minThreshold: Double) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val user = currentMember.value?.name ?: "Manager"
        val item = PantryStockItem(
            id = "p_${System.currentTimeMillis()}",
            name = name,
            nameBn = nameBn,
            category = category,
            currentStock = initialStock,
            unit = unit,
            minThreshold = minThreshold,
            lastUpdatedDate = todayStr,
            lastUpdatedBy = user
        )
        _pantryItems.value = _pantryItems.value + item
        showFeedback("✓ Added $name to Mess Pantry")
    }

    fun updatePantryStock(itemId: String, changeAmount: Double, isAdding: Boolean) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val user = currentMember.value?.name ?: "Manager"
        val updated = _pantryItems.value.map { item ->
            if (item.id == itemId) {
                val newStock = if (isAdding) item.currentStock + changeAmount else (item.currentStock - changeAmount).coerceAtLeast(0.0)
                item.copy(currentStock = newStock, lastUpdatedDate = todayStr, lastUpdatedBy = user)
            } else item
        }
        _pantryItems.value = updated
        val actionText = if (isAdding) "Restocked +$changeAmount" else "Consumed -$changeAmount"
        showFeedback("✓ Stock updated ($actionText)")
    }

    fun deletePantryItem(itemId: String) {
        _pantryItems.value = _pantryItems.value.filter { it.id != itemId }
        showFeedback("✓ Pantry item removed")
    }

    // 2. Market Voucher & Memo Attachment Actions
    fun addMarketVoucher(shopName: String, amount: Double, dateStr: String, itemSummary: String, photoUri: String?, note: String) {
        val voucher = MarketVoucherMemo(
            id = "v_${System.currentTimeMillis()}",
            expenseId = "exp_${System.currentTimeMillis()}",
            shopName = shopName,
            amount = amount,
            dateStr = dateStr,
            itemSummary = itemSummary,
            photoUri = photoUri,
            verifiedByAdmin = true,
            memoNote = note
        )
        _marketVouchers.value = listOf(voucher) + _marketVouchers.value
        showFeedback("✓ Market cash voucher attached")
    }

    fun verifyMarketVoucher(voucherId: String) {
        _marketVouchers.value = _marketVouchers.value.map {
            if (it.id == voucherId) it.copy(verifiedByAdmin = !it.verifiedByAdmin) else it
        }
        showFeedback("✓ Voucher verification status updated")
    }

    // 3. Security Deposit & Member Clearance Actions
    fun addOrUpdateSecurityDeposit(memberId: String, memberName: String, roomNo: String, seatNo: String, amount: Double, method: String) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val existing = _securityDeposits.value.firstOrNull { it.memberId == memberId }
        val updatedList = if (existing != null) {
            _securityDeposits.value.map {
                if (it.memberId == memberId) it.copy(roomNo = roomNo, seatNo = seatNo, depositAmount = amount, refundableAmount = amount - it.pendingBillDeduction) else it
            }
        } else {
            _securityDeposits.value + SecurityDepositEntry(
                id = "sd_${System.currentTimeMillis()}",
                memberId = memberId,
                memberName = memberName,
                roomNo = roomNo,
                seatNo = seatNo,
                depositAmount = amount,
                depositDate = todayStr,
                paymentMethod = method,
                status = "ACTIVE",
                pendingBillDeduction = 0.0,
                refundableAmount = amount
            )
        }
        _securityDeposits.value = updatedList
        showFeedback("✓ Security deposit recorded for $memberName")
    }

    fun settleMemberClearance(memberId: String, billDeduction: Double) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        _securityDeposits.value = _securityDeposits.value.map {
            if (it.memberId == memberId) {
                val refundable = (it.depositAmount - billDeduction).coerceAtLeast(0.0)
                it.copy(
                    status = "SETTLED_REFUNDED",
                    pendingBillDeduction = billDeduction,
                    refundableAmount = refundable,
                    clearanceDate = todayStr
                )
            } else it
        }
        showFeedback("✓ Member clearance settled & balance refunded")
    }

    // 4. Feast & Special Dinner Fund Actions
    fun createFeastEvent(title: String, dateStr: String, description: String, perHead: Double, menuItems: List<String>) {
        val currentMembers = members.value
        val initialContributions = currentMembers.map {
            FeastMemberContribution(memberId = it.id, memberName = it.name, amount = perHead, isPaid = false)
        }
        val event = FeastEvent(
            id = "fst_${System.currentTimeMillis()}",
            title = title,
            dateStr = dateStr,
            description = description,
            perHeadContribution = perHead,
            totalCollected = 0.0,
            totalExpense = 0.0,
            menuItems = menuItems,
            contributions = initialContributions,
            isCompleted = false
        )
        _feastEvents.value = listOf(event) + _feastEvents.value
        showFeedback("✓ Special feast event planned")
    }

    fun toggleFeastContributionPaid(eventId: String, memberId: String) {
        _feastEvents.value = _feastEvents.value.map { event ->
            if (event.id == eventId) {
                val updatedContribs = event.contributions.map { c ->
                    if (c.memberId == memberId) c.copy(isPaid = !c.isPaid) else c
                }
                val totalCollected = updatedContribs.filter { it.isPaid }.sumOf { it.amount }
                event.copy(contributions = updatedContribs, totalCollected = totalCollected)
            } else event
        }
        showFeedback("✓ Feast contribution status updated")
    }

    fun updateFeastExpense(eventId: String, expenseAmount: Double) {
        _feastEvents.value = _feastEvents.value.map {
            if (it.id == eventId) it.copy(totalExpense = expenseAmount) else it
        }
        showFeedback("✓ Feast budget updated")
    }

    fun toggleFeastCompleted(eventId: String) {
        _feastEvents.value = _feastEvents.value.map {
            if (it.id == eventId) it.copy(isCompleted = !it.isCompleted) else it
        }
        showFeedback("✓ Feast event completed")
    }

    // 5. CSV Export Action
    fun exportMonthlyCsv(context: Context) {
        CsvExportService.generateAndShareCsvReport(
            context = context,
            mess = currentMess.value,
            monthStr = selectedMonth.value,
            summary = dashboardSummary.value,
            memberBills = memberBills.value,
            meals = monthMeals.value,
            expenses = monthExpenses.value
        )
    }

    // 6. Member Wallet Ledger Actions
    fun addWalletTransaction(memberId: String, memberName: String, type: String, amount: Double, desc: String) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val memberHistory = _walletLedger.value.filter { it.memberId == memberId }
        val lastBal = memberHistory.lastOrNull()?.balanceAfter ?: 0.0
        val newBal = if (type == "DEPOSIT" || type == "REFUND") lastBal + amount else lastBal - amount
        val entry = MemberWalletLedger(
            id = "wl_${System.currentTimeMillis()}",
            memberId = memberId,
            memberName = memberName,
            dateStr = todayStr,
            type = type,
            amount = amount,
            balanceAfter = newBal,
            description = desc
        )
        _walletLedger.value = _walletLedger.value + entry
        showFeedback("✓ Wallet ledger transaction recorded")
    }

    // 7. Room & Directory Allocation Actions
    fun updateMemberRoomDetails(
        memberId: String,
        memberName: String,
        roomNo: String,
        seatNo: String,
        bedType: String,
        phone: String,
        emergencyContact: String,
        bloodGroup: String,
        hometown: String
    ) {
        val existing = _roomAllocations.value.firstOrNull { it.memberId == memberId }
        val updatedList = if (existing != null) {
            _roomAllocations.value.map {
                if (it.memberId == memberId) it.copy(
                    roomNumber = roomNo,
                    seatNumber = seatNo,
                    bedType = bedType,
                    phone = phone,
                    emergencyContact = emergencyContact,
                    bloodGroup = bloodGroup,
                    hometown = hometown
                ) else it
            }
        } else {
            _roomAllocations.value + MemberRoomDetails(
                memberId = memberId,
                memberName = memberName,
                roomNumber = roomNo,
                seatNumber = seatNo,
                bedType = bedType,
                phone = phone,
                emergencyContact = emergencyContact,
                bloodGroup = bloodGroup,
                hometown = hometown
            )
        }
        _roomAllocations.value = updatedList
        showFeedback("✓ Room & directory details updated")
    }

    // 8. Mess Rules & Penalty Actions
    fun addMessRule(title: String, titleBn: String, desc: String, fineAmount: Double, category: String) {
        val rule = MessRule(
            id = "r_${System.currentTimeMillis()}",
            ruleTitle = title,
            ruleTitleBn = titleBn,
            description = desc,
            fineAmount = fineAmount,
            category = category
        )
        _messRules.value = _messRules.value + rule
        showFeedback("✓ Mess rule added")
    }

    fun addPenalty(memberId: String, memberName: String, ruleTitle: String, fineAmount: Double, reason: String) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val penalty = PenaltyRecord(
            id = "pen_${System.currentTimeMillis()}",
            memberId = memberId,
            memberName = memberName,
            ruleTitle = ruleTitle,
            fineAmount = fineAmount,
            dateStr = todayStr,
            reason = reason,
            isPaid = false
        )
        _penalties.value = listOf(penalty) + _penalties.value
        showFeedback("✓ Penalty of ৳$fineAmount assigned to $memberName")
    }

    fun togglePenaltyPaid(penaltyId: String) {
        _penalties.value = _penalties.value.map {
            if (it.id == penaltyId) it.copy(isPaid = !it.isPaid) else it
        }
        showFeedback("✓ Penalty status updated")
    }

    // 9. Utility Meter Bills Actions
    fun addUtilityMeterBill(
        billType: String,
        billTypeBn: String,
        prevReading: Double,
        curReading: Double,
        ratePerUnit: Double,
        fixedAmount: Double,
        dueDate: String
    ) {
        val consumed = if (curReading > prevReading) curReading - prevReading else 0.0
        val total = if (consumed > 0 && ratePerUnit > 0) consumed * ratePerUnit else fixedAmount
        val bill = UtilityMeterBill(
            id = "ub_${System.currentTimeMillis()}",
            billType = billType,
            billTypeBn = billTypeBn,
            previousReading = prevReading,
            currentReading = curReading,
            unitsConsumed = consumed,
            ratePerUnit = ratePerUnit,
            totalBillAmount = total,
            monthStr = selectedMonth.value,
            dueDate = dueDate,
            isPaid = false
        )
        _utilityMeterBills.value = _utilityMeterBills.value + bill
        showFeedback("✓ Utility bill recorded")
    }

    fun toggleUtilityBillPaid(billId: String) {
        _utilityMeterBills.value = _utilityMeterBills.value.map {
            if (it.id == billId) it.copy(isPaid = !it.isPaid) else it
        }
        showFeedback("✓ Utility bill payment status toggled")
    }

    // 10. Emergency Fund Actions
    fun addEmergencyFundEntry(type: String, amount: Double, title: String, note: String) {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val user = currentMember.value?.name ?: "Admin"
        val entry = EmergencyFundEntry(
            id = "em_${System.currentTimeMillis()}",
            dateStr = todayStr,
            type = type,
            amount = amount,
            title = title,
            recordedByName = user,
            note = note
        )
        _emergencyFundEntries.value = listOf(entry) + _emergencyFundEntries.value
        showFeedback("✓ Emergency fund transaction logged")
    }
}
