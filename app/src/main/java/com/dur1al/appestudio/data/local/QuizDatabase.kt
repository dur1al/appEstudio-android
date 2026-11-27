/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.local

import android.content.Context
import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.migration.Migration
import com.dur1al.appestudio.domain.model.ModuleStat
import kotlinx.coroutines.flow.Flow

@Keep
@Entity(tableName = "questions", indices = [Index("program", "module")])
data class QuestionEntity(
    // El id viene del JSON (estable entre versiones de contenido) para no perder estadísticas
    @PrimaryKey val id: Int,
    val program: String,
    val module: String,
    val text: String,
    val isTrue: Boolean,
    val explanation: String,
    val reference: String = "",
    val timesFailed: Int = 0,
    val timesCorrect: Int = 0,
    @ColumnInfo(defaultValue = "0") val lastAnsweredAt: Long = 0,
)

@Keep
@Entity(tableName = "quiz_attempts", indices = [Index("program")])
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    /** Instante de término en epoch millis, desde [com.dur1al.appestudio.util.TimeSource]. */
    val date: Long,
    val score: Int,
    val totalQuestions: Int,
    /** Etiqueta visible: "Examen", "Práctica libre", "Área · Redes"... */
    val label: String,
    /** id del programa; el historial se filtra por esta columna. */
    val program: String,
)

/** Cantidad de preguntas por área (para armar exámenes balanceados). */
data class ModuleCount(
    val module: String,
    val count: Int,
)

@Dao
interface QuizDao {
    // --- Preguntas ---

    @Query("SELECT module, COUNT(*) AS count FROM questions WHERE program = :program GROUP BY module")
    suspend fun getModuleCounts(program: String): List<ModuleCount>

    @Query("SELECT * FROM questions WHERE program = :program AND isTrue = :isTrue ORDER BY RANDOM() LIMIT :count")
    suspend fun getRandomQuestionsByAnswer(count: Int, program: String, isTrue: Boolean): List<QuestionEntity>

    @Query(
        "SELECT * FROM questions WHERE program = :program AND module = :module AND isTrue = :isTrue ORDER BY RANDOM() LIMIT :count",
    )
    suspend fun getRandomQuestionsByModuleAndAnswer(
        count: Int,
        program: String,
        module: String,
        isTrue: Boolean,
    ): List<QuestionEntity>

    /**
     * Repaso de errores: preguntas con más fallos que aciertos. Primero las de mayor saldo
     * negativo y, a igualdad, las que hace más tiempo no se responden.
     */
    @Query(
        "SELECT * FROM questions WHERE program = :program AND timesFailed > timesCorrect " +
            "ORDER BY (timesFailed - timesCorrect) DESC, lastAnsweredAt ASC LIMIT :count",
    )
    suspend fun getReviewQuestions(count: Int, program: String): List<QuestionEntity>

    @Query("SELECT count(*) FROM questions WHERE program = :program AND timesFailed > timesCorrect")
    fun observeReviewCount(program: String): Flow<Int>

    /** Llamar con listas de hasta ContentSeeder.SQLITE_SAFE_BATCH ids. */
    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getQuestionsByIds(ids: List<Int>): List<QuestionEntity>

    @Query(
        "UPDATE questions SET timesCorrect = timesCorrect + :correct, timesFailed = timesFailed + :failed, lastAnsweredAt = :answeredAt WHERE id = :id",
    )
    suspend fun recordAnswer(
        id: Int,
        correct: Int,
        failed: Int,
        answeredAt: Long,
    )

    @Query("SELECT count(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Query("SELECT count(*) FROM questions WHERE program = :program")
    suspend fun getQuestionCount(program: String): Int

    @Query("SELECT count(*) FROM questions WHERE program = :program")
    fun observeQuestionCount(program: String): Flow<Int>

    @Query("SELECT * FROM questions WHERE program = :program AND timesFailed > 0 ORDER BY timesFailed DESC LIMIT 10")
    fun observeMostFailedQuestions(program: String): Flow<List<QuestionEntity>>

    @Query(
        "SELECT module, COUNT(*) AS total, SUM(CASE WHEN timesCorrect + timesFailed > 0 THEN 1 ELSE 0 END) AS seen, " +
            "SUM(timesCorrect) AS correct, SUM(timesFailed) AS failed FROM questions WHERE program = :program GROUP BY module",
    )
    fun observeModuleStats(program: String): Flow<List<ModuleStat>>

    // --- Sincronización de contenido (ver ContentSeeder) ---

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestionsIgnoringExisting(questions: List<QuestionEntity>)

    /** Actualiza el contenido sin tocar las estadísticas del usuario. */
    @Query(
        "UPDATE questions SET program = :program, module = :module, text = :text, isTrue = :isTrue, " +
            "explanation = :explanation, reference = :reference WHERE id = :id",
    )
    suspend fun updateQuestionContent(
        id: Int,
        program: String,
        module: String,
        text: String,
        isTrue: Boolean,
        explanation: String,
        reference: String,
    )

    @Query("SELECT id FROM questions")
    suspend fun getAllQuestionIds(): List<Int>

    /** Llamar con listas de hasta ContentSeeder.SQLITE_SAFE_BATCH ids. */
    @Query("DELETE FROM questions WHERE id IN (:ids)")
    suspend fun deleteQuestionsByIds(ids: List<Int>)

    // --- Glosario ---

    @Query("SELECT * FROM glossary ORDER BY term ASC")
    suspend fun getAllGlossary(): List<GlossaryEntity>

    @Query("SELECT count(*) FROM glossary")
    suspend fun getGlossaryCount(): Int

    @Query("DELETE FROM glossary")
    suspend fun clearGlossary()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGlossary(terms: List<GlossaryEntity>)

    // --- Intentos ---

    @Insert
    suspend fun insertAttempt(attempt: QuizAttempt)

    @Query("SELECT * FROM quiz_attempts WHERE program = :program ORDER BY date DESC LIMIT 20")
    fun observeRecentAttempts(program: String): Flow<List<QuizAttempt>>

    @Query("SELECT AVG(CAST(score AS FLOAT) / totalQuestions) * 100 FROM quiz_attempts WHERE totalQuestions > 0 AND program = :program")
    fun observeAverageScore(program: String): Flow<Float?>

    // --- Reinicio de progreso (usado desde Ajustes) ---

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearAttempts()

    @Query("UPDATE questions SET timesFailed = 0, timesCorrect = 0, lastAnsweredAt = 0")
    suspend fun resetQuestionStats()

    @Transaction
    suspend fun resetProgress() {
        clearAttempts()
        resetQuestionStats()
    }
}

@Database(
    entities = [QuestionEntity::class, GlossaryEntity::class, QuizAttempt::class],
    version = QuizDatabase.VERSION,
    exportSchema = true,
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao

    companion object {
        /**
         * Esquema inicial de App Estudio. Cada cambio de `@Entity` sube esta versión, exporta el
         * JSON en app/schemas/, agrega su [Migration] a [MIGRATIONS] y un test instrumentado.
         */
        const val VERSION = 1
        const val NAME = "app_estudio.db"

        val MIGRATIONS: Array<Migration> = emptyArray()

        fun build(context: Context): QuizDatabase = Room.databaseBuilder(context.applicationContext, QuizDatabase::class.java, NAME)
            .addMigrations(*MIGRATIONS)
            .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
            .build()
    }
}
