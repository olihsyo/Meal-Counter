package com.example.engine

import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.MealEntry
import com.example.data.model.Member
import com.example.data.model.Payment
import com.example.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculationEngineTest {

    @Test
    fun testStandardMealRate() {
        val totalExpense = 30000.0
        val totalMeals = 400.0
        val rate = CalculationEngine.calculateMealRate(totalExpense, totalMeals)
        assertEquals(75.0, rate, 0.001)
    }

    @Test
    fun testMealRateZeroMeals() {
        val rate = CalculationEngine.calculateMealRate(30000.0, 0.0)
        assertEquals(0.0, rate, 0.0001)
    }

    @Test
    fun testMealRateZeroExpense() {
        val rate = CalculationEngine.calculateMealRate(0.0, 100.0)
        assertEquals(0.0, rate, 0.0001)
    }

    @Test
    fun testPrdExampleMealRate() {
        // From PRD: 32,450 BDT / 428 meals = 75.8178 (rounded to 75.82)
        val rate = CalculationEngine.calculateMealRate(32450.0, 428.0)
        assertEquals(75.8178, rate, 0.001)
    }

    @Test
    fun testMemberMealCost() {
        val memberMeals = 55.0
        val mealRate = 75.0
        val cost = CalculationEngine.calculateMealCost(memberMeals, mealRate)
        assertEquals(4125.0, cost, 0.01)
    }

    @Test
    fun testMemberBillWithDue() {
        val member = Member(id = "m1", name = "Rahim", role = UserRole.ADMIN)
        val bill = CalculationEngine.calculateMemberBill(
            member = member,
            memberMeals = 55.0,
            mealRate = 75.0,
            paidAmount = 3000.0
        )

        assertEquals(4125.0, bill.mealCost, 0.01)
        assertEquals(3000.0, bill.paidAmount, 0.01)
        assertEquals(1125.0, bill.dueAmount, 0.01)
        assertEquals(0.0, bill.surplusAmount, 0.01)
    }

    @Test
    fun testMemberBillWithSurplus() {
        val member = Member(id = "m2", name = "Karim", role = UserRole.MEMBER)
        val bill = CalculationEngine.calculateMemberBill(
            member = member,
            memberMeals = 40.0,
            mealRate = 75.0,
            paidAmount = 3500.0
        )

        assertEquals(3000.0, bill.mealCost, 0.01)
        assertEquals(3500.0, bill.paidAmount, 0.01)
        assertEquals(0.0, bill.dueAmount, 0.01)
        assertEquals(500.0, bill.surplusAmount, 0.01)
    }

    @Test
    fun testComputeDashboardSummary() {
        val members = listOf(
            Member(id = "m1", name = "Rahim", role = UserRole.ADMIN),
            Member(id = "m2", name = "Karim", role = UserRole.MEMBER)
        )
        val meals = listOf(
            MealEntry(memberId = "m1", total = 50.0),
            MealEntry(memberId = "m2", total = 50.0)
        )
        val expenses = listOf(
            Expense(amount = 8000.0, category = ExpenseCategory.GROCERY)
        )
        val payments = listOf(
            Payment(memberId = "m1", amount = 4000.0),
            Payment(memberId = "m2", amount = 3000.0)
        )

        val summary = CalculationEngine.computeDashboardSummary(
            currentMemberId = "m1",
            members = members,
            meals = meals,
            expenses = expenses,
            payments = payments
        )

        assertEquals(100.0, summary.totalMeals, 0.001)
        assertEquals(8000.0, summary.totalExpense, 0.001)
        assertEquals(80.0, summary.mealRate, 0.001)
        assertEquals(2, summary.memberCount)
        assertEquals(50.0, summary.myMeals, 0.001)
        assertEquals(4000.0, summary.myMealCost, 0.01)
        assertEquals(4000.0, summary.myPaid, 0.01)
        assertEquals(0.0, summary.myDue, 0.01)
    }

    @Test
    fun testMealFormatting() {
        assertEquals("2.5", CalculationEngine.formatMeals(2.5))
        assertEquals("3", CalculationEngine.formatMeals(3.0))
        assertEquals("0.5", CalculationEngine.formatMeals(0.5))
    }
}
