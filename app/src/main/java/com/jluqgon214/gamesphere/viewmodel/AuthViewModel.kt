package com.jluqgon214.gamesphere.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val TAG = "AuthViewModel"

    private val _currentUser = MutableStateFlow<FirebaseUser?>(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // StateFlow para controlar el flujo de Google Sign-In
    private val _triggerGoogleSignIn = MutableStateFlow(false)
    val triggerGoogleSignIn: StateFlow<Boolean> = _triggerGoogleSignIn.asStateFlow()

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun setError(message: String?) { // Para que MainActivity pueda establecer errores de Google Sign-In
        _error.value = message
        Log.e(TAG, "Error set: $message")
    }

    fun registerUser(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _error.value = "Email and password cannot be empty."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                auth.createUserWithEmailAndPassword(email, pass).await()
                Log.i(TAG, "Registration successful for $email")
            } catch (e: Exception) {
                Log.e(TAG, "Registration failed: ${e.message}", e)
                _error.value = e.message ?: "Registration failed."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loginUser(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _error.value = "Email and password cannot be empty."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                auth.signInWithEmailAndPassword(email, pass).await()
                Log.i(TAG, "Login successful for $email")
            } catch (e: Exception) {
                Log.e(TAG, "Login failed: ${e.message}", e)
                _error.value = e.message ?: "Login failed."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun initiateGoogleSignIn() {
        Log.d(TAG, "Initiating Google Sign-In flow via ViewModel.")
        _triggerGoogleSignIn.value = true
    }

    fun onGoogleSignInLaunched() {
        Log.d(TAG, "Resetting Google Sign-In trigger.")
        _triggerGoogleSignIn.value = false
    }

    fun signInWithGoogleCredential(idToken: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                auth.signInWithCredential(credential).await()
                Log.i(TAG, "Firebase Sign-In with Google credential successful.")
            } catch (e: Exception) {
                Log.e(TAG, "Firebase Sign-In with Google credential failed: ${e.message}", e)
                _error.value = "Google Sign-In failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                auth.signOut()
                // Considerar si es necesario desautenticar de Google también, hecho en MainActivity si es necesario
                Log.i(TAG, "User logged out from Firebase.")
            } catch (e: Exception) {
                Log.e(TAG, "Error during logout: ${e.message}", e)
                _error.value = "Logout failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // El AuthStateListener se remueve automáticamente con el ciclo de vida del ViewModel si se usa Firebase KTX
        // y el listener se añade en init como se ha hecho.
    }
}
