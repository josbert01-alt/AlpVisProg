package com.vp.alp.data.repository

import android.util.Log
import com.vp.alp.data.remote.AlpApi
import com.vp.alp.domain.model.Auth
import com.vp.alp.domain.model.Login
import com.vp.alp.domain.model.Register
import retrofit2.Response

class AuthRepository(
    private val api: AlpApi
) {

    suspend fun login(email: String, password: String ): Response<Auth> {
        return api.login(
            Login(email, password)
        )
    }

    suspend fun register(nama: String, email: String,password: String ): Response<Auth> {
        Log.d("Register REPOSITORY AUTH called", "REPOSITORY AUTH nama : ${nama}, ${email}, ${password}")
        return api.register(
            Register(nama, email, password)
        )
    }
}