package com.example.nosugar30.data.local.database



import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.nosugar30.data.local.dao.ChallengeDao
import com.example.nosugar30.data.local.model.DayProgress
import com.example.nosugar30.data.local.model.Motivation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [DayProgress::class, Motivation::class], version = 1)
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
                    .addCallback(DatabaseCallback(context))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.challengeDao())
                }
            }
        }

        suspend fun populateDatabase(challengeDao: ChallengeDao) {
            // Pre-populate 30 days
            val days = (1..30).map { DayProgress(dayNumber = it, isSugarFree = null) }
            days.forEach { challengeDao.upsertDayProgress(it) }

            // Add a default motivation
            challengeDao.upsertMotivation(
                Motivation(text = "Your future self will thank you.")
            )
        }
    }
}