package com.vatra.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Noun::class, Lesson::class, WordProgress::class], version = 2) // Bump version
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun nounDao(): NounDao
    abstract fun lessonDao(): LessonDao
    abstract fun wordProgressDao(): WordProgressDao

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
                        // Pre-populate the database
                        CoroutineScope(Dispatchers.IO).launch {
                            val nounDao = getDatabase(context).nounDao()
                            val lessonDao = getDatabase(context).lessonDao()

                            nounDao.insert(
                                Noun(
                                    forms = mapOf(
                                        CaseEnum.NOMINATIVE to mapOf(
                                            NumberEnum.SINGULAR to "fată",
                                            NumberEnum.PLURAL to "fete"
                                        ),
                                        CaseEnum.GENITIVE to mapOf(
                                            NumberEnum.SINGULAR to "fetei",
                                            NumberEnum.PLURAL to "fetelor"
                                        )
                                    ),
                                    gender = Gender.FEMININE
                                )
                            )

                            lessonDao.insert(
                                Lesson(
                                    title = "Lesson 1: Common Feminine Nouns",
                                    description = "An introduction to common feminine nouns in Romanian.",
                                    nounIds = listOf(1)
                                )
                            )
                        }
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
