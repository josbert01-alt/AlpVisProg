
package com.vp.alp.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.vp.alp.data.remote.dto.UserDto
import com.vp.alp.data.repository.AuthRepository
import com.vp.alp.di.ServiceLocator
import com.vp.alp.domain.model.Auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AuthAction {
    LOGIN,
    REGISTER
}
sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success( val response: Auth, val action: AuthAction ) : AuthUiState
    data class Error( val message: String) : AuthUiState
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState = _uiState.asStateFlow()


    private val _pembuatId = MutableStateFlow<Int?>(null)
    val pembuatId: StateFlow<Int?> = _pembuatId.asStateFlow()

    fun login(email: String, password: String) {

        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            try {
                val response = repository.login(email, password)

                val body = response.body()

                if (response.isSuccessful && body != null) {

                    _pembuatId.value = body.user?.id //mengambil id user untuk fitur create course (william)

                    _uiState.value = AuthUiState.Success(
                        response = body,
                        action = AuthAction.LOGIN
                    )
                } else {
                    _uiState.value = AuthUiState.Error(
                        "Email atau password salah"
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {

                _uiState.value = AuthUiState.Error(
                    "Tidak dapat terhubung ke server"
                )
            }
        }
    }
    fun register(nama: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading

            Log.d("Register fun called", "Register fun called nama : ${nama}, ${email}, ${password}")

            try {
                val response = repository.register(nama, email, password)

                val body = response.body()

                if (response.isSuccessful && body != null) {
                    _uiState.value = AuthUiState.Success(
                        response = body,
                        action = AuthAction.REGISTER
                    )
                } else {
                    _uiState.value = AuthUiState.Error(
                        "Registrasi gagal. Periksa kembali data."
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("REGISTER", "Gagal memproses respons register", e)

                _uiState.value = AuthUiState.Error(
                    "Tidak dapat terhubung ke server"
                )
            }
        }
    }

    fun resetState() {_uiState.value = AuthUiState.Idle}

    companion object {
        val Factory = viewModelFactory {
            initializer {
                AuthViewModel(ServiceLocator.authRepository)
            }
        }
    }
}
