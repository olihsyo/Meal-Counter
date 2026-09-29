package com.example.data.model

// Feature 1: Bazaar Schedule & Rotation
data class BazaarScheduleItem(
    val id: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val dateStr: String = "",
    val isCompleted: Boolean = false,
    val note: String = ""
)

// Feature 2: Shared Grocery Shopping List
data class ShoppingListItem(
    val id: String = "",
    val itemName: String = "",
    val quantity: String = "1 kg",
    val estimatedPrice: Double = 0.0,
    val addedByName: String = "",
    val isBought: Boolean = false,
    val category: ExpenseCategory = ExpenseCategory.GROCERY
)

// Feature 3: Weekly Meal Menu / Diet Chart
data class DayMealMenu(
    val dayName: String = "", // e.g. Saturday, Sunday...
    val dayNameBn: String = "", // e.g. শনিবার, রবিবার...
    val breakfast: String = "",
    val lunch: String = "",
    val dinner: String = "",
    val specialNote: String = ""
)

// Feature 4: Meal Request (Off/On)
data class MealToggleRequest(
    val id: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val dateStr: String = "",
    val mealType: String = "LUNCH", // BREAKFAST, LUNCH, DINNER
    val isEating: Boolean = false,
    val requestedAt: Long = System.currentTimeMillis()
)

// Feature 6: Fixed Cost & Rent
data class FixedBillItem(
    val id: String = "",
    val title: String = "",
    val titleBn: String = "",
    val totalAmount: Double = 0.0,
    val iconName: String = "home"
)

data class MemberFixedCostShare(
    val memberId: String = "",
    val memberName: String = "",
    val shareAmount: Double = 0.0,
    val isPaid: Boolean = false
)

// Feature 7: Guest Meals
data class GuestMealEntry(
    val id: String = "",
    val hostMemberId: String = "",
    val hostMemberName: String = "",
    val guestName: String = "",
    val dateStr: String = "",
    val guestMealsCount: Double = 1.0,
    val note: String = ""
)

// Feature 8: Budget Alert
data class MessBudget(
    val monthlyBudget: Double = 35000.0,
    val warningThresholdPercent: Int = 80
)

// Feature 9: Maid / Cook Attendance
data class MaidAttendanceRecord(
    val dateStr: String = "",
    val status: String = "PRESENT", // PRESENT, ABSENT, HALF_DAY
    val note: String = ""
)

data class MaidProfile(
    val name: String = "Morium Khala",
    val monthlySalary: Double = 3500.0,
    val attendanceRecords: List<MaidAttendanceRecord> = emptyList()
)

// Feature 10: Notice & Polls
data class MessNotice(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val dateStr: String = "",
    val postedBy: String = "Mess Manager",
    val isImportant: Boolean = false
)

data class PollOption(
    val id: Int,
    val text: String,
    val voteCount: Int = 0
)

data class MessPoll(
    val id: String = "",
    val question: String = "",
    val options: List<PollOption> = emptyList(),
    val userVotedOptionId: Int? = null,
    val dateStr: String = "",
    val isClosed: Boolean = false
)

// NEW FEATURE 1: Mess Pantry & Stock Inventory
data class PantryStockItem(
    val id: String = "",
    val name: String = "",
    val nameBn: String = "",
    val category: String = "Grain", // Grain, Oil, Spice, Vegetable, Gas
    val currentStock: Double = 0.0,
    val unit: String = "kg", // kg, Litre, Pcs, Cylinder, Bag
    val minThreshold: Double = 5.0,
    val lastUpdatedDate: String = "",
    val lastUpdatedBy: String = "Manager"
)

// NEW FEATURE 2: Market Voucher & Memo Attachment
data class MarketVoucherMemo(
    val id: String = "",
    val expenseId: String = "",
    val shopName: String = "",
    val amount: Double = 0.0,
    val dateStr: String = "",
    val itemSummary: String = "",
    val photoUri: String? = null,
    val verifiedByAdmin: Boolean = true,
    val memoNote: String = ""
)

// NEW FEATURE 3: Security Deposit & Member Clearance
data class SecurityDepositEntry(
    val id: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val roomNo: String = "101",
    val seatNo: String = "Bed 1",
    val depositAmount: Double = 4000.0,
    val depositDate: String = "",
    val paymentMethod: String = "bKash",
    val status: String = "ACTIVE", // ACTIVE, CLEARANCE_PENDING, SETTLED_REFUNDED
    val pendingBillDeduction: Double = 0.0,
    val refundableAmount: Double = 4000.0,
    val clearanceDate: String? = null
)

// NEW FEATURE 4: Feast & Special Dinner Fund Event
data class FeastMemberContribution(
    val memberId: String = "",
    val memberName: String = "",
    val amount: Double = 0.0,
    val isPaid: Boolean = false
)

data class FeastEvent(
    val id: String = "",
    val title: String = "",
    val dateStr: String = "",
    val description: String = "",
    val perHeadContribution: Double = 250.0,
    val totalCollected: Double = 0.0,
    val totalExpense: Double = 0.0,
    val menuItems: List<String> = emptyList(),
    val contributions: List<FeastMemberContribution> = emptyList(),
    val isCompleted: Boolean = false
)

// NEW FEATURE 5: CSV Export Configuration / Record
data class ExportReportConfig(
    val monthStr: String = "",
    val includeMeals: Boolean = true,
    val includeExpenses: Boolean = true,
    val includeMemberBills: Boolean = true
)

// NEW FEATURE 6: Member Wallet & Balance Ledger
data class MemberWalletLedger(
    val id: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val dateStr: String = "",
    val type: String = "DEPOSIT", // DEPOSIT, MEAL_DEDUCT, RENT_DEDUCT, PENALTY, REFUND
    val amount: Double = 0.0,
    val balanceAfter: Double = 0.0,
    val description: String = ""
)

// NEW FEATURE 7: Room & Bed Allocation / Member Directory
data class MemberRoomDetails(
    val memberId: String = "",
    val memberName: String = "",
    val roomNumber: String = "101",
    val seatNumber: String = "Seat A",
    val bedType: String = "Single Bed", // Single Bed, Bunk Upper, Bunk Lower
    val phone: String = "01700000000",
    val emergencyContact: String = "01800000000 (Brother)",
    val bloodGroup: String = "B+",
    val hometown: String = "Chattogram"
)

// NEW FEATURE 8: Mess Rules & Penalty Tracker
data class MessRule(
    val id: String = "",
    val ruleTitle: String = "",
    val ruleTitleBn: String = "",
    val description: String = "",
    val fineAmount: Double = 50.0,
    val category: String = "Meal Timing" // Meal Timing, Cleanliness, Discipline, Gate
)

data class PenaltyRecord(
    val id: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val ruleTitle: String = "",
    val fineAmount: Double = 50.0,
    val dateStr: String = "",
    val reason: String = "",
    val isPaid: Boolean = false
)

// NEW FEATURE 9: Utility Bill Breakdown & Meter Reading
data class UtilityMeterBill(
    val id: String = "",
    val billType: String = "Electricity", // Electricity, WiFi, Gas Cylinder, Water, Waste
    val billTypeBn: String = "বিদ্যুৎ বিল",
    val previousReading: Double = 0.0,
    val currentReading: Double = 0.0,
    val unitsConsumed: Double = 0.0,
    val ratePerUnit: Double = 0.0,
    val totalBillAmount: Double = 0.0,
    val monthStr: String = "",
    val dueDate: String = "",
    val isPaid: Boolean = false
)

// NEW FEATURE 10: Emergency & Medical Fund
data class EmergencyFundEntry(
    val id: String = "",
    val dateStr: String = "",
    val type: String = "CONTRIBUTION", // CONTRIBUTION, SPEND
    val amount: Double = 0.0,
    val title: String = "",
    val recordedByName: String = "Admin",
    val note: String = ""
)

