package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [UserProfileEntity::class, PetEntity::class, EggEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(PuffleTypeConverters::class)
abstract class PuffleDatabase : RoomDatabase() {
    abstract fun puffleDao(): PuffleDao

    companion object {
        @Volatile
        private var INSTANCE: PuffleDatabase? = null

        fun getInstance(context: Context): PuffleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PuffleDatabase::class.java,
                    "puffle_hollow.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
