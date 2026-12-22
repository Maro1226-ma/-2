package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.UserCloudProfile
import com.example.data.UserCloudRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

sealed interface CloudSyncState {
    data object Idle : CloudSyncState
    data object Syncing : CloudSyncState
    data object Synced : CloudSyncState
    data class Error(val message: String) : CloudSyncState
}

class CloudSyncViewModel(
    private val repository: UserCloudRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _cloudSyncState = MutableStateFlow<CloudSyncState>(CloudSyncState.Idle)
    val cloudSyncState: StateFlow<CloudSyncState> = _cloudSyncState.asStateFlow()

    private val _cloudProfile = MutableStateFlow<UserCloudProfile?>(null)
    val cloudProfile: StateFlow<UserCloudProfile?> = _cloudProfile.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeProfile(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _cloudSyncState.value = CloudSyncState.Error(
                        firestoreError?.localizedMessage
                            ?: error.localizedMessage
                            ?: "تعذّر قراءة بيانات السحابة حالياً."
                    )
                }
                .collect { profile ->
                    _cloudProfile.value = profile
                    if (profile != null && _cloudSyncState.value is CloudSyncState.Idle) {
                        _cloudSyncState.value = CloudSyncState.Synced
                    }
                }
        }
    }

    fun syncPrefs(prefs: AppPreferences) {
        viewModelScope.launch {
            _cloudSyncState.value = CloudSyncState.Syncing
            repository.upsertProfileFromPrefs(prefs)
                .onSuccess {
                    _cloudSyncState.value = CloudSyncState.Synced
                }
                .onFailure { error ->
                    _cloudSyncState.value = CloudSyncState.Error(
                        error.localizedMessage ?: "تعذّرت المزامنة مع السحابة. تحقق من الاتصال بالإنترنت."
                    )
                }
        }
    }
}
