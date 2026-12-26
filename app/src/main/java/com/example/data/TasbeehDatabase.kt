package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DuroodProgressEntity::class,
        CountHistoryEntity::class,
        DailyStatsEntity::class,
        AppPreferenceEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TasbeehDatabase : RoomDatabase() {
    abstract fun tasbeehDao(): TasbeehDao

    companion object {
        @Volatile
        private var INSTANCE: TasbeehDatabase? = null

        fun getInstance(context: Context): TasbeehDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TasbeehDatabase::class.java,
                    "durood_o_tasbeeh.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
