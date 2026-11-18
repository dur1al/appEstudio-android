plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.google.devtools.ksp) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.spotless)
}

// Formato y cabecera de licencia verificables: ./gradlew spotlessCheck (CI) / spotlessApply (local).
// Las reglas viven aquí (y no solo en .editorconfig) para que IDE, CI y Spotless usen las mismas.
val ktlintRules = mapOf(
    "ktlint_code_style" to "intellij_idea",
    "max_line_length" to "140",
    // Constructores y firmas con varios parámetros, uno por línea (estilo habitual en Android)
    "ktlint_class_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than" to "2",
    "ktlint_function_signature_rule_force_multiline_when_parameter_count_greater_or_equal_than" to "4",
    // Compose: las funciones @Composable se nombran en PascalCase
    "ktlint_function_naming_ignore_when_annotated_with" to "Composable",
    // Las pantallas Compose importan material3/layout/icons con comodín
    "ktlint_standard_no-wildcard-imports" to "disabled",
)

spotless {
    val ktlintVersion = libs.versions.ktlint.get()
    kotlin {
        target("app/src/**/*.kt")
        ktlint(ktlintVersion).editorConfigOverride(ktlintRules)
        licenseHeaderFile(rootProject.file("config/spotless/copyright.kt"))
    }
    kotlinGradle {
        target("*.gradle.kts", "app/*.gradle.kts")
        ktlint(ktlintVersion).editorConfigOverride(ktlintRules)
    }
}
