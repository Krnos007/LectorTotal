package com.lectortotal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lectortotal.data.entity.Book
import com.lectortotal.data.repository.BookRepository
import com.lectortotal.di.AppGlobals
import com.lectortotal.util.LoadedDocument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val bookRepository: BookRepository? = AppGlobals.container?.bookRepository
) : ViewModel() {

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = if (bookRepository != null) {
        bookRepository.getAllBooks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    } else {
        _books.asStateFlow()
    }

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _importError = MutableStateFlow<String?>(null)
    val importError: StateFlow<String?> = _importError.asStateFlow()

    /** Llamar tras cargar el documento con DocumentLoader */
    fun onDocumentLoaded(result: Result<LoadedDocument>) {
        viewModelScope.launch {
            _isImporting.value = true
            _importError.value = null
            result.fold(
                onSuccess = { loaded ->
                    val repo = bookRepository ?: return@fold
                    val bookId = repo.insertBook(loaded.book)
                    val chapters = loaded.chapters.map { it.copy(bookId = bookId) }
                    repo.insertChapters(chapters)
                },
                onFailure = { e ->
                    _importError.value = e.message ?: "Error al importar"
                }
            )
            _isImporting.value = false
        }
    }

    fun clearImportError() {
        _importError.value = null
    }

    fun deleteBook(id: Long) {
        viewModelScope.launch {
            bookRepository?.deleteBook(id)
        }
    }
}
