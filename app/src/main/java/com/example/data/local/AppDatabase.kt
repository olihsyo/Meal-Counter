package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.ExpenseDao
import com.example.data.local.dao.MealDao
import com.example.data.local.dao.MemberDao
import com.example.data.local.dao.MessDao
import com.example.data.local.dao.PaymentDao
import com.example.data.local.entity.ExpenseEntity
import com.example.data.local.entity.MealEntity
import com.example.data.local.entity.MemberEntity
import com.example.data.local.entity.MessEntity
import com.example.data.local.entity.PaymentEntity

@Database(
    entities = [
        MessEntity::class,
        MemberEntity::class,
        MealEntity::class,
        ExpenseEntity::class,
        PaymentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messDao(): MessDao
    abstract fun memberDao(): MemberDao
    abstract fun mealDao(): MealDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun paymentDao(): PaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meal_counter_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
