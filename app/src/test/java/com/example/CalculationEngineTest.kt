package com.example

import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.MealEntry
import com.example.data.model.Member
import com.example.data.model.Payment
import com.example.data.model.UserRole
import com.example.engine.CalculationEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculationEngineTest {

    @Test
    fun testMealRateCalculation() {
        val member1 = Member("m1", "mess1", "u1", "Rahim", role = UserRole.ADMIN)
        val member2 = Member("m2", "mess1", "u2", "Karim", role = UserRole.MEMBER)
        val members = listOf(member1, member2)

        val meals = listOf(
            MealEntry(id = "1", messId = "mess1", memberId = "m1", dateStr = "2026-09-01", breakfast = 1.0, lunch = 1.0, dinner = 1.0, total = 3.0),
            MealEntry(id = "2", messId = "mess1", memberId = "m2", dateStr = "2026-09-01", breakfast = 0.5, lunch = 1.0, dinner = 1.5, total = 3.0)
        )
        // Total meals = 6.0

        val expenses = listOf(
            Expense(id = "e1", messId = "mess1", amount = 300.0, paidByMemberId = "m1", category = ExpenseCategory.GROCERY, dateStr = "2026-09-01")
        )
        // Total meal expense = 300.0 => Meal Rate = 300 / 6 = 50.0

        val payments = listOf(
            Payment(id = "p1", messId = "mess1", memberId = "m1", amount = 200.0, dateStr = "2026-09-01"),
            Payment(id = "p2", messId = "mess1", memberId = "m2", amount = 100.0, dateStr = "2026-09-01")
        )

        val summary = CalculationEngine.computeDashboardSummary(
            currentMemberId = "m1",
            members = members,
            meals = meals,
            expenses = expenses,
            payments = payments
        )

        assertEquals(6.0, summary.totalMeals, 0.001)
        assertEquals(300.0, summary.totalExpense, 0.001)
        assertEquals(50.0, summary.mealRate, 0.001)
    }

    @Test
    fun testMemberBillCalculation() {
        val member = Member("m1", "mess1", "u1", "Rahim", role = UserRole.ADMIN)
        val bill = CalculationEngine.calculateMemberBill(
            member = member,
            memberMeals = 10.0,
            mealRate = 50.0,
            paidAmount = 600.0
        )
        // Meal cost = 10 * 50 = 500.0
        // Paid = 600.0 => surplus = 100.0, due = 0.0
        assertEquals(500.0, bill.mealCost, 0.001)
        assertEquals(100.0, bill.surplusAmount, 0.001)
        assertEquals(0.0, bill.dueAmount, 0.001)
    }
}
