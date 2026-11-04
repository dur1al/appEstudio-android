package com.dur1al.os10test.data.local

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey

@Keep
@Entity(tableName = "glossary")
data class GlossaryEntity(
    @PrimaryKey val term: String,
    val definition: String,
    val category: String = "General"
)
