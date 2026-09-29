package com.example.engine

import com.example.data.model.BillSummary
import com.example.data.model.Expense
import com.example.data.model.MealEntry
import com.example.data.model.Member
import com.example.data.model.MessDashboardSummary
import com.example.data.model.Payment
import java.math.BigDecimal
import java.math.RoundingMode

object CalculationEngine {

    /**
     * Calculates meal rate with precision.
     * Meal Rate = Total Expense / Total Meals
     * Returns 0.0 if totalMeals <= 0.
     */
    fun calculateMealRate(totalExpense: Double, totalMeals: Double): Double {
        if (totalMeals <= 0.0 || totalExpense <= 0.0) return 0.0
        val expenseBd = BigDecimal.valueOf(totalExpense)
        val mealsBd = BigDecimal.valueOf(totalMeals)
        return expenseBd.divide(mealsBd, 4, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Calculate meal cost: Member Meals * Meal Rate
     */
    fun calculateMealCost(memberMeals: Double, mealRate: Double): Double {
        if (memberMeals <= 0.0 || mealRate <= 0.0) return 0.0
        val mealsBd = BigDecimal.valueOf(memberMeals)
        val rateBd = BigDecimal.valueOf(mealRate)
        return mealsBd.multiply(rateBd).setScale(2, RoundingMode.HALF_UP).toDouble()
    }

    /**
     * Calculates single member bill given meals, meal rate, and deposits.
     */
    fun calculateMemberBill(
        member: Member,
        memberMeals: Double,
        mealRate: Double,
        paidAmount: Double
    ): BillSummary {
        val mealCost = calculateMealCost(memberMeals, mealRate)
        val costBd = BigDecimal.valueOf(mealCost)
        val paidBd = BigDecimal.valueOf(paidAmount)

        val difference = costBd.subtract(paidBd)
        val dueAmount = if (difference > BigDecimal.ZERO) difference.setScale(2, RoundingMode.HALF_UP).toDouble() else 0.0
        val surplusAmount = if (difference < BigDecimal.ZERO) difference.abs().setScale(2, RoundingMode.HALF_UP).toDouble() else 0.0

        return BillSummary(
            memberId = member.id,
            memberName = member.name,
            role = member.role,
            totalMeals = memberMeals,
            mealRate = mealRate,
            mealCost = mealCost,
            paidAmount = paidAmount,
            dueAmount = dueAmount,
            surplusAmount = surplusAmount
        )
    }

    /**
     * Compiles bills for all members in the mess.
     */
    fun generateAllMemberBills(
        members: List<Member>,
        meals: List<MealEntry>,
        expenses: List<Expense>,
        payments: List<Payment>
    ): List<BillSummary> {
        val totalMeals = meals.sumOf { it.total }
        val totalExpense = expenses.sumOf { it.amount }
        val mealRate = calculateMealRate(totalExpense, totalMeals)

        // Member meals map
        val memberMealsMap = meals.groupBy { it.memberId }
            .mapValues { entry -> entry.value.sumOf { it.total } }

        // Member payments map
        val memberPaymentsMap = payments.groupBy { it.memberId }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        return members.map { member ->
            val memberMeals = memberMealsMap[member.id] ?: 0.0
            val memberPaid = memberPaymentsMap[member.id] ?: 0.0
            calculateMemberBill(
                member = member,
                memberMeals = memberMeals,
                mealRate = mealRate,
                paidAmount = memberPaid
            )
        }
    }

    /**
     * Computes the top-level dashboard summary.
     */
    fun computeDashboardSummary(
        currentMemberId: String?,
        members: List<Member>,
        meals: List<MealEntry>,
        expenses: List<Expense>,
        payments: List<Payment>
    ): MessDashboardSummary {
        val totalMeals = meals.sumOf { it.total }
        val totalExpense = expenses.sumOf { it.amount }
        val mealRate = calculateMealRate(totalExpense, totalMeals)

        val myMeals = if (!currentMemberId.isNullOrEmpty()) {
            meals.filter { it.memberId == currentMemberId }.sumOf { it.total }
        } else 0.0

        val myPaid = if (!currentMemberId.isNullOrEmpty()) {
            payments.filter { it.memberId == currentMemberId }.sumOf { it.amount }
        } else 0.0

        val myCost = calculateMealCost(myMeals, mealRate)
        val costBd = BigDecimal.valueOf(myCost)
        val paidBd = BigDecimal.valueOf(myPaid)
        val diff = costBd.subtract(paidBd)

        val myDue = if (diff > BigDecimal.ZERO) diff.setScale(2, RoundingMode.HALF_UP).toDouble() else 0.0
        val mySurplus = if (diff < BigDecimal.ZERO) diff.abs().setScale(2, RoundingMode.HALF_UP).toDouble() else 0.0

        return MessDashboardSummary(
            totalMeals = totalMeals,
            totalExpense = totalExpense,
            mealRate = mealRate,
            memberCount = members.size,
            myMeals = myMeals,
            myMealCost = myCost,
            myPaid = myPaid,
            myDue = myDue,
            mySurplus = mySurplus
        )
    }

    /**
     * Format currency amount for display
     */
    fun formatAmount(currency: String, amount: Double): String {
        return String.format("%s%.2f", currency, amount)
    }

    fun formatMeals(meals: Double): String {
        return if (meals % 1.0 == 0.0) {
            String.format("%.0f", meals)
        } else {
            String.format("%.1f", meals)
        }
    }
}
