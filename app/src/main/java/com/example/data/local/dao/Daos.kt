package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.MealEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.MessEntity
import com.example.data.local.entity.PaymentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessDao {
    @Query("SELECT * FROM messes WHERE id = :id LIMIT 1")
    fun getMessById(id: String): Flow<MessEntity?>

    @Query("SELECT * FROM messes ORDER BY createdAt DESC")
    fun getAllMesses(): Flow<List<MessEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMess(mess: MessEntity)

    @Update
    suspend fun updateMess(mess: MessEntity)
}

@Dao
interface MemberDao {
    @Query("SELECT * FROM members WHERE messId = :messId ORDER BY name ASC")
    fun getMembersByMess(messId: String): Flow<List<MemberEntity>>

    @Query("SELECT * FROM members WHERE id = :id LIMIT 1")
    suspend fun getMemberById(id: String): MemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<MemberEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MemberEntity)

    @Query("DELETE FROM members WHERE id = :id")
    suspend fun deleteMember(id: String)
}

@Dao
interface MealDao {
    @Query("SELECT * FROM meals WHERE messId = :messId ORDER BY dateStr DESC")
    fun getMealsByMess(messId: String): Flow<List<MealEntity>>

    @Query("SELECT * FROM meals WHERE messId = :messId AND dateStr = :dateStr")
    fun getMealsByDate(messId: String, dateStr: String): Flow<List<MealEntity>>

    @Query("SELECT * FROM meals WHERE messId = :messId AND memberId = :memberId ORDER BY dateStr DESC")
    fun getMealsByMember(messId: String, memberId: String): Flow<List<MealEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<MealEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntity)

    @Query("DELETE FROM meals WHERE id = :id")
    suspend fun deleteMeal(id: String)
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE messId = :messId ORDER BY dateStr DESC")
    fun getExpensesByMess(messId: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: String)
}

@Dao
interface PaymentDao {
    @Query("SELECT * FROM payments WHERE messId = :messId ORDER BY dateStr DESC")
    fun getPaymentsByMess(messId: String): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments WHERE messId = :messId AND memberId = :memberId ORDER BY dateStr DESC")
    fun getPaymentsByMember(messId: String, memberId: String): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deletePayment(id: String)
}
