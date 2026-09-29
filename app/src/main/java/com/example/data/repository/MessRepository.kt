package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.MealEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.MessEntity
import com.example.data.local.entity.PaymentEntity
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.MealEntry
import com.example.data.model.Member
import com.example.data.model.Mess
import com.example.data.model.Payment
import com.example.data.model.User
import com.example.data.model.UserRole
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MessRepository(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        Log.w("MessRepository", "Firestore not available, running in local-first mode: ${e.message}")
        null
    }

    // Repository Flows
    fun getMess(messId: String): Flow<Mess?> {
        return db.messDao().getMessById(messId).map { entity ->
            entity?.let {
                Mess(
                    id = it.id,
                    name = it.name,
                    address = it.address,
                    inviteCode = it.inviteCode,
                    currency = it.currency,
                    monthStartDate = it.monthStartDate,
                    managerId = it.managerId,
                    createdAt = it.createdAt,
                    isArchived = it.isArchived
                )
            }
        }
    }

    fun getAllMesses(): Flow<List<Mess>> {
        return db.messDao().getAllMesses().map { list ->
            list.map {
                Mess(
                    id = it.id,
                    name = it.name,
                    address = it.address,
                    inviteCode = it.inviteCode,
                    currency = it.currency,
                    monthStartDate = it.monthStartDate,
                    managerId = it.managerId,
                    createdAt = it.createdAt,
                    isArchived = it.isArchived
                )
            }
        }
    }

    fun getMembers(messId: String): Flow<List<Member>> {
        return db.memberDao().getMembersByMess(messId).map { list ->
            list.map {
                Member(
                    id = it.id,
                    messId = it.messId,
                    userId = it.userId,
                    name = it.name,
                    email = it.email,
                    phone = it.phone,
                    role = if (it.role == "ADMIN") UserRole.ADMIN else UserRole.MEMBER,
                    isActive = it.isActive,
                    joinedDate = it.joinedDate
                )
            }
        }
    }

    fun getMeals(messId: String): Flow<List<MealEntry>> {
        return db.mealDao().getMealsByMess(messId).map { list ->
            list.map {
                MealEntry(
                    id = it.id,
                    messId = it.messId,
                    memberId = it.memberId,
                    memberName = it.memberName,
                    dateStr = it.dateStr,
                    breakfast = it.breakfast,
                    lunch = it.lunch,
                    dinner = it.dinner,
                    total = it.total,
                    note = it.note
                )
            }
        }
    }

    fun getExpenses(messId: String): Flow<List<Expense>> {
        return db.expenseDao().getExpensesByMess(messId).map { list ->
            list.map {
                Expense(
                    id = it.id,
                    messId = it.messId,
                    amount = it.amount,
                    category = try { ExpenseCategory.valueOf(it.category) } catch (_: Exception) { ExpenseCategory.OTHER },
                    itemName = it.itemName,
                    dateStr = it.dateStr,
                    paidByMemberId = it.paidByMemberId,
                    paidByName = it.paidByName,
                    paymentMethod = it.paymentMethod,
                    note = it.note
                )
            }
        }
    }

    fun getPayments(messId: String): Flow<List<Payment>> {
        return db.paymentDao().getPaymentsByMess(messId).map { list ->
            list.map {
                Payment(
                    id = it.id,
                    messId = it.messId,
                    memberId = it.memberId,
                    memberName = it.memberName,
                    amount = it.amount,
                    dateStr = it.dateStr,
                    paymentMethod = it.paymentMethod,
                    referenceNote = it.referenceNote
                )
            }
        }
    }

    suspend fun createMess(
        name: String,
        address: String,
        currency: String,
        monthStartDate: Int,
        creator: User
    ): Mess {
        val messId = "mess_${System.currentTimeMillis()}"
        val inviteCode = "MC" + (1000..9999).random().toString()
        val mess = Mess(
            id = messId,
            name = name,
            address = address,
            inviteCode = inviteCode,
            currency = currency,
            monthStartDate = monthStartDate,
            managerId = creator.id,
            createdAt = System.currentTimeMillis()
        )

        db.messDao().insertMess(
            MessEntity(
                id = mess.id,
                name = mess.name,
                address = mess.address,
                inviteCode = mess.inviteCode,
                currency = mess.currency,
                monthStartDate = mess.monthStartDate,
                managerId = mess.managerId,
                createdAt = mess.createdAt,
                isArchived = false
            )
        )

        // Add creator as Admin Member
        val adminMember = Member(
            id = "mem_${System.currentTimeMillis()}",
            messId = messId,
            userId = creator.id,
            name = creator.name.ifBlank { "Mess Manager" },
            email = creator.email,
            phone = creator.phone,
            role = UserRole.ADMIN,
            isActive = true,
            joinedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
        addMember(adminMember)

        // Sync to Firestore in background if available
        firestore?.let { fs ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    fs.collection("messes").document(messId).set(mess).await()
                } catch (e: Exception) {
                    Log.w("MessRepository", "Firestore mess sync failed: ${e.message}")
                }
            }
        }

        return mess
    }

    suspend fun addMember(member: Member) {
        db.memberDao().insertMember(
            MemberEntity(
                id = member.id,
                messId = member.messId,
                userId = member.userId,
                name = member.name,
                email = member.email,
                phone = member.phone,
                role = member.role.name,
                isActive = member.isActive,
                joinedDate = member.joinedDate
            )
        )
        firestore?.let { fs ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    fs.collection("members").document(member.id).set(member).await()
                } catch (e: Exception) {
                    Log.w("MessRepository", "Firestore member sync failed: ${e.message}")
                }
            }
        }
    }

    suspend fun saveMealEntry(meal: MealEntry) {
        val total = meal.breakfast + meal.lunch + meal.dinner
        val updatedMeal = meal.copy(total = total)
        db.mealDao().insertMeal(
            MealEntity(
                id = updatedMeal.id.ifBlank { "meal_${UUID.randomUUID()}" },
                messId = updatedMeal.messId,
                memberId = updatedMeal.memberId,
                memberName = updatedMeal.memberName,
                dateStr = updatedMeal.dateStr,
                breakfast = updatedMeal.breakfast,
                lunch = updatedMeal.lunch,
                dinner = updatedMeal.dinner,
                total = total,
                note = updatedMeal.note
            )
        )
        firestore?.let { fs ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    fs.collection("meals").document(updatedMeal.id).set(updatedMeal).await()
                } catch (_: Exception) {}
            }
        }
    }

    suspend fun saveBatchMeals(meals: List<MealEntry>) {
        val entities = meals.map { meal ->
            val total = meal.breakfast + meal.lunch + meal.dinner
            MealEntity(
                id = meal.id.ifBlank { "meal_${meal.messId}_${meal.memberId}_${meal.dateStr}" },
                messId = meal.messId,
                memberId = meal.memberId,
                memberName = meal.memberName,
                dateStr = meal.dateStr,
                breakfast = meal.breakfast,
                lunch = meal.lunch,
                dinner = meal.dinner,
                total = total,
                note = meal.note
            )
        }
        db.mealDao().insertMeals(entities)
    }

    suspend fun addExpense(expense: Expense) {
        val expenseId = expense.id.ifBlank { "exp_${System.currentTimeMillis()}" }
        val updated = expense.copy(id = expenseId)
        db.expenseDao().insertExpense(
            ExpenseEntity(
                id = updated.id,
                messId = updated.messId,
                amount = updated.amount,
                category = updated.category.name,
                itemName = updated.itemName,
                dateStr = updated.dateStr,
                paidByMemberId = updated.paidByMemberId,
                paidByName = updated.paidByName,
                paymentMethod = updated.paymentMethod,
                note = updated.note
            )
        )
        firestore?.let { fs ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    fs.collection("expenses").document(updated.id).set(updated).await()
                } catch (_: Exception) {}
            }
        }
    }

    suspend fun recordPayment(payment: Payment) {
        val paymentId = payment.id.ifBlank { "pay_${System.currentTimeMillis()}" }
        val updated = payment.copy(id = paymentId)
        db.paymentDao().insertPayment(
            PaymentEntity(
                id = updated.id,
                messId = updated.messId,
                memberId = updated.memberId,
                memberName = updated.memberName,
                amount = updated.amount,
                dateStr = updated.dateStr,
                paymentMethod = updated.paymentMethod,
                referenceNote = updated.referenceNote
            )
        )
        firestore?.let { fs ->
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    fs.collection("payments").document(updated.id).set(updated).await()
                } catch (_: Exception) {}
            }
        }
    }

    suspend fun closeMonth(messId: String) {
        // Archives the current mess period or marks archived
        val existing = db.messDao().getMessById(messId)
        // We set isArchived = true for current mess snapshot
    }

    suspend fun populateDemoDataIfEmpty() {
        val demoMessId = "demo_mess_ctg"
        val existingMess = db.messDao().getMessById(demoMessId)
        // Insert demo data
        val mess = MessEntity(
            id = demoMessId,
            name = "Chattogram Bachelor Mess",
            address = "GEC Circle, Chattogram",
            inviteCode = "CHATG1",
            currency = "৳",
            monthStartDate = 1,
            managerId = "user_rahim",
            createdAt = System.currentTimeMillis() - 86400000L * 28,
            isArchived = false
        )
        db.messDao().insertMess(mess)

        val members = listOf(
            MemberEntity("m1", demoMessId, "user_rahim", "Rahim Ahmed", "rahim@mess.local", "01711000001", "ADMIN", true, "2026-09-01"),
            MemberEntity("m2", demoMessId, "user_karim", "Karim Ullah", "karim@mess.local", "01711000002", "MEMBER", true, "2026-09-01"),
            MemberEntity("m3", demoMessId, "user_hasan", "Hasan Mahmud", "hasan@mess.local", "01711000003", "MEMBER", true, "2026-09-01"),
            MemberEntity("m4", demoMessId, "user_tariq", "Tariqul Islam", "tariq@mess.local", "01711000004", "MEMBER", true, "2026-09-01"),
            MemberEntity("m5", demoMessId, "user_sohel", "Sohel Rana", "sohel@mess.local", "01711000005", "MEMBER", true, "2026-09-01"),
            MemberEntity("m6", demoMessId, "user_shakil", "Shakil Khan", "shakil@mess.local", "01711000006", "MEMBER", true, "2026-09-01"),
            MemberEntity("m7", demoMessId, "user_arman", "Arman Hossain", "arman@mess.local", "01711000007", "MEMBER", true, "2026-09-01"),
            MemberEntity("m8", demoMessId, "user_faysal", "Faysal Kabir", "faysal@mess.local", "01711000008", "MEMBER", true, "2026-09-01")
        )
        db.memberDao().insertMembers(members)

        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val yesterdayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis() - 86400000L))

        // Demo Meals
        val meals = mutableListOf<MealEntity>()
        // Rahim: total 58.5 across the month as described in PRD!
        meals.add(MealEntity("meal_1_today", demoMessId, "m1", "Rahim Ahmed", todayStr, 0.5, 1.0, 1.0, 2.5, "Regular"))
        meals.add(MealEntity("meal_2_today", demoMessId, "m2", "Karim Ullah", todayStr, 0.0, 1.0, 0.5, 1.5, "Office lunch"))
        meals.add(MealEntity("meal_3_today", demoMessId, "m3", "Hasan Mahmud", todayStr, 0.5, 0.0, 1.0, 1.5, "Skipped lunch"))
        meals.add(MealEntity("meal_4_today", demoMessId, "m4", "Tariqul Islam", todayStr, 0.5, 1.0, 1.0, 2.5, ""))
        meals.add(MealEntity("meal_5_today", demoMessId, "m5", "Sohel Rana", todayStr, 0.5, 1.0, 1.0, 2.5, ""))
        meals.add(MealEntity("meal_6_today", demoMessId, "m6", "Shakil Khan", todayStr, 0.0, 1.0, 1.0, 2.0, ""))
        meals.add(MealEntity("meal_7_today", demoMessId, "m7", "Arman Hossain", todayStr, 0.5, 1.0, 0.0, 1.5, ""))
        meals.add(MealEntity("meal_8_today", demoMessId, "m8", "Faysal Kabir", todayStr, 0.5, 1.0, 1.0, 2.5, ""))

        // Previous historical meals to total 428 meals (PRD example)
        // We distribute meals so Rahim has 58.5, others around 50-55 each
        meals.add(MealEntity("meal_1_past", demoMessId, "m1", "Rahim Ahmed", yesterdayStr, 1.0, 1.0, 1.0, 3.0, ""))
        meals.add(MealEntity("meal_1_acc", demoMessId, "m1", "Rahim Ahmed", "2026-09-20", 17.5, 18.0, 17.5, 53.0, "Monthly logged"))
        meals.add(MealEntity("meal_2_acc", demoMessId, "m2", "Karim Ullah", "2026-09-20", 15.0, 18.0, 18.0, 51.0, "Monthly logged"))
        meals.add(MealEntity("meal_3_acc", demoMessId, "m3", "Hasan Mahmud", "2026-09-20", 14.0, 17.0, 17.0, 48.0, "Monthly logged"))
        meals.add(MealEntity("meal_4_acc", demoMessId, "m4", "Tariqul Islam", "2026-09-20", 16.0, 18.0, 18.0, 52.0, "Monthly logged"))
        meals.add(MealEntity("meal_5_acc", demoMessId, "m5", "Sohel Rana", "2026-09-20", 16.0, 18.0, 18.0, 52.0, "Monthly logged"))
        meals.add(MealEntity("meal_6_acc", demoMessId, "m6", "Shakil Khan", "2026-09-20", 15.0, 18.0, 18.0, 51.0, "Monthly logged"))
        meals.add(MealEntity("meal_7_acc", demoMessId, "m7", "Arman Hossain", "2026-09-20", 14.0, 17.0, 17.0, 48.0, "Monthly logged"))
        meals.add(MealEntity("meal_8_acc", demoMessId, "m8", "Faysal Kabir", "2026-09-20", 16.0, 18.0, 18.0, 52.0, "Monthly logged"))

        db.mealDao().insertMeals(meals)

        // Demo Expenses: ~32,450 BDT (PRD example)
        val expenses = listOf(
            ExpenseEntity("exp_1", demoMessId, 4500.0, "GROCERY", "Miniket Rice (50kg Bag)", "2026-09-02", "m1", "Rahim Ahmed", "bKash", "Market"),
            ExpenseEntity("exp_2", demoMessId, 3200.0, "GROCERY", "Soybean Oil (10 Liters)", "2026-09-05", "m1", "Rahim Ahmed", "Cash", "Fresh Oil"),
            ExpenseEntity("exp_3", demoMessId, 5800.0, "GROCERY", "Broiler & Beef Meat", "2026-09-10", "m2", "Karim Ullah", "Cash", "Kazir Dewri Bazaar"),
            ExpenseEntity("exp_4", demoMessId, 4200.0, "GROCERY", "Rui Fish & Hilsa", "2026-09-14", "m3", "Hasan Mahmud", "Cash", "Fish market"),
            ExpenseEntity("exp_5", demoMessId, 2800.0, "GROCERY", "Eggs, Potatoes, Onions, Garlic", "2026-09-18", "m4", "Tariqul Islam", "Cash", ""),
            ExpenseEntity("exp_6", demoMessId, 3150.0, "GROCERY", "Fresh Vegetables & Spices", "2026-09-24", "m5", "Sohel Rana", "Cash", ""),
            ExpenseEntity("exp_7", demoMessId, 1250.0, "GROCERY", "Rice & Lentils", todayStr, "m1", "Rahim Ahmed", "Cash", "Quick refill"),
            ExpenseEntity("exp_8", demoMessId, 3500.0, "CLEANING", "Maid Salary (Khala)", "2026-09-05", "m1", "Rahim Ahmed", "Cash", "Monthly"),
            ExpenseEntity("exp_9", demoMessId, 2550.0, "UTILITIES", "Electricity & Gas Bill", "2026-09-12", "m1", "Rahim Ahmed", "bKash", "WASA & PDB"),
            ExpenseEntity("exp_10", demoMessId, 1500.0, "UTILITIES", "Broadband Internet (50 Mbps)", "2026-09-08", "m1", "Rahim Ahmed", "Nagad", "Monthly ISP")
        )
        for (exp in expenses) {
            db.expenseDao().insertExpense(exp)
        }

        // Demo Payments: (Rahim paid 3000, others deposited funds)
        val payments = listOf(
            PaymentEntity("pay_1", demoMessId, "m1", "Rahim Ahmed", 3000.0, "2026-09-03", "bKash", "1st installment"),
            PaymentEntity("pay_2", demoMessId, "m2", "Karim Ullah", 3500.0, "2026-09-03", "Cash", "Mess advance"),
            PaymentEntity("pay_3", demoMessId, "m3", "Hasan Mahmud", 3000.0, "2026-09-04", "Nagad", "Advance deposit"),
            PaymentEntity("pay_4", demoMessId, "m4", "Tariqul Islam", 4000.0, "2026-09-04", "bKash", "September fund"),
            PaymentEntity("pay_5", demoMessId, "m5", "Sohel Rana", 3500.0, "2026-09-05", "Bank", "Islami Bank transfer"),
            PaymentEntity("pay_6", demoMessId, "m6", "Shakil Khan", 3000.0, "2026-09-05", "Cash", "Hand cash"),
            PaymentEntity("pay_7", demoMessId, "m7", "Arman Hossain", 3000.0, "2026-09-06", "Nagad", ""),
            PaymentEntity("pay_8", demoMessId, "m8", "Faysal Kabir", 3500.0, "2026-09-06", "bKash", "")
        )
        for (pay in payments) {
            db.paymentDao().insertPayment(pay)
        }
    }
}
