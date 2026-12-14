import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
}

kotlin {
    android {
        namespace = "com.lectortotal.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }

        androidResources {
            enable = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ksoup)
        }
        androidMain.dependencies {
            implementation(libs.androidx.room3.sqlite.wrapper)
            implementation(libs.kotlinx.coroutines.android)
        }
    }
}

// KSP para el compilador de Room: debe ir en el bloque dependencies de nivel superior
dependencies {
    add("kspAndroid", libs.androidx.room3.compiler)
    // Si añades otros targets KMP (iOS, desktop), añade aquí sus compiladores KSP:
    // add("kspIosArm64", libs.androidx.room3.compiler)
    // add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
    // add("kspIosX64", libs.androidx.room3.compiler)
}

// Configuración del plugin de Gradle de Room para el directorio de esquemas
room3 {
    schemaDirectory("$projectDir/schemas")
}
