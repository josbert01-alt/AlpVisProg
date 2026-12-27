package com.vp.alp.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.AuthRepository
import com.vp.alp.data.repository.UserRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Profile
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** profile null = datanya belum ada (masih loading atau error). */
data class ProfileUiState(
    val profile: Profile? = null,
    val errorMessage: String? = null,
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfile() {
        _uiState.update { it.copy(errorMessage = null) }
        viewModelScope.launch {
            userRepository.getMyProfile()
                .onSuccess { profile ->
                    _uiState.update { it.copy(profile = profile) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(errorMessage = e.toUserMessage()) }
                }
        }
    }

    /** Hapus token di HP dan kosongkan data profil. */
    fun logout() {
        authRepository.logout()
        _uiState.value = ProfileUiState()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ProfileViewModel(ServiceLocator.userRepository, ServiceLocator.authRepository)
            }
        }
    }
}
