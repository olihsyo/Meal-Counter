package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messes")
data class MessEntity(
    @PrimaryKey val id: String,
    val name: String,
    val address: String,
    val inviteCode: String,
    val currency: String,
    val monthStartDate: Int,
    val managerId: String,
    val createdAt: Long,
    val isArchived: Boolean
)

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val id: String,
    val messId: String,
    val userId: String,
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // "ADMIN" or "MEMBER"
    val isActive: Boolean,
    val joinedDate: String
)

@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey val id: String,
    val messId: String,
    val memberId: String,
    val memberName: String,
    val dateStr: String, // "YYYY-MM-DD"
    val breakfast: Double,
    val lunch: Double,
    val dinner: Double,
    val total: Double,
    val note: String
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val messId: String,
    val amount: Double,
    val category: String, // "GROCERY", "UTILITIES", etc.
    val itemName: String,
    val dateStr: String,
    val paidByMemberId: String,
    val paidByName: String,
    val paymentMethod: String,
    val note: String
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey val id: String,
    val messId: String,
    val memberId: String,
    val memberName: String,
    val amount: Double,
    val dateStr: String,
    val paymentMethod: String,
    val referenceNote: String
)
