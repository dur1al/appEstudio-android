package com.dur1al.os10test.domain.model

import androidx.annotation.StringRes
import com.dur1al.os10test.R

/**
 * Áreas temáticas del banco de preguntas. [code] es el valor guardado en la columna
 * `module` de la tabla de preguntas (y en questions.json).
 */
enum class StudyModule(val code: String, @StringRes val titleRes: Int, val appMode: AppMode) {
    LEGISLACION("LEGISLACION", R.string.module_legislacion, AppMode.OS10),
    PROTECCION("PROTECCION", R.string.module_proteccion, AppMode.OS10),
    EMERGENCIAS("EMERGENCIAS", R.string.module_emergencias, AppMode.OS10),
    PRIMEROS_AUXILIOS("PRIMEROS_AUXILIOS", R.string.module_primeros_auxilios, AppMode.OS10),
    PREVENCION_RIESGOS("PREVENCION_RIESGOS", R.string.module_prevencion_riesgos, AppMode.OS10),
    ETICA("ETICA", R.string.module_etica, AppMode.OS10),
    COMUNICACIONES("COMUNICACIONES", R.string.module_comunicaciones, AppMode.OS10),
    CCTV("CCTV", R.string.module_cctv, AppMode.CCTV);

    companion object {
        fun fromCode(code: String): StudyModule? = entries.firstOrNull { it.code == code }

        fun forMode(mode: AppMode): List<StudyModule> = entries.filter { it.appMode == mode }
    }
}
