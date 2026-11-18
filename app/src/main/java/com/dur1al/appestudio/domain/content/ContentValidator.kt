/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.content

import com.dur1al.appestudio.domain.model.ContentIssue
import com.dur1al.appestudio.domain.model.ContentPack
import com.dur1al.appestudio.domain.model.IssueSeverity
import com.dur1al.appestudio.domain.model.StudyProgram

/**
 * Revisa un paquete antes de usarlo. Los errores rompen la app o el progreso del usuario
 * (ids repetidos, preguntas huérfanas, un examen sin minutos) y hacen que el paquete se descarte
 * entero; las advertencias señalan un banco que funciona pero enseña mal (examen incompleto,
 * demasiadas verdaderas).
 *
 * Lo usan `ContentPackProvider` en el teléfono y `ContentPackTest` al compilar, así un autor
 * ve los mismos mensajes en ambos lados.
 */
object ContentValidator {

    /** Sobre esta proporción de verdaderas, responder siempre "Verdadero" empieza a rendir. */
    const val MAX_TRUE_RATIO = 0.65

    private val WEB_URL = Regex("^https?://\\S+$", RegexOption.IGNORE_CASE)

    fun validate(pack: ContentPack): List<ContentIssue> = buildList {
        fun error(message: String) = add(ContentIssue(IssueSeverity.ERROR, message))
        fun warning(message: String) = add(ContentIssue(IssueSeverity.WARNING, message))

        // Programas
        pack.programs.duplicatesBy { it.id }.forEach { error("El programa \"$it\" está declarado más de una vez.") }
        pack.programs.forEach { program -> programIssues(program).forEach(::error) }

        // Glosario
        pack.glossary.duplicatesBy { it.term }.forEach { error("El término \"$it\" aparece más de una vez en el glosario.") }

        // Preguntas
        pack.questions.duplicatesBy { it.id }.forEach { error("El id de pregunta $it está repetido.") }
        val programsById = pack.programs.associateBy { it.id }
        pack.questions.forEach { question ->
            val program = programsById[question.program]
            when {
                question.id <= 0 -> error("La pregunta ${question.id} tiene un id que no es positivo.")
                program == null -> error("La pregunta ${question.id} apunta al programa \"${question.program}\", que no existe.")
                program.module(question.module) == null ->
                    error("La pregunta ${question.id} usa el área \"${question.module}\", que \"${program.id}\" no declara.")
            }
            if (question.text.isBlank()) error("La pregunta ${question.id} no tiene enunciado.")
            if (question.explanation.isBlank()) error("La pregunta ${question.id} no tiene explicación.")
        }

        // Lecciones y autoevaluación
        val lessons = pack.lessons
        (lessons.lessons.map { it.program to it.id }).duplicatesBy { it }
            .forEach { (program, id) -> error("La lección $id está repetida en el programa \"$program\".") }
        (lessons.quiz.map { it.program to it.id }).duplicatesBy { it }
            .forEach { (program, id) -> error("La autoevaluación $id está repetida en el programa \"$program\".") }
        (lessons.lessons.map { it.program } + lessons.quiz.map { it.program }).distinct()
            .filterNot { it in programsById }
            .forEach { error("Hay lecciones del programa \"$it\", que no existe.") }

        // Advertencias por programa
        val questionsByProgram = pack.questions.groupBy { it.program }
        pack.programs.forEach { program ->
            val questions = questionsByProgram[program.id].orEmpty()
            if (questions.isEmpty()) {
                warning("El programa \"${program.id}\" no tiene preguntas.")
                return@forEach
            }
            if (questions.size < program.exam.questionCount) {
                warning(
                    "El programa \"${program.id}\" tiene ${questions.size} preguntas y su examen pide " +
                        "${program.exam.questionCount}: el simulacro saldrá más corto.",
                )
            }
            val trueRatio = questions.count { it.isTrue }.toDouble() / questions.size
            if (trueRatio >= MAX_TRUE_RATIO) {
                warning(
                    "El ${(trueRatio * 100).toInt()} % de las preguntas de \"${program.id}\" son verdaderas: " +
                        "conviene acercarse a la mitad.",
                )
            }
        }
    }

    private fun programIssues(program: StudyProgram): List<String> = buildList {
        val id = program.id
        if (id.isBlank()) add("Hay un programa sin id.")
        if (program.title.isBlank()) add("El programa \"$id\" no tiene título.")
        if (program.modules.isEmpty()) add("El programa \"$id\" no declara ninguna área.")
        program.modules.duplicatesBy { it.code }.forEach { add("El programa \"$id\" declara el área \"$it\" más de una vez.") }
        program.modules.filter { it.code.isBlank() || it.title.isBlank() }
            .forEach { _ -> add("El programa \"$id\" tiene un área sin código o sin título.") }
        with(program.exam) {
            if (questionCount < 1) add("El examen de \"$id\" debe tener al menos 1 pregunta.")
            if (durationMinutes < 1) add("El examen de \"$id\" debe durar al menos 1 minuto.")
            if (passPercent !in 1..100) add("El porcentaje de aprobación de \"$id\" debe estar entre 1 y 100.")
        }
        program.links.duplicatesBy { it.url }.forEach { add("El enlace $it está repetido en \"$id\".") }
        program.links.filterNot { WEB_URL.matches(it.url) }
            .forEach { add("El enlace \"${it.url}\" de \"$id\" no es una dirección web (http o https).") }
    }

    private fun <T, K> List<T>.duplicatesBy(key: (T) -> K): List<K> = groupingBy(key).eachCount().filterValues { it > 1 }.keys.toList()
}

fun List<ContentIssue>.hasErrors(): Boolean = any { it.severity == IssueSeverity.ERROR }
