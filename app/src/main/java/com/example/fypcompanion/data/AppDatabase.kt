package com.example.fypcompanion.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Project::class,
        Objective::class,
        Milestone::class,
        Meeting::class,
        ActionPoint::class,
        Note::class,
        Risk::class,
        Resource::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun objectiveDao(): ObjectiveDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun meetingDao(): MeetingDao
    abstract fun actionPointDao(): ActionPointDao
    abstract fun noteDao(): NoteDao
    abstract fun riskDao(): RiskDao
    abstract fun resourceDao(): ResourceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "fyp_companion.db"
                ).build().also { INSTANCE = it }
            }
    }
}
