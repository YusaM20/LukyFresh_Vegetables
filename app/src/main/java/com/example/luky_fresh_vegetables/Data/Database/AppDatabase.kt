package com.example.luky_fresh_vegetables.Data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.luky_fresh_vegetables.Data.Dao.UserDao
import com.example.luky_fresh_vegetables.Data.Dao.BarangDao
import com.example.luky_fresh_vegetables.Data.Dao.PesananDao
import com.example.luky_fresh_vegetables.Data.Entity.User
import com.example.luky_fresh_vegetables.Data.Entity.Barang
import com.example.luky_fresh_vegetables.Data.Entity.Pesanan
import com.example.luky_fresh_vegetables.Data.Entity.PesananDetail
import com.example.luky_fresh_vegetables.Data.Entity.PesananMaster

@Database(
    entities = [User::class, Barang::class, Pesanan::class, PesananMaster::class, PesananDetail::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun barangDao(): BarangDao
    abstract fun pesananDao(): PesananDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )

                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

