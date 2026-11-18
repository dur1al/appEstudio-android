/*
 * Copyright 2026 dur1al
 * SPDX-License-Identifier: Apache-2.0
 */
package com.dur1al.appestudio.domain.model

/**
 * Reparto de preguntas de un examen entre áreas temáticas, proporcional al tamaño de cada
 * área en el banco (método del resto mayor). Evita exámenes desbalanceados por azar, como
 * uno con 40 preguntas de legislación y ninguna de primeros auxilios.
 */
object ExamBlueprint {

    /**
     * @param available preguntas disponibles por área.
     * @param total preguntas que debe tener el examen.
     * @return cuántas preguntas tomar de cada área; la suma es `min(total, disponibles)`.
     */
    fun allocate(available: Map<String, Int>, total: Int): Map<String, Int> {
        val pool = available.filterValues { it > 0 }
        val poolSize = pool.values.sum()
        if (total <= 0 || poolSize == 0) return emptyMap()
        if (total >= poolSize) return pool

        val exact = pool.mapValues { (_, size) -> size.toDouble() * total / poolSize }
        val result = exact.mapValues { (_, share) -> share.toInt() }.toMutableMap()
        var missing = total - result.values.sum()
        // Repartir las plazas restantes entre las áreas con mayor parte decimal
        val byRemainder = exact.entries
            .sortedWith(compareByDescending<Map.Entry<String, Double>> { it.value - it.value.toInt() }.thenBy { it.key })
        for (entry in byRemainder) {
            if (missing == 0) break
            val key = entry.key
            if (result.getValue(key) < pool.getValue(key)) {
                result[key] = result.getValue(key) + 1
                missing--
            }
        }
        return result.filterValues { it > 0 }
    }

    /**
     * Reparto Verdadero/Falso de [count] preguntas: mitad y mitad cuando hay suficientes de cada
     * tipo (la impar va a Falso). Sin esto, como el banco tiene más verdaderas, responder
     * "Verdadero" a todo bastaría para aprobar el simulacro.
     * @return (cuántas verdaderas, cuántas falsas); la suma es min(count, disponibles).
     */
    fun splitByAnswer(count: Int, availableTrue: Int, availableFalse: Int): Pair<Int, Int> {
        if (count <= 0) return 0 to 0
        var trueCount = minOf(count / 2, availableTrue)
        var falseCount = minOf(count - trueCount, availableFalse)
        // Si faltan falsas, completar con verdaderas (y viceversa)
        trueCount = minOf(count - falseCount, availableTrue)
        falseCount = minOf(count - trueCount, availableFalse)
        return trueCount to falseCount
    }
}
