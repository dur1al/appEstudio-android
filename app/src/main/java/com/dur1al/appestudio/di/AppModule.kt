/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.di

import android.content.Context
import com.dur1al.appestudio.data.content.AndroidContentAssets
import com.dur1al.appestudio.data.content.ContentAssets
import com.dur1al.appestudio.data.local.QuizDao
import com.dur1al.appestudio.data.local.QuizDatabase
import com.dur1al.appestudio.data.repository.LessonRepositoryImpl
import com.dur1al.appestudio.data.repository.ProgramRepositoryImpl
import com.dur1al.appestudio.data.repository.QuizRepositoryImpl
import com.dur1al.appestudio.domain.repository.LessonRepository
import com.dur1al.appestudio.domain.repository.ProgramRepository
import com.dur1al.appestudio.domain.repository.QuizRepository
import com.dur1al.appestudio.util.DataStoreManager
import com.dur1al.appestudio.util.SystemTimeSource
import com.dur1al.appestudio.util.TimeSource
import com.dur1al.appestudio.util.settingsDataStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideQuizDatabase(@ApplicationContext context: Context): QuizDatabase = QuizDatabase.build(context)

    @Provides
    fun provideQuizDao(database: QuizDatabase): QuizDao = database.quizDao()

    @Provides
    @Singleton
    fun provideDataStoreManager(@ApplicationContext context: Context): DataStoreManager = DataStoreManager(context.settingsDataStore)

    @Provides
    fun provideTimeSource(): TimeSource = SystemTimeSource
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindQuizRepository(impl: QuizRepositoryImpl): QuizRepository

    @Binds
    abstract fun bindProgramRepository(impl: ProgramRepositoryImpl): ProgramRepository

    @Binds
    abstract fun bindLessonRepository(impl: LessonRepositoryImpl): LessonRepository

    @Binds
    abstract fun bindContentAssets(impl: AndroidContentAssets): ContentAssets
}
