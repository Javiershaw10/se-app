package com.example.software_engineering.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.software_engineering.data.AuthRepository
import com.example.software_engineering.model.LoginUiState
import com.example.software_engineering.model.RegisterUiState
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository()

    val isAlreadyLoggedIn: Boolean
        get() = FirebaseAuth.getInstance().currentUser != null

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState: StateFlow<LoginUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState: StateFlow<RegisterUiState> = _registerState.asStateFlow()

    private val _resetSent = MutableStateFlow(false)
    val resetSent: StateFlow<Boolean> = _resetSent.asStateFlow()

    private val _resetError = MutableStateFlow<String?>(null)
    val resetError: StateFlow<String?> = _resetError.asStateFlow()

    // ── Login ────────────────────────────────────────────────────────────────

    fun onLoginEmailChange(email: String) =
        _loginState.update { it.copy(email = email, errorMessage = null) }

    fun onLoginPasswordChange(password: String) =
        _loginState.update { it.copy(password = password, errorMessage = null) }

    fun login() {
        val s = _loginState.value
        if (!validateLogin(s.email, s.password)) return
        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.login(s.email, s.password)
                .onSuccess { _loginState.update { it.copy(isLoading = false, isLoggedIn = true) } }
                .onFailure { e ->
                    _loginState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Login failed") }
                }
        }
    }

    // ── Register ─────────────────────────────────────────────────────────────

    fun onRegisterNameChange(name: String) =
        _registerState.update { it.copy(name = name, errorMessage = null) }

    fun onRegisterEmailChange(email: String) =
        _registerState.update { it.copy(email = email, errorMessage = null) }

    fun onRegisterPasswordChange(password: String) =
        _registerState.update { it.copy(password = password, errorMessage = null) }

    fun onRegisterConfirmPasswordChange(confirmPassword: String) =
        _registerState.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }

    fun register() {
        val s = _registerState.value
        if (!validateRegister(s.name, s.email, s.password, s.confirmPassword)) return
        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.register(s.name, s.email, s.password)
                .onSuccess { _registerState.update { it.copy(isLoading = false, isRegistered = true) } }
                .onFailure { e ->
                    _registerState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Registration failed") }
                }
        }
    }

    // ── Forgot password ───────────────────────────────────────────────────────

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _resetError.value = "Email is required"
            return
        }
        viewModelScope.launch {
            repository.sendPasswordReset(email)
                .onSuccess { _resetSent.value = true }
                .onFailure { e -> _resetError.value = e.message ?: "Failed to send reset email" }
        }
    }

    // ── Sign out ─────────────────────────────────────────────────────────────

    fun signOut() = repository.signOut()

    // ── Validation ───────────────────────────────────────────────────────────

    private fun validateLogin(email: String, password: String): Boolean = when {
        email.isBlank() -> { _loginState.update { it.copy(errorMessage = "Email is required") }; false }
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
            _loginState.update { it.copy(errorMessage = "Enter a valid email address") }; false
        }
        password.isBlank() -> { _loginState.update { it.copy(errorMessage = "Password is required") }; false }
        else -> true
    }

    private fun validateRegister(name: String, email: String, password: String, confirm: String): Boolean = when {
        name.isBlank() -> { _registerState.update { it.copy(errorMessage = "Username is required") }; false }
        email.isBlank() -> { _registerState.update { it.copy(errorMessage = "Email is required") }; false }
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
            _registerState.update { it.copy(errorMessage = "Enter a valid email address") }; false
        }
        password.length < 6 -> {
            _registerState.update { it.copy(errorMessage = "Password must be at least 6 characters") }; false
        }
        password != confirm -> { _registerState.update { it.copy(errorMessage = "Passwords do not match") }; false }
        else -> true
    }
}
