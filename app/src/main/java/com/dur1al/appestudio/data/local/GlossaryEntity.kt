/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.data.local

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey

@Keep
@Entity(tableName = "glossary")
data class GlossaryEntity(
    @PrimaryKey val term: String,
    val definition: String,
    val category: String,
    /** null = término común a todos los programas. */
    val program: String? = null,
)
