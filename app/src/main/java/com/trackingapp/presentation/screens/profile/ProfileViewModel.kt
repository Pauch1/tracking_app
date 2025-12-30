package com.trackingapp.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trackingapp.di.IoDispatcher
import com.trackingapp.domain.model.StorageStats
import com.trackingapp.domain.model.User
import com.trackingapp.domain.repository.MediaRepository
import com.trackingapp.domain.repository.SyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val user: User? = null,
    val storageStats: StorageStats? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val syncRepository: SyncRepository,
    private val mediaRepository: MediaRepository,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUser()
        loadStorageStats()
    }

    private fun loadUser() {
        viewModelScope.launch(ioDispatcher) {
            syncRepository.currentUser.collect { user ->
                _uiState.update { it.copy(user = user) }
            }
        }
    }

    private fun loadStorageStats() {
        viewModelScope.launch(ioDispatcher) {
            mediaRepository.getStorageStats().collect { stats ->
                _uiState.update { it.copy(storageStats = stats) }
            }
        }
    }

    fun signIn() {
        _uiState.update { it.copy(isLoading = true) }
        // Sign in will be triggered from Activity with Google Sign-In intent
    }

    fun handleSignInResult(idToken: String) {
        viewModelScope.launch(ioDispatcher) {
            syncRepository.signInWithGoogle(idToken).fold(
                onSuccess = { user ->
                    _uiState.update { it.copy(user = user, isLoading = false) }
                },
                onFailure = { e ->
                    _uiState.update { 
                        it.copy(error = e.message, isLoading = false) 
                    }
                }
            )
        }
    }

    fun signOut() {
        viewModelScope.launch(ioDispatcher) {
            syncRepository.signOut()
            _uiState.update { it.copy(user = null) }
        }
    }
}
