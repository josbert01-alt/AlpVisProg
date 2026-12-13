
package com.vp.alp.ui.topic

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
)

class TopicViewModel(
    private val repository: TopicRepository,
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
    fun createTopic(
        judul: String,
        deskripsi: String,
        gambar: String,
        urutan: Int,
        courseId: Int
    ) {
        viewModelScope.launch {
            repository.createTopic(
                judul = judul,
                deskripsi = deskripsi,
                gambar = gambar,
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
                TopicViewModel(ServiceLocator.topicRepository)
            }
        }
    }
}
