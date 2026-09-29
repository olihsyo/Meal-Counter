package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(private val context: Context) {

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (e: Exception) {
        Log.w("AuthRepository", "Firebase Auth not available, running in local/demo mode: ${e.message}")
        null
    }

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isGuest = MutableStateFlow(false)
    val isGuest: StateFlow<Boolean> = _isGuest.asStateFlow()

    init {
        val fbUser = auth?.currentUser
        if (fbUser != null) {
            _currentUser.value = fbUser.toDomainUser()
        }
    }

    suspend fun signInWithEmail(email: String, pass: String): Result<User> {
        val authInstance = auth
        return if (authInstance != null) {
            try {
                val authResult = authInstance.signInWithEmailAndPassword(email, pass).await()
                val user = authResult.user?.toDomainUser() ?: User(id = "user_${System.currentTimeMillis()}", name = email.substringBefore("@"), email = email)
                _currentUser.value = user
                _isGuest.value = false
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            // Local fallback
            val user = User(id = "local_${email.hashCode()}", name = email.substringBefore("@"), email = email)
            _currentUser.value = user
            _isGuest.value = false
            Result.success(user)
        }
    }

    suspend fun signUpWithEmail(name: String, email: String, pass: String): Result<User> {
        val authInstance = auth
        return if (authInstance != null) {
            try {
                val authResult = authInstance.createUserWithEmailAndPassword(email, pass).await()
                val user = authResult.user?.toDomainUser(name) ?: User(id = "user_${System.currentTimeMillis()}", name = name, email = email)
                _currentUser.value = user
                _isGuest.value = false
                Result.success(user)
            } catch (e: Exception) {
                Result.failure(e)
            }
        } else {
            val user = User(id = "local_${email.hashCode()}", name = name, email = email)
            _currentUser.value = user
            _isGuest.value = false
            Result.success(user)
        }
    }

    fun continueAsGuest(): User {
        val guestUser = User(
            id = "guest_rahim_01",
            name = "Rahim Ahmed",
            email = "rahim.mess@demo.local",
            phone = "+8801700000000",
            currentMessId = "demo_mess_ctg"
        )
        _currentUser.value = guestUser
        _isGuest.value = true
        return guestUser
    }

    fun updateProfile(name: String, phone: String) {
        val current = _currentUser.value ?: return
        _currentUser.value = current.copy(name = name, phone = phone)
    }

    fun updateCurrentMessId(messId: String) {
        val current = _currentUser.value ?: return
        _currentUser.value = current.copy(currentMessId = messId)
    }

    fun signOut() {
        try {
            auth?.signOut()
        } catch (_: Exception) {}
        _currentUser.value = null
        _isGuest.value = false
    }

    private fun FirebaseUser.toDomainUser(fallbackName: String = ""): User {
        return User(
            id = uid,
            name = displayName?.takeIf { it.isNotBlank() } ?: fallbackName.takeIf { it.isNotBlank() } ?: email?.substringBefore("@") ?: "Mess Member",
            email = email ?: "",
            phone = phoneNumber ?: ""
        )
    }
}
