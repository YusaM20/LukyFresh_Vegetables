package com.example.luky_fresh_vegetables.Viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.luky_fresh_vegetables.Data.Entity.User
import com.example.luky_fresh_vegetables.Repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: UserRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Username dan password tidak boleh kosong")
            return
        }

        _loginState.value = LoginState.Loading
        viewModelScope.launch {
            try {
                val user = repository.loginUser(username, password)
                if (user != null) {
                    _loginState.value = LoginState.Success(user)
                } else {
                    _loginState.value = LoginState.Error("Username atau password salah")
                }
            } catch (e: Exception) {
                _loginState.value = LoginState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun Daftar(
        name: String,
        username: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        if (name.isBlank() || username.isBlank() || email.isBlank() || password.isBlank()) {
            _registerState.value = RegisterState.Error("Semua field harus diisi")
            return
        }

        if (password != confirmPassword) {
            _registerState.value = RegisterState.Error("Password tidak cocok")
            return
        }

        if (password.length < 6) {
            _registerState.value = RegisterState.Error("Password minimal 6 karakter")
            return
        }

        _registerState.value = RegisterState.Loading
        viewModelScope.launch {
            try {
                val user = User(
                    name = name,
                    username = username,
                    email = email,
                    password = password
                )

                val success = repository.registerUser(user)
                if (success) {
                    _registerState.value = RegisterState.Success("Registrasi berhasil")
                } else {
                    _registerState.value = RegisterState.Error("Username atau email sudah terdaftar")
                }
            } catch (e: Exception) {
                _registerState.value = RegisterState.Error("Terjadi kesalahan: ${e.message}")
            }
        }
    }

    fun resetLoginState() {
        _loginState.value = LoginState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = RegisterState.Idle
    }
}

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val user: User) : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class Success(val message: String) : RegisterState()
    data class Error(val message: String) : RegisterState()
}


class AuthViewModelFactory(private val repository: UserRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
