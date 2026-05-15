package com.fitscan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitscan.app.data.model.StylePreferences
import com.fitscan.app.data.model.User
import com.fitscan.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    object Success : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    val isLoggedIn: Boolean get() = repository.isLoggedIn

    init {
        if (repository.isLoggedIn) {
            fetchUser()
        }
    }

    private fun fetchUser() {
        viewModelScope.launch {
            _currentUser.value = repository.getUser()
        }
    }

    // ─── Email sign-up ────────────────────────────────────────────────────────
    fun signUpWithEmail(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Please fill in all fields")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("Password must be at least 6 characters")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.signUpWithEmail(name, email, password)
            _uiState.value = if (result.isSuccess) {
                fetchUser()
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.exceptionOrNull()?.message ?: "Sign up failed")
            }
        }
    }

    // ─── Email sign-in ────────────────────────────────────────────────────────
    fun signInWithEmail(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("Please fill in all fields")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.signInWithEmail(email, password)
            _uiState.value = if (result.isSuccess) {
                fetchUser()
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.exceptionOrNull()?.message ?: "Sign in failed")
            }
        }
    }

    // ─── Google sign-in ───────────────────────────────────────────────────────
    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = repository.signInWithGoogle(idToken)
            _uiState.value = if (result.isSuccess) {
                fetchUser()
                AuthUiState.Success
            } else {
                AuthUiState.Error(result.exceptionOrNull()?.message ?: "Google sign in failed")
            }
        }
    }

    // ─── Style quiz ───────────────────────────────────────────────────────────
    fun saveStylePreferences(prefs: StylePreferences) {
        viewModelScope.launch {
            repository.saveStylePreferences(prefs)
            fetchUser()
        }
    }

    // ─── Sign out ─────────────────────────────────────────────────────────────
    fun signOut() {
        repository.signOut()
        _currentUser.value = null
        _uiState.value = AuthUiState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}
