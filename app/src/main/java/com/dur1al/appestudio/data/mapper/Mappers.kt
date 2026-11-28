/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.mapper

import com.dur1al.appestudio.data.content.GlossaryDto
import com.dur1al.appestudio.data.content.LessonsFileDto
import com.dur1al.appestudio.data.content.ProgramDto
import com.dur1al.appestudio.data.content.QuestionDto
import com.dur1al.appestudio.data.local.GlossaryEntity
import com.dur1al.appestudio.data.local.QuestionEntity
import com.dur1al.appestudio.data.local.QuizAttempt
import com.dur1al.appestudio.domain.model.Attempt
import com.dur1al.appestudio.domain.model.ExamConfig
import com.dur1al.appestudio.domain.model.GlossaryTerm
import com.dur1al.appestudio.domain.model.Lesson
import com.dur1al.appestudio.domain.model.LessonBook
import com.dur1al.appestudio.domain.model.LessonQuizQuestion
import com.dur1al.appestudio.domain.model.ProgramLink
import com.dur1al.appestudio.domain.model.Question
import com.dur1al.appestudio.domain.model.StudyModule
import com.dur1al.appestudio.domain.model.StudyProgram

// Room -> dominio

fun QuestionEntity.toDomain() = Question(
    id = id,
    text = text,
    isTrue = isTrue,
    explanation = explanation,
    reference = reference,
    program = program,
    module = module,
    timesFailed = timesFailed,
    timesCorrect = timesCorrect,
)

fun List<QuestionEntity>.toDomain(): List<Question> = map { it.toDomain() }

fun QuizAttempt.toDomain() = Attempt(
    id = id,
    date = date,
    score = score,
    totalQuestions = totalQuestions,
    label = label,
    programId = program,
)

fun GlossaryEntity.toDomain() = GlossaryTerm(term = term, definition = definition, category = category, program = program)

// Dominio -> Room

fun Question.toEntity() = QuestionEntity(
    id = id,
    program = program,
    module = module,
    text = text,
    isTrue = isTrue,
    explanation = explanation,
    reference = reference,
)

fun GlossaryTerm.toEntity() = GlossaryEntity(term = term, definition = definition, category = category, program = program)

// Paquete de contenido -> dominio

fun ProgramDto.toDomain() = StudyProgram(
    id = id,
    title = title,
    description = description,
    exam = ExamConfig(exam.questionCount, exam.durationMinutes, exam.passPercent),
    modules = modules.map { StudyModule(it.code, it.title) },
    links = links.map { ProgramLink(it.title, it.url, it.description) },
)

fun QuestionDto.toDomain() = Question(
    id = id,
    text = text,
    isTrue = isTrue,
    explanation = explanation,
    reference = reference,
    program = program,
    module = module,
)

fun GlossaryDto.toDomain() = GlossaryTerm(term = term, definition = definition, category = category, program = program)

fun LessonsFileDto.toDomain() = LessonBook(
    lessons = lessons.map { Lesson(it.id, it.program, it.title, it.category, it.summary, it.content, it.keyTips) },
    quiz = quiz.map { LessonQuizQuestion(it.id, it.program, it.text, it.isTrue, it.explanation) },
)
