package com.dur1al.os10test.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * La v21 se publicó con exportSchema = false, así que no hay JSON de esquema para
 * MigrationTestHelper: se recrea a mano con el SQL que generaba Room en esa versión.
 */
@RunWith(AndroidJUnit4::class)
class QuizDatabaseMigrationTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val dbName = "migration-test.db"

    @Before
    fun setUp() {
        context.deleteDatabase(dbName)
    }

    @After
    fun tearDown() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun migrate21To22_keepsHistoryAndStats() = runBlocking {
        createVersion21Database()

        val database = Room.databaseBuilder(context, QuizDatabase::class.java, dbName)
            .addMigrations(*QuizDatabase.MIGRATIONS)
            .build()
        try {
            val dao = database.quizDao()
            // Abrir fuerza la migración y la validación del esquema contra las entidades
            assertEquals(2, dao.getQuestionCount())

            val os10Attempts = dao.observeRecentAttempts("OS10").first()
            val cctvAttempts = dao.observeRecentAttempts("CCTV").first()
            assertEquals(listOf("Examen OS-10"), os10Attempts.map { it.mode })
            assertEquals(listOf("Práctica CCTV"), cctvAttempts.map { it.mode })

            val failed = dao.observeMostFailedQuestions(cctv = false).first()
            assertEquals(1, failed.size)
            assertEquals(3, failed.first().timesFailed)
            assertEquals(0L, failed.first().lastAnsweredAt)
        } finally {
            database.close()
        }
    }

    private fun createVersion21Database() {
        val db = SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath(dbName).apply { parentFile?.mkdirs() }, null)
        db.execSQL("CREATE TABLE IF NOT EXISTS `questions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `text` TEXT NOT NULL, `isTrue` INTEGER NOT NULL, `explanation` TEXT NOT NULL, `legalReference` TEXT NOT NULL, `module` TEXT NOT NULL, `timesFailed` INTEGER NOT NULL, `timesCorrect` INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS `glossary` (`term` TEXT NOT NULL, `definition` TEXT NOT NULL, `category` TEXT NOT NULL, PRIMARY KEY(`term`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `quiz_progress` (`id` INTEGER NOT NULL, `currentQuestionIndex` INTEGER NOT NULL, `score` INTEGER NOT NULL, `totalQuestions` INTEGER NOT NULL, `isGameOver` INTEGER NOT NULL, PRIMARY KEY(`id`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `quiz_attempts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `date` INTEGER NOT NULL, `score` INTEGER NOT NULL, `totalQuestions` INTEGER NOT NULL, `mode` TEXT NOT NULL)")

        db.execSQL("INSERT INTO questions VALUES (1, 'Pregunta OS-10', 1, 'Explicación', 'Ley N° 21.659', 'MÓDULO 1', 3, 1)")
        db.execSQL("INSERT INTO questions VALUES (2, 'Pregunta CCTV', 0, 'Explicación', '', 'CCTV', 0, 0)")
        db.execSQL("INSERT INTO quiz_attempts (date, score, totalQuestions, mode) VALUES (1000, 40, 60, 'Examen OS-10')")
        db.execSQL("INSERT INTO quiz_attempts (date, score, totalQuestions, mode) VALUES (2000, 10, 15, 'Práctica CCTV')")
        db.version = 21
        db.close()
    }
}
