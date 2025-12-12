// build.gradle.kts
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false

    // CAMBIO 1: El compilador de Compose DEBE coincidir con tu versión de Kotlin (2.0.21)
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false

    // CAMBIO 2: KSP actualizado a la versión exacta para Kotlin 2.0.21
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false

    // Hilt se queda igual
    id("com.google.dagger.hilt.android") version "2.51.1" apply false
}