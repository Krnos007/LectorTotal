# LectorTotal — Traspaso para continuar el desarrollo

## Qué es
App Android offline-first: lector de PDF/EPUB/TXT/DOCX + novelas scrapeadas, traducción ML Kit, TTS.
Módulos: `androidApp` (launcher) + `shared` (KMP + Compose Multiplatform + Room3).

## Restricción del usuario
Solo tiene teléfono, sin PC. Compila en GitHub Actions subiendo `source.zip` + workflow.

## Estructura del repo GitHub (raíz)
```
.github/workflows/build-apk.yml   # solo workflow_dispatch (manual)
source.zip                        # código del proyecto
README.md
```

## Estructura dentro de source.zip
```
androidApp/          # applicationId com.lectortotal
shared/              # KMP library + UI Compose + Room + lógica
build.gradle.kts
settings.gradle.kts
gradle/libs.versions.toml
gradle.properties
gradlew              # delega a `gradle` del PATH (CI)
```

## Versiones actuales (libs.versions.toml)
- AGP 9.3.3
- Kotlin 2.1.20
- Compose Multiplatform 1.9.3
- KSP 2.1.20-1.0.32
- Room3 3.0.3
- compileSdk/targetSdk 36
- Gradle 9.5.0 (via setup-gradle en CI, NO confiar en wrapper jar)

## Workflow CI
1. checkout
2. unzip source.zip → project/
3. JDK 17 + Android SDK 36
4. gradle/actions/setup-gradle@v4 con gradle-version 9.5.0
5. `gradle :androidApp:assembleDebug`
6. upload-artifact path: project/**/outputs/apk/debug/*.apk

NO usar `./gradlew` con jar embebido (estaba corrupto → "no main manifest attribute").
NO trigger en push; solo `workflow_dispatch`.

## Errores ya vistos y causas
1. AGP/KMP: com.android.library incompatible → usar com.android.kotlin.multiplatform.library + android.builtInKotlin=false
2. compose.resources NoSuchMethodError onVariant → Compose MP 1.9.3, quitar uiToolingPreview
3. kspAndroid not found → afterEvaluate + buscar config ksp*
4. gradle-wrapper.jar inválido → CI usa `gradle` de setup-gradle
5. Upload path vacío → build no generó APK; upload usa glob directo
6. Runs automáticos al subir archivos → quitar `on: push`

## Código funcional esqueleto
- DocumentLoader (TXT/DOCX/PDF/EPUB metadata)
- WebScraper (ksoup)
- TranslationHelper (ML Kit)
- TtsManager (Android TTS)
- MainActivity: file picker SAF + wiring AppGlobals / ReaderPlatform
- ViewModels con repo opcional desde AppGlobals

## Problemas abiertos probables al compilar
- KSP config name con plugin androidLibrary AGP 9 (kspAndroid vs kspAndroidMain)
- Resolución de org.jetbrains.androidx.lifecycle / navigation
- ksoup-network API
- Room3 schema / compiler en KMP
- Primera compilación puede fallar por dependencias; leer "What went wrong"

## Cómo iterar con el usuario (solo teléfono)
1. Editar source, regenerar source.zip
2. Usuario sustituye source.zip en GitHub
3. Actions → Run workflow manual
4. Si falla: pedir log del step Build (What went wrong)
5. Si ok: artifact LectorTotal-debug con el APK

## Comando local de referencia
```
cd project && gradle :androidApp:assembleDebug --stacktrace
```

## Archivos clave a tocar
- shared/build.gradle.kts — plugins KMP/Compose/Room/KSP
- gradle/libs.versions.toml — versiones
- androidApp/build.gradle.kts — application
- .github/workflows/build-apk.yml — CI
