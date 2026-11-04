package com.dur1al.os10test.content

import com.dur1al.os10test.data.local.ContentSeeder
import com.dur1al.os10test.data.local.GlossaryDto
import com.dur1al.os10test.data.local.QuestionBankDto
import com.dur1al.os10test.domain.model.AppMode
import com.dur1al.os10test.domain.model.ExamRules
import com.dur1al.os10test.domain.model.StudyModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Valida los assets de contenido antes de publicar: un error aquí (id repetido, módulo mal
 * escrito) rompería la sincronización por id o el progreso por área en los teléfonos.
 */
class QuestionBankTest {

    private val bank: QuestionBankDto by lazy {
        ContentSeeder.json.decodeFromString(asset(ContentSeeder.QUESTIONS_ASSET).readText())
    }

    private val glossary: List<GlossaryDto> by lazy {
        ContentSeeder.json.decodeFromString(asset(ContentSeeder.GLOSSARY_ASSET).readText())
    }

    // Los tests JVM de Android se ejecutan con el módulo app/ como directorio de trabajo
    private fun asset(name: String) = File("src/main/assets/$name")

    @Test
    fun `ids son positivos y unicos`() {
        val ids = bank.questions.map { it.id }
        assertTrue(ids.all { it > 0 })
        assertEquals("ids repetidos: ${ids.groupingBy { it }.eachCount().filterValues { it > 1 }.keys}", ids.size, ids.toSet().size)
    }

    @Test
    fun `no hay enunciados repetidos`() {
        val repeated = bank.questions.groupingBy { it.text.normalized() }.eachCount().filterValues { it > 1 }
        assertTrue("enunciados repetidos: ${repeated.keys}", repeated.isEmpty())
    }

    @Test
    fun `todo modulo pertenece a StudyModule`() {
        val unknown = bank.questions.filter { StudyModule.fromCode(it.module) == null }
        assertTrue("módulos desconocidos: ${unknown.map { it.id to it.module }}", unknown.isEmpty())
    }

    @Test
    fun `toda pregunta tiene enunciado y explicacion`() {
        val incomplete = bank.questions.filter { it.text.isBlank() || it.explanation.isBlank() }
        assertTrue("sin texto o explicación: ${incomplete.map { it.id }}", incomplete.isEmpty())
    }

    @Test
    fun `la explicacion no repite el veredicto`() {
        // La pantalla ya muestra Correcto/Incorrecto: "FALSO. ..." al inicio es redundante
        val prefixed = bank.questions.filter {
            it.explanation.trimStart().uppercase().let { e -> e.startsWith("FALSO") || e.startsWith("VERDADERO") }
        }
        assertTrue("explicaciones con veredicto: ${prefixed.map { it.id }}", prefixed.isEmpty())
    }

    @Test
    fun `hay preguntas suficientes para un examen completo en cada modo`() {
        AppMode.entries.forEach { mode ->
            val available = bank.questions.count { (it.module == StudyModule.CCTV.code) == (mode == AppMode.CCTV) }
            val needed = ExamRules.examQuestionCount(mode)
            assertTrue("$mode: $available disponibles, el examen pide $needed", available >= needed)
        }
    }

    @Test
    fun `cada area de estudio tiene preguntas para practicar`() {
        val byModule = bank.questions.groupingBy { it.module }.eachCount()
        StudyModule.entries.forEach { module ->
            val count = byModule[module.code] ?: 0
            assertTrue("${module.code} solo tiene $count preguntas", count >= MIN_PER_MODULE)
        }
    }

    @Test
    fun `las respuestas no estan sesgadas hacia verdadero`() {
        // Con demasiadas verdaderas, responder siempre "V" aprobaría el examen sin estudiar
        val trueRatio = bank.questions.count { it.isTrue }.toFloat() / bank.questions.size
        assertTrue("proporción de verdaderas: $trueRatio", trueRatio < ExamRules.PASS_RATIO + 0.05f)
    }

    @Test
    fun `contentVersion es positiva`() {
        assertTrue(bank.contentVersion >= 1)
    }

    @Test
    fun `glosario sin terminos repetidos ni definiciones vacias`() {
        assertTrue(glossary.isNotEmpty())
        val terms = glossary.map { it.term.normalized() }
        assertEquals(terms.size, terms.toSet().size)
        assertTrue(glossary.none { it.definition.isBlank() || it.category.isBlank() })
    }

    private fun String.normalized() = trim().lowercase().replace(Regex("\\s+"), " ")

    private companion object {
        const val MIN_PER_MODULE = 15
    }
}
