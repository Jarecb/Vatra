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

@Database(entities = [Noun::class, Lesson::class, WordProgress::class, Verb::class], version = 7) // Bump version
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
                        // Pre-populate the database
                        CoroutineScope(Dispatchers.IO).launch {
                            val nounDao = getDatabase(context).nounDao()
                            val lessonDao = getDatabase(context).lessonDao()
                            val verbDao = getDatabase(context).verbDao()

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
                                    gender = Gender.FEMININE,
                                    exampleSentences = listOf("Fata citește o carte.")
                                )
                            )

                            lessonDao.insert(
                                Lesson(
                                    title = "Lesson 1: Common Feminine Nouns",
                                    description = "An introduction to common feminine nouns in Romanian.",
                                    lessonType = LessonType.NOUN,
                                    wordIds = listOf(1)
                                )
                            )

                            verbDao.insert(
                                Verb(
                                    infinitive = "a fi",
                                    presentIndicative = mapOf(
                                        Person.FIRST to mapOf(NumberEnum.SINGULAR to "sunt"),
                                        Person.SECOND to mapOf(NumberEnum.SINGULAR to "ești"),
                                        Person.THIRD to mapOf(NumberEnum.SINGULAR to "este")
                                    ),
                                    exampleSentences = listOf("Eu sunt student.")
                                )
                            )
                            verbDao.insert(
                                Verb(
                                    infinitive = "a avea",
                                    presentIndicative = mapOf(
                                        Person.FIRST to mapOf(NumberEnum.SINGULAR to "am"),
                                        Person.SECOND to mapOf(NumberEnum.SINGULAR to "ai"),
                                        Person.THIRD to mapOf(NumberEnum.SINGULAR to "are")
                                    ),
                                    exampleSentences = listOf("Eu am o mașină.")
                                )
                            )

                            lessonDao.insert(
                                Lesson(
                                    title = "Lesson 2: Basic Verb Conjugation",
                                    description = "Learn the present tense of the verb \"a fi\".",
                                    lessonType = LessonType.VERB,
                                    wordIds = listOf(1)
                                )
                            )
                            lessonDao.insert(
                                Lesson(
                                    title = "Lesson 3: The Verb 'a avea'",
                                    description = "Learn the present tense of the verb \"a avea\".",
                                    lessonType = LessonType.VERB,
                                    wordIds = listOf(2)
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
