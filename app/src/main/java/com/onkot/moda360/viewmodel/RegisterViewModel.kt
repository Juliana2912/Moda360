package com.onkot.moda360.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.onkot.moda360.model.AuthResponse
import com.onkot.moda360.repository.AuthRepository

class RegisterViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepo = AuthRepository(application.applicationContext)

    private val _state = MutableLiveData<AuthState>(AuthState.Idle)
    val state: LiveData<AuthState> = _state

    fun signUp(email: String, password: String, nombreCompleto: String) {
        _state.postValue(AuthState.Loading)
        authRepo.signUp(email, password, nombreCompleto) { result ->
            result.onSuccess { authResp ->
                // intentar obtener perfil si hay user
                val userId = authResp.user?.id
                val access = authResp.accessToken
                if (!userId.isNullOrEmpty() && !access.isNullOrEmpty()) {
                    authRepo.getProfile(userId, access) { profileResult ->
                        profileResult.onSuccess { profileJson ->
                            _state.postValue(AuthState.SuccessWithProfile(authResp, profileJson))
                        }
                        profileResult.onFailure {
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

