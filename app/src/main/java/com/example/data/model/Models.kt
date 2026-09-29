package com.example.data.model

import java.math.BigDecimal
import java.math.RoundingMode

enum class UserRole {
    ADMIN,
    MEMBER
}

enum class ExpenseCategory(val displayName: String) {
    GROCERY("Grocery / Market"),
    UTILITIES("Utilities"),
    CLEANING("Cleaning & Maid"),
    OTHER("Other")
}

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val currentMessId: String = ""
)

data class Mess(
    val id: String = "",
    val name: String = "My Mess",
    val address: String = "Chattogram, Bangladesh",
    val inviteCode: String = "MESS01",
    val currency: String = "৳",
    val monthStartDate: Int = 1,
    val managerId: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)

data class Member(
    val id: String = "",
    val messId: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.MEMBER,
    val isActive: Boolean = true,
    val joinedDate: String = ""
)

data class MealEntry(
    val id: String = "",
    val messId: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val dateStr: String = "", // Format: "YYYY-MM-DD"
    val breakfast: Double = 0.0,
    val lunch: Double = 0.0,
    val dinner: Double = 0.0,
    val total: Double = 0.0,
    val note: String = ""
)

data class Expense(
    val id: String = "",
    val messId: String = "",
    val amount: Double = 0.0,
    val category: ExpenseCategory = ExpenseCategory.GROCERY,
    val itemName: String = "",
    val dateStr: String = "",
    val paidByMemberId: String = "",
    val paidByName: String = "",
    val paymentMethod: String = "Cash",
    val note: String = ""
)

data class Payment(
    val id: String = "",
    val messId: String = "",
    val memberId: String = "",
    val memberName: String = "",
    val amount: Double = 0.0,
    val dateStr: String = "",
    val paymentMethod: String = "Cash",
    val referenceNote: String = ""
)

data class NotificationItem(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val type: String = "INFO"
)

data class BillSummary(
    val memberId: String,
    val memberName: String,
    val role: UserRole,
    val totalMeals: Double,
    val mealRate: Double,
    val mealCost: Double,
    val paidAmount: Double,
    val dueAmount: Double,
    val surplusAmount: Double
)

data class MessDashboardSummary(
    val totalMeals: Double = 0.0,
    val totalExpense: Double = 0.0,
    val mealRate: Double = 0.0,
    val memberCount: Int = 0,
    val myMeals: Double = 0.0,
    val myMealCost: Double = 0.0,
    val myPaid: Double = 0.0,
    val myDue: Double = 0.0,
    val mySurplus: Double = 0.0
)
