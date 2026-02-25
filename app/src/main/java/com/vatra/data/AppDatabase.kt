package com.vatra.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.vatra.content.ContentLoader

@Database(entities = [Noun::class, Lesson::class, WordProgress::class, Verb::class], version = 8) // Bump version
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun nounDao(): NounDao
    abstract fun lessonDao(): LessonDao
    abstract fun wordProgressDao(): WordProgressDao
    abstract fun verbDao(): VerbDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "vatra_database"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        ContentLoader(context).loadInitialContent()
                    }
                })
                .addTypeConverter(Converters())
                .fallbackToDestructiveMigration() // Not for production!
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
