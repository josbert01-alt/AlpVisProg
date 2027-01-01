
package com.vp.alp.ui.topic

import com.vp.alp.data.repository.CourseRepository
import com.vp.alp.data.repository.EnrollmentRepository
import com.vp.alp.domain.model.Course
import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.TopicRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Topic
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TopicUiState(
    val isLoading: Boolean = false,
    val topics: List<Topic> = emptyList(),
    val errorMessage: String? = null,
    val isOwner: Boolean = false,
    val updatedCourse: Course? = null,
    val isCourseDeleted: Boolean = false,
)

class TopicViewModel(
    private val repository: TopicRepository,
    private val courseRepository: CourseRepository,
    private val enrollmentRepository: EnrollmentRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(TopicUiState())
    val uiState: StateFlow<TopicUiState> = _uiState.asStateFlow()

    fun loadTopics(courseId: Int) {
        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            repository.getTopics(courseId)
                .onSuccess { topics ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            topics = topics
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
    /** Tombol tambah/edit/delete hanya muncul kalau user pemilik course. */
    fun loadOwnership(courseId: Int) {
        viewModelScope.launch {
            enrollmentRepository.getStatus(courseId)
                .onSuccess { status -> _uiState.update { it.copy(isOwner = status.pemilik) } }
        }
    }

    fun updateCourse(
        contentResolver: ContentResolver,
        courseId: Int,
        judul: String,
        deskripsi: String,
        gambarUri: Uri?,
    ) {
        viewModelScope.launch {
            courseRepository.updateCourse(contentResolver, courseId, judul, deskripsi, gambarUri)
                .onSuccess { course -> _uiState.update { it.copy(updatedCourse = course) } }
                .onFailure(::showError)
        }
    }

    fun deleteCourse(courseId: Int) {
        viewModelScope.launch {
            courseRepository.deleteCourse(courseId)
                .onSuccess { _uiState.update { it.copy(isCourseDeleted = true) } }
                .onFailure(::showError)
        }
    }

    fun updateTopic(
        contentResolver: ContentResolver,
        topic: Topic,
        judul: String,
        deskripsi: String,
        gambarUri: Uri?,
    ) {
        viewModelScope.launch {
            repository.updateTopic(contentResolver, topic.id, judul, deskripsi, gambarUri)
                .onSuccess { loadTopics(topic.courseId) }
                .onFailure(::showError)
        }
    }

    fun deleteTopic(topic: Topic) {
        viewModelScope.launch {
            repository.deleteTopic(topic.id)
                .onSuccess { loadTopics(topic.courseId) }
                .onFailure(::showError)
        }
    }

    private fun showError(e: Throwable) {
        _uiState.update { it.copy(errorMessage = e.toUserMessage()) }
    }

    fun createTopic(
        judul: String,
        deskripsi: String,
        contentResolver: ContentResolver,
        gambarUri: Uri?,
        urutan: Int,
        courseId: Int
    ) {
        viewModelScope.launch {
            repository.createTopic(
                judul = judul,
                deskripsi = deskripsi,
                contentResolver = contentResolver,
                gambarUri = gambarUri,
                urutan = urutan,
                courseId = courseId
            )
                .onSuccess {
                    loadTopics(courseId)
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
            initializer {
                TopicViewModel(
                    ServiceLocator.topicRepository,
                    ServiceLocator.courseRepository,
                    ServiceLocator.enrollmentRepository,
                )
            }
        }
    }
}
