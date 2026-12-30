package com.vp.alp.ui.profile

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.repository.UserRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Profile
import com.vp.alp.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh kondisi layar Edit Profile dalam satu objek. */
data class EditProfileUiState(
    val profile: Profile? = null, // null = datanya belum ada
    val isSaving: Boolean = false,
    val selesai: Boolean = false, // true = nama dan bio sudah tersimpan
    val errorMessage: String? = null,
)

class EditProfileViewModel(
    private val repository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    /** Ambil data lama, supaya kolomnya sudah terisi. */
    fun loadProfile() {
        _uiState.update { it.copy(errorMessage = null) }
        viewModelScope.launch {
            repository.getMyProfile()
                .onSuccess { profile -> _uiState.update { it.copy(profile = profile) } }
                .onFailure { e -> _uiState.update { it.copy(errorMessage = e.toUserMessage()) } }
        }
    }

    fun saveProfile(nama: String, bio: String) {
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            repository.updateMyProfile(nama, bio)
                .onSuccess { _uiState.update { it.copy(isSaving = false, selesai = true) } }
                .onFailure { e ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = e.toUserMessage()) }
                }
        }
    }

    /** Dipanggil setelah user memilih foto dari galeri. */
    fun uploadFoto(contentResolver: ContentResolver, uri: Uri) {
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            repository.uploadFoto(contentResolver, uri)
                .onSuccess { profile ->
                    _uiState.update { it.copy(isSaving = false, profile = profile) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = e.toUserMessage()) }
                }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { EditProfileViewModel(ServiceLocator.userRepository) }
        }
    }
}
