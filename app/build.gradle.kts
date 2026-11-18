import com.android.build.api.artifact.SingleArtifact
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt.android)
}

// ---------------------------------------------------------------------------------------------
// Contenido: programas, preguntas, glosario y lecciones viven fuera del código, en un paquete
// JSON (ver docs/CONTENT_FORMAT.md). Se usa el primero que exista:
//   1. -Pcontent.dir=<carpeta>   paquete explícito (relativo a la raíz del repo)
//   2. content/local             tu paquete, ignorado por git
//   3. content/sample            paquete demo versionado
// Si la carpeta elegida no tiene assets/, la app compila igual y muestra su estado vacío.
// ---------------------------------------------------------------------------------------------
val contentDir: File = providers.gradleProperty("content.dir").orNull?.let { rootProject.file(it) }
    ?: rootProject.file("content/local").takeIf { it.resolve("assets").isDirectory }
    ?: rootProject.file("content/sample")
val contentAssetsDir = contentDir.resolve("assets")
val hasPackContent = contentAssetsDir.isDirectory
logger.lifecycle(
    if (hasPackContent) "Contenido: ${contentAssetsDir.path}" else "Sin contenido en ${contentAssetsDir.path}: se compila vacía.",
)

// ---------------------------------------------------------------------------------------------
// Marca: valores públicos y no secretos definidos en gradle.properties (brand.*).
// Un fork los reemplaza ahí o en ~/.gradle/gradle.properties, sin tocar código.
// ---------------------------------------------------------------------------------------------
fun brandProperty(name: String): String = providers.gradleProperty("brand.$name").orNull
    ?: error("Falta brand.$name en gradle.properties")

// ---------------------------------------------------------------------------------------------
// Firma de release: keystore.properties (local, ignorado por git) o variables de entorno (CI).
// ---------------------------------------------------------------------------------------------
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.isFile) file.inputStream().use { load(it) }
}

fun signingValue(key: String, envName: String): String? = keystoreProperties.getProperty(key)?.takeIf { it.isNotBlank() }
    ?: providers.environmentVariable(envName).orNull?.takeIf { it.isNotBlank() }

val signingStoreFile = signingValue("storeFile", "SIGNING_STORE_FILE")?.let { rootProject.file(it) }
val hasSigningConfig = signingStoreFile?.isFile == true

android {
    namespace = "com.dur1al.appestudio"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dur1al.appestudio"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        resValue("string", "app_name", brandProperty("appName"))
        resValue("string", "brand_author", brandProperty("author"))
        resValue("string", "brand_website_url", brandProperty("websiteUrl"))
        resValue("string", "brand_support_email", brandProperty("supportEmail"))
        // Muestra la invitación a valorar en Google Play solo si la app tiene ficha publicada
        resValue("bool", "brand_play_store_listed", brandProperty("playStoreListed"))
    }

    sourceSets {
        // Esquemas de Room versionados en git: permiten revisar y probar cada migración
        getByName("androidTest").assets.srcDir("$projectDir/schemas")
        if (hasPackContent) getByName("main").assets.srcDir(contentAssetsDir)
    }

    testOptions {
        // android.util.Log y similares devuelven valores por defecto en tests JVM
        unitTests.isReturnDefaultValues = true
        unitTests.all {
            it.systemProperty("content.assets.dir", contentAssetsDir.absolutePath)
            // Sin esto Gradle reutiliza resultados viejos de ContentPackTest al editar el paquete
            if (contentAssetsDir.isDirectory) it.inputs.dir(contentAssetsDir).withPropertyName("contentPack")
        }
    }

    signingConfigs {
        create("release") {
            if (hasSigningConfig) {
                storeFile = signingStoreFile
                storePassword = signingValue("storePassword", "SIGNING_STORE_PASSWORD")
                keyAlias = signingValue("keyAlias", "SIGNING_KEY_ALIAS")
                keyPassword = signingValue("keyPassword", "SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            // Sin credenciales se genera un artefacto sin firmar en vez de fallar la compilación
            if (hasSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                logger.warn("AVISO: sin keystore.properties ni SIGNING_*; el APK de release saldrá SIN FIRMAR y no se podrá instalar.")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            ndk {
                debugSymbolLevel = "FULL"
            }
        }
    }

    lint {
        checkReleaseBuilds = true
        abortOnError = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
        resValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.generateKotlin", "true")
}

// ---------------------------------------------------------------------------------------------
// Offline-first verificable: falla si alguna dependencia agrega permisos de red al manifest.
// ---------------------------------------------------------------------------------------------
abstract class VerifyNoNetworkPermissionTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Input
    abstract val forbiddenPermissions: ListProperty<String>

    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun verify() {
        val manifest = mergedManifest.get().asFile.readText()
        val found = forbiddenPermissions.get().filter { manifest.contains("\"$it\"") }
        if (found.isNotEmpty()) {
            throw GradleException("La app debe funcionar sin red, pero el manifest declara: ${found.joinToString()}")
        }
        report.get().asFile.writeText("Sin permisos de red\n")
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        val name = variant.name.replaceFirstChar { it.uppercase() }
        val task = tasks.register<VerifyNoNetworkPermissionTask>("verify${name}NoNetworkPermission") {
            group = "verification"
            description = "Comprueba que el manifest de ${variant.name} no pida acceso a internet."
            mergedManifest.set(variant.artifacts.get(SingleArtifact.MERGED_MANIFEST))
            forbiddenPermissions.set(listOf("android.permission.INTERNET"))
            report.set(layout.buildDirectory.file("reports/offline/${variant.name}.txt"))
        }
        tasks.named("check") { dependsOn(task) }
    }
}

tasks.register("verifyNoInternetPermission") {
    group = "verification"
    description = "Alias de verifyReleaseNoNetworkPermission."
    dependsOn("verifyReleaseNoNetworkPermission")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.datastore.preferences)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    // Serialization
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
