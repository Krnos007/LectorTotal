plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.androidx.room3)
}

kotlin {
    androidLibrary {
        namespace = "com.lectortotal.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.materialIconsExtended)

            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)

            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)

            implementation(libs.ksoup)
            implementation(libs.ksoup.network)

            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.runtime.compose)
            implementation(libs.navigation.compose)
        }

        androidMain.dependencies {
            implementation(libs.kotlinx.coroutines.android)
            implementation(libs.androidx.activity.compose)
            implementation(libs.mlkit.translate)
            implementation(libs.coil.compose)
        }

        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

// Room KSP: esperar a que existan las configuraciones del target Android
afterEvaluate {
    val compiler = libs.androidx.room3.compiler.get()
    val candidates = listOf("kspAndroid", "kspAndroidMain")
    var applied = false
    for (name in candidates) {
        val cfg = configurations.findByName(name)
        if (cfg != null) {
            dependencies.add(name, compiler)
            logger.lifecycle("Room KSP compiler → $name")
            applied = true
            break
        }
    }
    if (!applied) {
        // Listar configs ksp* para depurar en CI
        val kspOnes = configurations.names.filter { it.startsWith("ksp") || it.contains("Ksp") || it.contains("ksp") }
        logger.warn("No kspAndroid* config found. Available ksp-related: $kspOnes")
        // Intentar la forma clásica igual
        dependencies.add("kspAndroid", compiler)
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}
