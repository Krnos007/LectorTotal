package com.lectortotal

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import com.lectortotal.data.db.createDatabase
import com.lectortotal.di.AppContainer
import com.lectortotal.di.AppGlobals
import com.lectortotal.ui.viewmodel.ReaderPlatform
import com.lectortotal.util.DocumentLoader
import com.lectortotal.util.TranslationHelper
import com.lectortotal.util.TtsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {

    private lateinit var documentLoader: DocumentLoader
    private lateinit var ttsManager: TtsManager
    private lateinit var translationHelper: TranslationHelper

    /** Callback que LibraryScreen puede invocar para abrir el picker */
    private val importRequest = mutableStateOf<(() -> Unit)?>(null)
    private val lastImportResult = mutableStateOf<Result<com.lectortotal.util.LoadedDocument>?>(null)

    private val openDocument = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val name = queryDisplayName(uri) ?: "documento"
                    val mime = contentResolver.getType(uri)
                    val dest = File(filesDir, "imports/${System.currentTimeMillis()}_$name")
                    dest.parentFile?.mkdirs()
                    contentResolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(dest).use { output -> input.copyTo(output) }
                    } ?: error("No se pudo leer el archivo")
                    documentLoader.loadFromPath(dest.absolutePath, name, mime).getOrThrow()
                }
            }
            lastImportResult.value = result
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = createDatabase(this)
        val container = AppContainer(db)
        AppGlobals.container = container

        documentLoader = DocumentLoader(this)
        ttsManager = TtsManager(this)
        translationHelper = TranslationHelper(container.translationCacheDao)

        // Registrar callbacks de plataforma para el lector
        ReaderPlatform.speak = { text -> ttsManager.speak(text) { /* onDone */ } }
        ReaderPlatform.stopSpeak = { ttsManager.stop() }
        ReaderPlatform.translate = { text, source, target, onProgress ->
            // "auto" -> intentar detectar; por defecto en -> es
            val src = if (source == "auto") "en" else source
            translationHelper.translateLongText(text, src, target, onProgress)
        }

        importRequest.value = {
            openDocument.launch(
                arrayOf(
                    "text/plain",
                    "application/pdf",
                    "application/epub+zip",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                    "*/*"
                )
            )
        }

        setContent {
            // Pasar el resultado de importación a la UI vía estado
            val importResult = lastImportResult.value
            LaunchedEffect(importResult) {
                // El LibraryViewModel lo consumirá desde el callback
            }
            App(
                onImportFile = { importRequest.value?.invoke() },
                pendingImportResult = lastImportResult.value,
                onImportResultConsumed = { lastImportResult.value = null }
            )
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) return cursor.getString(idx)
        }
        return uri.lastPathSegment
    }

    override fun onDestroy() {
        ttsManager.shutdown()
        translationHelper.close()
        AppGlobals.container = null
        super.onDestroy()
    }
}
