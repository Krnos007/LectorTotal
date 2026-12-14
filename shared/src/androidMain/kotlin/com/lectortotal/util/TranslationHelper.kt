package com.lectortotal.util

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import com.lectortotal.data.dao.TranslationCacheDao
import com.lectortotal.data.entity.TranslationCache
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.MessageDigest
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Offline translation helper using ML Kit Translate.
 * Models are downloaded on demand and cached by the system.
 * We also keep a local Room cache of previous translations.
 */
class TranslationHelper(
    private val cacheDao: TranslationCacheDao
) {
    private var currentTranslator: Translator? = null
    private var currentPair: Pair<String, String>? = null

    suspend fun ensureModel(sourceLang: String, targetLang: String): Result<Unit> =
        runCatching {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(mapLang(sourceLang))
                .setTargetLanguage(mapLang(targetLang))
                .build()

            val translator = Translation.getClient(options)
            currentTranslator = translator
            currentPair = sourceLang to targetLang

            val conditions = DownloadConditions.Builder()
                .build()

            suspendCancellableCoroutine { cont ->
                translator.downloadModelIfNeeded(conditions)
                    .addOnSuccessListener { cont.resume(Unit) }
                    .addOnFailureListener { cont.resumeWithException(it) }
            }
        }

    suspend fun translate(
        text: String,
        sourceLang: String,
        targetLang: String
    ): Result<String> = runCatching {
        if (text.isBlank()) return@runCatching text

        val hash = sha256(text)
        // Check local cache first
        cacheDao.find(hash, sourceLang, targetLang)?.let {
            return@runCatching it.translatedText
        }

        // Ensure correct translator
        if (currentPair != sourceLang to targetLang || currentTranslator == null) {
            ensureModel(sourceLang, targetLang).getOrThrow()
        }

        val translator = currentTranslator!!
        val translated = suspendCancellableCoroutine { cont ->
            translator.translate(text)
                .addOnSuccessListener { cont.resume(it) }
                .addOnFailureListener { cont.resumeWithException(it) }
        }

        // Cache it
        cacheDao.insert(
            TranslationCache(
                sourceHash = hash,
                sourceLang = sourceLang,
                targetLang = targetLang,
                originalText = text.take(500), // store snippet only
                translatedText = translated
            )
        )
        translated
    }

    /**
     * Translate a long chapter by splitting into paragraphs to stay under ML Kit limits.
     */
    suspend fun translateLongText(
        text: String,
        sourceLang: String,
        targetLang: String,
        onProgress: (Float) -> Unit = {}
    ): Result<String> = runCatching {
        val paragraphs = text.split(Regex("\n\n+")).filter { it.isNotBlank() }
        if (paragraphs.isEmpty()) return@runCatching text

        val results = mutableListOf<String>()
        paragraphs.forEachIndexed { i, p ->
            val t = translate(p, sourceLang, targetLang).getOrThrow()
            results += t
            onProgress((i + 1).toFloat() / paragraphs.size)
        }
        results.joinToString("\n\n")
    }

    fun close() {
        currentTranslator?.close()
        currentTranslator = null
        currentPair = null
    }

    private fun mapLang(code: String): String = when (code.lowercase()) {
        "es", "spanish", "español" -> TranslateLanguage.SPANISH
        "en", "english", "inglés" -> TranslateLanguage.ENGLISH
        "fr", "french", "francés" -> TranslateLanguage.FRENCH
        "de", "german", "alemán" -> TranslateLanguage.GERMAN
        "it", "italian", "italiano" -> TranslateLanguage.ITALIAN
        "pt", "portuguese", "portugués" -> TranslateLanguage.PORTUGUESE
        "zh", "chinese", "chino" -> TranslateLanguage.CHINESE
        "ja", "japanese", "japonés" -> TranslateLanguage.JAPANESE
        "ko", "korean", "coreano" -> TranslateLanguage.KOREAN
        "ru", "russian", "ruso" -> TranslateLanguage.RUSSIAN
        else -> TranslateLanguage.ENGLISH
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
