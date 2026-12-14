import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary) // Nuevo plugin de librería KMP para Android
    alias(libs.plugins.kotlinSerialization)
    // Si usas Room en shared, aplica también el plugin de KSP aquí
    // alias(libs.plugins.ksp)
}

kotlin {
    // Configuración del target de Android usando la nueva DSL de KMP
    android {
        namespace = "com.lectortotal.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        // Habilita recursos de Android si los usas en shared
        androidResources {
            enable = true
        }
    }

    // Targets para otras plataformas (iOS, etc.) - ajústalos según tu proyecto
    // iosX64()
    // iosArm64()
    // iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ksoup)
            // ... otras dependencias comunes
        }
        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.androidx.sqlite.bundled)
            // ... dependencias específicas de Android
        }
    }
}

// Dependencias de Android (fuera del bloque kotlin)
dependencies {
    // Si necesitas tooling de Compose para Android
    // androidRuntimeClasspath(libs.compose.ui.tooling)
}
