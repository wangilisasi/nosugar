package com.example.nosugar30.data.local.database



import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.nosugar30.data.local.dao.ChallengeDao
import com.example.nosugar30.data.local.model.Challenge
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.local.model.Motivation

@Database(entities = [Challenge::class, DayProgress::class, Motivation::class], version = 2) // Version bump
@TypeConverters(DateConverter::class)
abstract class ChallengeDatabase : RoomDatabase() {

    abstract fun challengeDao(): ChallengeDao

    companion object {
        @Volatile
        private var INSTANCE: ChallengeDatabase? = null

        fun getDatabase(context: Context): ChallengeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChallengeDatabase::class.java,
                    "challenge_database"
                )
                    .fallbackToDestructiveMigration() // For simplicity in this example
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}