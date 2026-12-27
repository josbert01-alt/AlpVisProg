package com.vp.alp.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.CourseRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Course
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh kondisi layar Search dalam satu objek. */
data class SearchUiState(
    val isLoading: Boolean = false,
    val sudahCari: Boolean = false, // false = belum pernah mengetik apa-apa
    val courses: List<Course> = emptyList(),
    val errorMessage: String? = null,
)

class SearchViewModel(
    private val repository: CourseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    /** Dipanggil setiap kali teks di kolom pencarian berubah. */
    fun search(keyword: String) {
        searchJob?.cancel() // batalkan pencarian sebelumnya

        if (keyword.isBlank()) {
            _uiState.value = SearchUiState()
            return
        }

        searchJob = viewModelScope.launch {
            delay(400) // tunggu sampai user berhenti mengetik
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.searchCourses(keyword)
                .onSuccess { courses ->
                    _uiState.update { it.copy(isLoading = false, sudahCari = true, courses = courses) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.toUserMessage()) }
                }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SearchViewModel(ServiceLocator.courseRepository) }
        }
    }
}
