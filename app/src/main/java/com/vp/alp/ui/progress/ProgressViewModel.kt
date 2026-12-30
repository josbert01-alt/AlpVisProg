package com.vp.alp.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.EnrollmentRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Course
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Seluruh kondisi layar My Progress dalam satu objek. */
data class ProgressUiState(
    val isLoading: Boolean = true,
    val courses: List<Course> = emptyList(),
    val errorMessage: String? = null,
)

class ProgressViewModel(
    private val repository: EnrollmentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProgressUiState())
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    fun loadCourses() {
        _uiState.value = ProgressUiState(isLoading = true)
        viewModelScope.launch {
            repository.getMyCourses()
                .onSuccess { courses ->
                    _uiState.value = ProgressUiState(isLoading = false, courses = courses)
                }
                .onFailure { e ->
                    _uiState.value = ProgressUiState(isLoading = false, errorMessage = e.toUserMessage())
                }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ProgressViewModel(ServiceLocator.enrollmentRepository) }
        }
    }
}
