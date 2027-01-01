package com.vp.alp.ui.page

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.PageRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Page
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PageUiState(
    val pages: List<Page> = emptyList(),
    val currentIndex: Int = 0,
    val isOwner: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null
) {
    val currentPage: Page?
        get() = pages.getOrNull(currentIndex)
}

class PageViewModel(
    private val repository: PageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PageUiState())
    val uiState: StateFlow<PageUiState> = _uiState.asStateFlow()

    fun loadPages(topikId: Int) {
        _uiState.update {
            it.copy(isLoading = true, errorMessage = null)
        }

        viewModelScope.launch {
            repository.getPages(topikId)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            pages = result.pages,
                            isOwner = result.isOwner,
                            currentIndex = 0,
                            isLoading = false
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.toUserMessage()
                        )
                    }
                }
        }
    }

    fun nextPage() {
        val state = _uiState.value
        if (state.currentIndex < state.pages.lastIndex) {
            _uiState.update { it.copy(currentIndex = it.currentIndex + 1) }
        }
    }

    fun previousPage() {
        val state = _uiState.value
        if (state.currentIndex > 0) {
            _uiState.update { it.copy(currentIndex = it.currentIndex - 1) }
        }
    }

    fun createPage(
        judul: String,
        isi: String,
        contentResolver: ContentResolver,
        gambarUri: Uri?,
        topikId: Int
    ) {
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val urutan = (_uiState.value.pages.maxOfOrNull { it.urutan } ?: 0) + 1
            repository.createPage(
                judul = judul,
                isi = isi,
                resolver = contentResolver,
                gambarUri = gambarUri,
                urutan = urutan,
                topikId = topikId
            )
                .onSuccess {
                    loadPagesAndSelectLast(topikId)
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.toUserMessage()
                        )
                    }
                }
        }
    }

    private fun loadPagesAndSelectLast(topikId: Int) {
        viewModelScope.launch {
            repository.getPages(topikId)
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(
                            pages = result.pages,
                            isOwner = result.isOwner,
                            currentIndex = result.pages.lastIndex.coerceAtLeast(0),
                            isSaving = false
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.toUserMessage()
                        )
                    }
                }
        }
    }

    fun updatePage(
        page: Page,
        judul: String,
        isi: String,
        contentResolver: ContentResolver,
        gambarUri: Uri?,
        topikId: Int
    ) {
        _uiState.update {
            it.copy(isSaving = true, errorMessage = null)
        }

        viewModelScope.launch {
            repository.updatePage(
                id = page.id,
                judul = judul,
                isi = isi,
                resolver = contentResolver,
                gambarUri = gambarUri,
                urutan = page.urutan
            )
                .onSuccess {
                    repository.getPages(topikId)
                        .onSuccess { result ->
                            _uiState.update {
                                it.copy(
                                    pages = result.pages,
                                    isOwner = result.isOwner,
                                    currentIndex = result.pages.indexOfFirst { p ->
                                        p.id == page.id
                                    }.coerceAtLeast(0),
                                    isSaving = false
                                )
                            }
                        }
                        .onFailure { e ->
                            _uiState.update {
                                it.copy(
                                    isSaving = false,
                                    errorMessage = e.toUserMessage()
                                )
                            }
                        }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.toUserMessage()
                        )
                    }
                }
        }
    }

    fun deletePage(
        page: Page,
        topikId: Int
    ) {
        _uiState.update {
            it.copy(isSaving = true, errorMessage = null)
        }

        viewModelScope.launch {
            repository.deletePage(page.id)
                .onSuccess {
                    repository.getPages(topikId)
                        .onSuccess { result ->
                            _uiState.update {
                                it.copy(
                                    pages = result.pages,
                                    isOwner = result.isOwner,
                                    currentIndex = if (result.pages.isEmpty()) {
                                        0
                                    } else {
                                        it.currentIndex.coerceAtMost(
                                            result.pages.lastIndex
                                        )
                                    },
                                    isSaving = false
                                )
                            }
                        }
                        .onFailure { e ->
                            _uiState.update {
                                it.copy(
                                    isSaving = false,
                                    errorMessage = e.toUserMessage()
                                )
                            }
                        }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            errorMessage = e.toUserMessage()
                        )
                    }
                }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                PageViewModel(ServiceLocator.pageRepository)
            }
        }
    }
}
