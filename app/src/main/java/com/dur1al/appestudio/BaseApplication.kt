/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio

import android.app.Application
import com.dur1al.appestudio.data.local.ContentSeeder
import com.dur1al.appestudio.di.ApplicationScope
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class BaseApplication : Application() {

    @Inject lateinit var contentSeeder: ContentSeeder

    @Inject @ApplicationScope
    lateinit var applicationScope: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        // Precarga el banco de preguntas en segundo plano; las pantallas igual esperan a
        // ensureSeeded() antes de leer, así que no hay carrera con la primera consulta.
        applicationScope.launch { contentSeeder.ensureSeeded() }
    }
}
