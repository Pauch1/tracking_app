package com.trackingapp.domain.model

/**
 * User account information
 */
data class User(
    val id: String,
    val email: String,
    val displayName: String?,
    val photoUrl: String?,
    val isSignedIn: Boolean = false
)

/**
 * Authentication state
 */
sealed class AuthState {
    data object Loading : AuthState()
    data object SignedOut : AuthState()
    data class SignedIn(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}
