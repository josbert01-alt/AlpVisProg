
package com.vp.alp.data.repository

import android.util.Log
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.data.local.TokenManager
import com.vp.alp.domain.model.Auth
import com.vp.alp.domain.model.Login
import com.vp.alp.domain.model.Register
import retrofit2.Response

class AuthRepository(
    private val api: AlpApi,
    private val tokenManager: TokenManager
) {

    suspend fun login(email: String, password: String): Response<Auth> {
        val response = api.login(Login(email, password))

        if (response.isSuccessful) {
            val token = response.body()?.token

            if (!token.isNullOrBlank()) {
                tokenManager.saveToken(token)
            }
        }

        return response
    }

    suspend fun register(
        nama: String,
        email: String,
        password: String
    ): Response<Auth> {
        Log.d("Register", "Register dipanggil: $nama, $email")

        return api.register(Register(nama, email, password))
    }

    fun logout() {
        tokenManager.clearToken()
    }
}
