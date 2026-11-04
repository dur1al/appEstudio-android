package com.dur1al.os10test.di

import android.content.Context
import com.dur1al.os10test.data.local.QuizDao
import com.dur1al.os10test.data.local.QuizDatabase
import com.dur1al.os10test.data.repository.QuizRepositoryImpl
import com.dur1al.os10test.domain.repository.QuizRepository
import com.dur1al.os10test.util.DataStoreManager
import com.dur1al.os10test.util.SystemTimeSource
import com.dur1al.os10test.util.TimeSource
import com.dur1al.os10test.util.settingsDataStore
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
    fun provideQuizDatabase(@ApplicationContext context: Context): QuizDatabase =
        QuizDatabase.build(context)

    @Provides
    fun provideQuizDao(database: QuizDatabase): QuizDao = database.quizDao()

    @Provides
    @Singleton
    fun provideDataStoreManager(@ApplicationContext context: Context): DataStoreManager =
        DataStoreManager(context.settingsDataStore)

    @Provides
    fun provideTimeSource(): TimeSource = SystemTimeSource
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindQuizRepository(impl: QuizRepositoryImpl): QuizRepository
}
