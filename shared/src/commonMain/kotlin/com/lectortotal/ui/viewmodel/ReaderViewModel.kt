package com.lectortotal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lectortotal.data.repository.BookRepository
import com.lectortotal.di.AppGlobals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReaderUiState(
    val chapterTitle: String = "",
    val content: String = "",
    val translatedText: String? = null,
    val showTranslation: Boolean = false,
    val isTranslating: Boolean = false,
    val translationProgress: Float = 0f,
    val currentIndex: Int = 0,
    val totalChapters: Int = 0,
    val bookId: Long = 0,
    val error: String? = null
)

/**
 * Callbacks de plataforma (Android) para TTS y traducción.
 * Se registran desde MainActivity / CompositionLocal.
 */
object ReaderPlatform {
    var speak: ((String) -> Unit)? = null
    var stopSpeak: (() -> Unit)? = null
    var translate: (suspend (String, String, String, (Float) -> Unit) -> Result<String>)? = null
}

class ReaderViewModel(
    private val bookRepository: BookRepository? = AppGlobals.container?.bookRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReaderUiState())
    val uiState: StateFlow<ReaderUiState> = _uiState.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    fun loadBook(bookId: Long) {
        if (bookRepository == null) return
        viewModelScope.launch {
            val book = bookRepository.getBook(bookId) ?: return@launch
            val chapters = bookRepository.getChaptersOnce(bookId)
            val index = book.currentChapter.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
            val chapter = chapters.getOrNull(index)
            _uiState.update {
                it.copy(
                    bookId = bookId,
                    chapterTitle = chapter?.title ?: book.title,
                    content = chapter?.content ?: "",
                    translatedText = chapter?.translatedContent,
                    currentIndex = index,
                    totalChapters = chapters.size,
                    error = null
                )
            }
        }
    }

    fun nextChapter() {
        val state = _uiState.value
        if (state.currentIndex < state.totalChapters - 1) {
            loadChapter(state.bookId, state.currentIndex + 1)
        }
    }

    fun prevChapter() {
        val state = _uiState.value
        if (state.currentIndex > 0) {
            loadChapter(state.bookId, state.currentIndex - 1)
        }
    }

    private fun loadChapter(bookId: Long, index: Int) {
        if (bookRepository == null) return
        viewModelScope.launch {
            val chapter = bookRepository.getChapterByIndex(bookId, index) ?: return@launch
            bookRepository.updateProgress(bookId, index, 0)
            stopTts()
            _uiState.update {
                it.copy(
                    chapterTitle = chapter.title,
                    content = chapter.content,
                    translatedText = chapter.translatedContent,
                    currentIndex = index,
                    showTranslation = false,
                    error = null
                )
            }
        }
    }

    fun toggleTranslation() {
        val state = _uiState.value
        if (state.showTranslation) {
            _uiState.update { it.copy(showTranslation = false) }
            return
        }
        // Si ya hay traducción cacheada, mostrarla
        if (!state.translatedText.isNullOrBlank()) {
            _uiState.update { it.copy(showTranslation = true) }
            return
        }
        // Traducir
        val translateFn = ReaderPlatform.translate ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isTranslating = true, translationProgress = 0f, error = null) }
            val result = translateFn(state.content, "auto", "es") { progress ->
                _uiState.update { it.copy(translationProgress = progress) }
            }
            result.fold(
                onSuccess = { translated ->
                    // Guardar en DB
                    bookRepository?.let { repo ->
                        val chapter = repo.getChapterByIndex(state.bookId, state.currentIndex)
                        if (chapter != null) {
                            repo.updateChapterTranslation(chapter.id, translated)
                        }
                    }
                    _uiState.update {
                        it.copy(
                            translatedText = translated,
                            showTranslation = true,
                            isTranslating = false,
                            translationProgress = 1f
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update {
                        it.copy(
                            isTranslating = false,
                            error = e.message ?: "Error al traducir"
                        )
                    }
                }
            )
        }
    }

    fun speakCurrent() {
        val state = _uiState.value
        val text = if (state.showTranslation && !state.translatedText.isNullOrBlank()) {
            state.translatedText
        } else {
            state.content
        }
        if (text.isBlank()) return
        _isSpeaking.value = true
        ReaderPlatform.speak?.invoke(text) ?: run { _isSpeaking.value = false }
    }

    fun stopTts() {
        ReaderPlatform.stopSpeak?.invoke()
        _isSpeaking.value = false
    }

    override fun onCleared() {
        stopTts()
        super.onCleared()
    }
}
