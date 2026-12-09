package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        RoadmapEntity::class,
        StageEntity::class,
        TopicEntity::class,
        SubtopicEntity::class,
        GuidanceStepEntity::class,
        RoadmapGuidanceEntity::class,
        RoadmapResourceEntity::class,
        DailyFocusTaskEntity::class,
        MilestoneEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CompassDatabase : RoomDatabase() {
    abstract fun compassDao(): CompassDao

    companion object {
        @Volatile
        private var INSTANCE: CompassDatabase? = null

        fun getInstance(context: Context): CompassDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CompassDatabase::class.java,
                    "compass_ed_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
