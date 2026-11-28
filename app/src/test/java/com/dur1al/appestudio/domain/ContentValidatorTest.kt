/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain

import com.dur1al.appestudio.domain.content.ContentValidator
import com.dur1al.appestudio.domain.content.hasErrors
import com.dur1al.appestudio.domain.model.ContentIssue
import com.dur1al.appestudio.domain.model.ContentPack
import com.dur1al.appestudio.domain.model.ExamConfig
import com.dur1al.appestudio.domain.model.GlossaryTerm
import com.dur1al.appestudio.domain.model.IssueSeverity
import com.dur1al.appestudio.domain.model.Lesson
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.model.ProgramLink
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.domain.model.StudyProgram
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentValidatorTest {

    private fun program(id: String = "a", modules: List<String> = listOf("M1", "M2"), examSize: Int = 4) = StudyProgram(
        id = id,
        title = "Programa $id",
        exam = ExamConfig(questionCount = examSize),
        modules = modules.map { StudyModule(it, "Área $it") },
    )

    private fun q(
        id: Int,
        isTrue: Boolean,
        program: String = "a",
        module: String = "M1",
        text: String = "Enunciado $id",
    ) = Question(
        id = id,
        text = text,
        isTrue = isTrue,
        explanation = "Motivo $id",
        program = program,
        module = module,
    )

    private fun balanced(
        program: String = "a",
        from: Int = 1,
        count: Int = 4,
        module: String = "M1",
    ) = (0 until count).map { q(from + it, isTrue = it % 2 == 0, program = program, module = module) }

    private fun pack(
        programs: List<StudyProgram> = listOf(program()),
        questions: List<Question> = balanced(),
        glossary: List<GlossaryTerm> = emptyList(),
        lessons: LessonBook = LessonBook.EMPTY,
    ) = ContentPack(contentVersion = 1, programs = programs, questions = questions, glossary = glossary, lessons = lessons)

    private fun lesson(id: Int, program: String = "a") = Lesson(id, program, "Lección $id", "General", "", "Contenido", emptyList())

    private fun List<ContentIssue>.errors() = filter { it.severity == IssueSeverity.ERROR }
    private fun List<ContentIssue>.warnings() = filter { it.severity == IssueSeverity.WARNING }

    @Test
    fun `un paquete correcto no tiene observaciones`() {
        assertEquals(emptyList<ContentIssue>(), ContentValidator.validate(pack()))
    }

    @Test
    fun `un id de pregunta repetido es error`() {
        val issues = ContentValidator.validate(pack(questions = balanced() + q(1, isTrue = false)))
        assertEquals(1, issues.errors().size)
        assertTrue(issues.errors().single().message.contains("1"))
    }

    @Test
    fun `un id de programa repetido es error`() {
        val issues = ContentValidator.validate(pack(programs = listOf(program(), program())))
        assertTrue(issues.hasErrors())
    }

    @Test
    fun `un codigo de area repetido dentro del programa es error`() {
        val issues = ContentValidator.validate(pack(programs = listOf(program(modules = listOf("M1", "M1")))))
        assertTrue(issues.hasErrors())
    }

    @Test
    fun `un termino de glosario repetido es error`() {
        val term = GlossaryTerm("Término", "Definición", "General")
        assertTrue(ContentValidator.validate(pack(glossary = listOf(term, term))).hasErrors())
    }

    @Test
    fun `una pregunta de un programa inexistente es error y nombra la pregunta`() {
        val issues = ContentValidator.validate(pack(questions = balanced() + q(99, isTrue = true, program = "zzz")))
        val error = issues.errors().single()
        assertTrue(error.message.contains("99"))
        assertTrue(error.message.contains("programa"))
    }

    @Test
    fun `una pregunta con un area que su programa no declara es error`() {
        val issues = ContentValidator.validate(pack(questions = balanced() + q(99, isTrue = true, module = "M9")))
        assertTrue(issues.errors().single().message.contains("M9"))
    }

    @Test
    fun `enunciado o explicacion en blanco es error`() {
        val blankText = q(99, isTrue = true, text = "  ")
        val blankExplanation = q(98, isTrue = false).copy(explanation = "")
        val issues = ContentValidator.validate(pack(questions = balanced() + blankText + blankExplanation))
        assertEquals(2, issues.errors().size)
    }

    @Test
    fun `el mismo codigo de area en dos programas es valido`() {
        val programs = listOf(program("a", listOf("BASICO")), program("b", listOf("BASICO")))
        val questions = balanced("a", from = 1, module = "BASICO") + balanced("b", from = 11, module = "BASICO")
        assertEquals(emptyList<ContentIssue>(), ContentValidator.validate(pack(programs, questions)))
    }

    @Test
    fun `menos preguntas que el examen es solo advertencia`() {
        val issues = ContentValidator.validate(pack(programs = listOf(program(examSize = 10))))
        assertFalse(issues.hasErrors())
        assertEquals(1, issues.warnings().size)
    }

    @Test
    fun `un banco con 65 por ciento de verdaderas es advertencia`() {
        val questions = (1..20).map { q(it, isTrue = it <= 13) }
        val issues = ContentValidator.validate(pack(programs = listOf(program(examSize = 20)), questions = questions))
        assertFalse(issues.hasErrors())
        assertEquals(1, issues.warnings().size)
    }

    @Test
    fun `un programa sin preguntas es advertencia`() {
        val issues = ContentValidator.validate(pack(programs = listOf(program("a"), program("b"))))
        assertFalse(issues.hasErrors())
        assertTrue(issues.warnings().any { it.message.contains("b") })
    }

    // --- Reglas que antes solo corrían en ContentPackTest o no existían ---

    private fun errorsFor(program: StudyProgram) = ContentValidator.validate(pack(programs = listOf(program))).errors()

    @Test
    fun `un examen sin preguntas o sin minutos es error`() {
        assertTrue(errorsFor(program().copy(exam = ExamConfig(questionCount = 0))).isNotEmpty())
        assertTrue(errorsFor(program().copy(exam = ExamConfig(questionCount = 4, durationMinutes = 0))).isNotEmpty())
    }

    @Test
    fun `un porcentaje de aprobacion fuera de 1 a 100 es error`() {
        assertTrue(errorsFor(program().copy(exam = ExamConfig(questionCount = 4, passPercent = 0))).isNotEmpty())
        assertTrue(errorsFor(program().copy(exam = ExamConfig(questionCount = 4, passPercent = 101))).isNotEmpty())
        assertTrue(errorsFor(program().copy(exam = ExamConfig(questionCount = 4, passPercent = 100))).isEmpty())
    }

    @Test
    fun `un programa sin titulo o sin areas es error`() {
        assertTrue(errorsFor(program().copy(title = " ")).isNotEmpty())
        val noModules = ContentValidator.validate(pack(programs = listOf(program(modules = emptyList())), questions = emptyList()))
        assertTrue(noModules.hasErrors())
    }

    @Test
    fun `un id de pregunta no positivo es error`() {
        val issues = ContentValidator.validate(pack(questions = balanced() + q(0, isTrue = false)))
        assertTrue(issues.errors().any { it.message.contains("0") })
    }

    @Test
    fun `enlaces repetidos o que no son web son error`() {
        val repeated = listOf(ProgramLink("A", "https://ejemplo.org"), ProgramLink("B", "https://ejemplo.org"))
        assertTrue(errorsFor(program().copy(links = repeated)).isNotEmpty())
        assertTrue(errorsFor(program().copy(links = listOf(ProgramLink("A", "javascript:alert(1)")))).isNotEmpty())
        assertTrue(errorsFor(program().copy(links = listOf(ProgramLink("A", "http://ejemplo.org")))).isEmpty())
    }

    @Test
    fun `lecciones repetidas en un programa o de un programa inexistente son error`() {
        val repeated = LessonBook(listOf(lesson(1), lesson(1)), emptyList())
        assertTrue(ContentValidator.validate(pack(lessons = repeated)).hasErrors())
        val orphan = LessonBook(listOf(lesson(1, program = "zzz")), emptyList())
        assertTrue(ContentValidator.validate(pack(lessons = orphan)).hasErrors())
        val sameIdOtherProgram = LessonBook(listOf(lesson(1, "a"), lesson(1, "b")), emptyList())
        val twoPrograms = listOf(program("a"), program("b"))
        val questions = balanced("a") + balanced("b", from = 11)
        assertFalse(ContentValidator.validate(pack(twoPrograms, questions, lessons = sameIdOtherProgram)).hasErrors())
    }
}
