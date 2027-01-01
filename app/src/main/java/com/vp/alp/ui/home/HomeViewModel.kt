package com.vp.alp.ui.home

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.CourseRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Course
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh kondisi layar Menu Utama dalam satu objek. */
data class HomeUiState(
    val isLoading: Boolean = false,
    val courses: List<Course> = emptyList(),
    val errorMessage: String? = null,
)

class HomeViewModel(
    private val repository: CourseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /** Dipanggil saat layar pertama dibuka atau saat user menekan "Coba lagi". */
    fun loadCourses() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            repository.getCourses()
                .onSuccess { courses ->
                    _uiState.update { it.copy(isLoading = false, courses = courses) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.toUserMessage()) }
                }
        }
    }

    fun createCourse(
        contentResolver: ContentResolver,
        judul: String,
        deskripsi: String,
        gambarUri: Uri?,
        pembuatId: Int,
    ) {
        viewModelScope.launch {
            repository.createCourse(
                contentResolver = contentResolver,
                judul = judul,
                deskripsi = deskripsi,
                gambarUri = gambarUri,
                pembuatId = pembuatId,
            )
                .onSuccess {
                    loadCourses()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            errorMessage = e.toUserMessage()
                        )
                    }
                }
        }
    }
    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel(ServiceLocator.courseRepository) }
        }
    }
}
