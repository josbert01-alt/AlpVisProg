package com.vp.alp.ui.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.FeedbackRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Feedback
import com.vp.alp.ui.feedback.FeedbackUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedbackUiState(
    val isLoading: Boolean = false,
    val feedbacks: List<Feedback> = emptyList(),
    val errorMessage: String? = null
)

class FeedbackViewModel(
    private val repository: FeedbackRepository
    ) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedbackUiState())
    val uiState: StateFlow<FeedbackUiState> = _uiState.asStateFlow()


    fun loadFeedbacks(topikId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

//            _uiState.update(fun (data: FeedbackUiState): FeedbackUiState{
//                val newData = FeedbackUiState(isLoading = false, errorMessage = null, feedbacks = data.feedbacks)
//                return newData


                repository.getFeedbacks(topikId)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, feedbacks = list) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    fun sendFeedback(userId: Int, topikId: Int, isiPesan: String) {
        viewModelScope.launch {
            repository.createFeedback(userId, topikId, isiPesan)
                .onSuccess { loadFeedbacks(topikId) }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
        }
    }
    fun deleteFeedback(feedbackId: Int, topikId: Int) {
        viewModelScope.launch {
            repository.deleteFeedback(feedbackId)
                .onSuccess { loadFeedbacks(topikId) }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
        }
    }

    fun sendReply(feedbackId: Int, topikId: Int, balasan: String) {
        viewModelScope.launch {
            repository.replyFeedback(feedbackId, balasan)
                .onSuccess { loadFeedbacks(topikId) }
                .onFailure { error ->
                    _uiState.update { it.copy(errorMessage = error.message) }
                }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                FeedbackViewModel(ServiceLocator.feedbackRepository)
            }
        }
    }

}

