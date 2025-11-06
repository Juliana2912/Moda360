package com.onkot.moda360.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.onkot.moda360.model.AuthResponse
import com.onkot.moda360.repository.AuthRepository

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val auth: AuthResponse) : AuthState()
    data class SuccessWithProfile(val auth: AuthResponse, val profileJson: String) : AuthState()
    data class Error(val message: String?) : AuthState()
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepo = AuthRepository(application.applicationContext)

    private val _state = MutableLiveData<AuthState>(AuthState.Idle)
    val state: LiveData<AuthState> = _state

    fun signIn(email: String, password: String) {
        _state.postValue(AuthState.Loading)
        authRepo.signIn(email, password) { result ->
            result.onSuccess { authResp ->
                // si tenemos user id y access token, obtener perfil
                val userId = authResp.user?.id
                val access = authResp.accessToken
                if (!userId.isNullOrEmpty() && !access.isNullOrEmpty()) {
                    authRepo.getProfile(userId, access) { profileResult ->
                        profileResult.onSuccess { profileJson ->
                            _state.postValue(AuthState.SuccessWithProfile(authResp, profileJson))
                        }
                        profileResult.onFailure { err ->
                            // si falla obtener perfil, igualmente retornar success con auth
                            _state.postValue(AuthState.Success(authResp))
                        }
                    }
                } else {
                    _state.postValue(AuthState.Success(authResp))
                }
            }
            result.onFailure { throwable ->
                _state.postValue(AuthState.Error(throwable.message))
            }
        }
    }
}
