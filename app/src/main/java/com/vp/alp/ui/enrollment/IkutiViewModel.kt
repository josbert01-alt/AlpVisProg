package com.vp.alp.ui.enrollment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.EnrollmentRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.StatusIkuti
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** status null = belum tahu (masih loading atau error). */
data class IkutiUiState(
    val isLoading: Boolean = true,
    val status: StatusIkuti? = null,
    val errorMessage: String? = null,
)

class IkutiViewModel(
    private val repository: EnrollmentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(IkutiUiState())
    val uiState: StateFlow<IkutiUiState> = _uiState.asStateFlow()

    fun loadStatus(courseId: Int) {
        viewModelScope.launch {
            tampilkan(repository.getStatus(courseId))
        }
    }

    fun ikuti(courseId: Int) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            tampilkan(repository.ikuti(courseId))
        }
    }

    fun berhenti(courseId: Int) {
        _uiState.value = _uiState.value.copy(isLoading = true)
        viewModelScope.launch {
            tampilkan(repository.berhenti(courseId))
        }
    }

    // ketiga fungsi di atas sama-sama menerima StatusIkuti terbaru dari server
    private fun tampilkan(hasil: Result<StatusIkuti>) {
        hasil
            .onSuccess { _uiState.value = IkutiUiState(isLoading = false, status = it) }
            .onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.toUserMessage())
            }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { IkutiViewModel(ServiceLocator.enrollmentRepository) }
        }
    }
}
