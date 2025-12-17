package com.hust.smart_locker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hust.smart_locker.data.models.History
import com.hust.smart_locker.data.models.Locker
import com.hust.smart_locker.data.models.Notification
import com.hust.smart_locker.data.models.User

@Database(entities = [User::class, Locker::class, Notification::class, History::class], version = 11, exportSchema = false)
abstract class SmartLockerDB: RoomDatabase() {

    abstract fun dao(): Dao

    companion object {
        @Volatile
        private var INSTANCE: SmartLockerDB? = null

        @Synchronized
        fun getInstance(context: Context): SmartLockerDB {
            val tempInstance = INSTANCE
            if (tempInstance != null) {
                return tempInstance
            }
            synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SmartLockerDB::class.java,
                    "smart_locker_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                return instance
            }
        }
    }
}