package com.dur1al.os10test.data.local

import androidx.annotation.Keep
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Keep
@Entity(tableName = "questions", indices = [Index("module")])
data class QuestionEntity(
    // El id viene del JSON (estable entre versiones de contenido) para no perder estadísticas
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val isTrue: Boolean,
    val explanation: String,
    val legalReference: String = "",
    val module: String = "",
    val timesFailed: Int = 0,
    val timesCorrect: Int = 0,
    @ColumnInfo(defaultValue = "0") val lastAnsweredAt: Long = 0
)

@Keep
@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long = System.currentTimeMillis(),
    val score: Int,
    val totalQuestions: Int,
    /** Etiqueta visible ("Examen OS-10", "Repaso CCTV"...). */
    val mode: String,
    /** [com.dur1al.os10test.domain.model.AppMode] como texto; se usa para filtrar. */
    @ColumnInfo(defaultValue = "OS10") val appMode: String = "OS10"
)

/** Cantidad de preguntas por módulo (para armar exámenes balanceados). */
data class ModuleCount(val module: String, val count: Int)

/** Resumen de dominio por módulo temático. */
data class ModuleStat(
    val module: String,
    val total: Int,
    val seen: Int,
    val correct: Int,
    val failed: Int
)

@Dao
interface QuizDao {
    // --- Preguntas ---

    @Query("SELECT module, COUNT(*) AS count FROM questions WHERE (:cctv AND module = 'CCTV') OR (NOT :cctv AND module != 'CCTV') GROUP BY module")
    suspend fun getModuleCounts(cctv: Boolean): List<ModuleCount>

    @Query("SELECT * FROM questions WHERE module = :module ORDER BY RANDOM() LIMIT :count")
    suspend fun getRandomQuestionsByModule(count: Int, module: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE ((:cctv AND module = 'CCTV') OR (NOT :cctv AND module != 'CCTV')) AND isTrue = :isTrue ORDER BY RANDOM() LIMIT :count")
    suspend fun getRandomQuestionsByAnswer(count: Int, cctv: Boolean, isTrue: Boolean): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE module = :module AND isTrue = :isTrue ORDER BY RANDOM() LIMIT :count")
    suspend fun getRandomQuestionsByModuleAndAnswer(count: Int, module: String, isTrue: Boolean): List<QuestionEntity>

    /**
     * Repaso de errores: preguntas con más fallos que aciertos. Primero las de mayor saldo
     * negativo y, a igualdad, las que hace más tiempo no se responden.
     */
    @Query(
        "SELECT * FROM questions WHERE ((:cctv AND module = 'CCTV') OR (NOT :cctv AND module != 'CCTV')) " +
            "AND timesFailed > timesCorrect ORDER BY (timesFailed - timesCorrect) DESC, lastAnsweredAt ASC LIMIT :count"
    )
    suspend fun getReviewQuestions(count: Int, cctv: Boolean): List<QuestionEntity>

    @Query("SELECT count(*) FROM questions WHERE ((:cctv AND module = 'CCTV') OR (NOT :cctv AND module != 'CCTV')) AND timesFailed > timesCorrect")
    fun observeReviewCount(cctv: Boolean): Flow<Int>

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getQuestionsByIds(ids: List<Int>): List<QuestionEntity>

    @Query("UPDATE questions SET timesCorrect = timesCorrect + :correct, timesFailed = timesFailed + :failed, lastAnsweredAt = :answeredAt WHERE id = :id")
    suspend fun recordAnswer(id: Int, correct: Int, failed: Int, answeredAt: Long)

    @Query("SELECT count(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Query("SELECT count(*) FROM questions WHERE (:cctv AND module = 'CCTV') OR (NOT :cctv AND module != 'CCTV')")
    suspend fun getQuestionCount(cctv: Boolean): Int

    @Query("SELECT * FROM questions WHERE ((:cctv AND module = 'CCTV') OR (NOT :cctv AND module != 'CCTV')) AND timesFailed > 0 ORDER BY timesFailed DESC LIMIT 10")
    fun observeMostFailedQuestions(cctv: Boolean): Flow<List<QuestionEntity>>

    @Query(
        "SELECT module, COUNT(*) AS total, SUM(CASE WHEN timesCorrect + timesFailed > 0 THEN 1 ELSE 0 END) AS seen, " +
            "SUM(timesCorrect) AS correct, SUM(timesFailed) AS failed FROM questions GROUP BY module"
    )
    fun observeModuleStats(): Flow<List<ModuleStat>>

    // --- Sincronización de contenido (ver ContentSeeder) ---

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestionsIgnoringExisting(questions: List<QuestionEntity>)

    /** Actualiza el contenido sin tocar las estadísticas del usuario. */
    @Query("UPDATE questions SET text = :text, isTrue = :isTrue, explanation = :explanation, legalReference = :legalReference, module = :module WHERE id = :id")
    suspend fun updateQuestionContent(id: Int, text: String, isTrue: Boolean, explanation: String, legalReference: String, module: String)

    @Query("DELETE FROM questions WHERE id NOT IN (:ids)")
    suspend fun deleteQuestionsNotIn(ids: List<Int>)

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

    @Query("SELECT * FROM quiz_attempts WHERE appMode = :appMode ORDER BY date DESC LIMIT 20")
    fun observeRecentAttempts(appMode: String): Flow<List<QuizAttempt>>

    @Query("SELECT AVG(CAST(score AS FLOAT) / totalQuestions) * 100 FROM quiz_attempts WHERE totalQuestions > 0 AND appMode = :appMode")
    fun observeAverageScore(appMode: String): Flow<Float?>

    // --- Reinicio de progreso (usado desde Ajustes) ---

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearAttempts()

    @Query("UPDATE questions SET timesFailed = 0, timesCorrect = 0, lastAnsweredAt = 0")
    suspend fun resetQuestionStats()
}

@Database(
    entities = [QuestionEntity::class, GlossaryEntity::class, QuizAttempt::class],
    version = QuizDatabase.VERSION,
    exportSchema = true
)
abstract class QuizDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao

    companion object {
        const val VERSION = 22
        const val NAME = "quiz_database"

        /**
         * v21 → v22: conserva historial y estadísticas.
         * - questions.lastAnsweredAt para el repaso de errores, e índice por módulo.
         * - quiz_attempts.appMode para filtrar por modo sin depender del texto de la etiqueta.
         * - Se elimina la tabla quiz_progress, que nunca se usó.
         */
        val MIGRATION_21_22 = object : Migration(21, 22) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE questions ADD COLUMN lastAnsweredAt INTEGER NOT NULL DEFAULT 0")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_questions_module ON questions (module)")
                db.execSQL("ALTER TABLE quiz_attempts ADD COLUMN appMode TEXT NOT NULL DEFAULT 'OS10'")
                db.execSQL("UPDATE quiz_attempts SET appMode = CASE WHEN mode LIKE '%CCTV%' THEN 'CCTV' ELSE 'OS10' END")
                db.execSQL("DROP TABLE IF EXISTS quiz_progress")
            }
        }

        val MIGRATIONS = arrayOf(MIGRATION_21_22)

        /** Versiones publicadas antes de que existieran migraciones: se recrean desde cero. */
        val LEGACY_VERSIONS = (1..20).toList().toIntArray()

        fun build(context: android.content.Context): QuizDatabase =
            Room.databaseBuilder(context.applicationContext, QuizDatabase::class.java, NAME)
                .addMigrations(*MIGRATIONS)
                .fallbackToDestructiveMigrationFrom(dropAllTables = true, *LEGACY_VERSIONS)
                .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)
                .build()
    }
}
