package com.trackingapp.domain.repository

import com.trackingapp.domain.model.MediaItem
import com.trackingapp.domain.model.SyncStatus
import com.trackingapp.domain.model.User
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for cloud sync operations
 */
interface SyncRepository {
    
    /**
     * Current sync state
     */
    val syncState: Flow<SyncState>
    
    /**
     * Current user authentication state
     */
    val currentUser: Flow<User?>
    
    /**
     * Sign in with Google
     */
    suspend fun signInWithGoogle(idToken: String): Result<User>
    
    /**
     * Sign out
     */
    suspend fun signOut(): Result<Unit>
    
    /**
     * Check if user is signed in
     */
    suspend fun isSignedIn(): Boolean
    
    /**
     * Get current signed-in user
     */
    suspend fun getCurrentUser(): User?
    
    /**
     * Upload a single media item to cloud
     */
    suspend fun uploadMedia(mediaItem: MediaItem): Result<String>
    
    /**
     * Upload all pending media items
     */
    suspend fun uploadAllPending(): Result<UploadResult>
    
    /**
     * Download media from cloud
     */
    suspend fun downloadMedia(cloudUrl: String, localPath: String): Result<Unit>
    
    /**
     * Sync all media with cloud (download any missing from cloud)
     */
    suspend fun syncFromCloud(): Result<SyncResult>
    
    /**
     * Delete media from cloud
     */
    suspend fun deleteFromCloud(cloudUrl: String): Result<Unit>
    
    /**
     * Get cloud storage usage
     */
    suspend fun getCloudStorageUsage(): Result<CloudStorageInfo>
    
    /**
     * Cancel ongoing uploads
     */
    suspend fun cancelUploads()
    
    /**
     * Retry failed uploads
     */
    suspend fun retryFailedUploads(): Result<UploadResult>
}

/**
 * Current sync state
 */
sealed class SyncState {
    data object Idle : SyncState()
    data class Syncing(val progress: Float, val currentItem: String?) : SyncState()
    data class Error(val message: String) : SyncState()
    data object Completed : SyncState()
}

/**
 * Result of upload operation
 */
data class UploadResult(
    val successCount: Int,
    val failedCount: Int,
    val skippedCount: Int
)

/**
 * Result of sync operation
 */
data class SyncResult(
    val downloadedCount: Int,
    val uploadedCount: Int,
    val failedCount: Int
)

/**
 * Cloud storage information
 */
data class CloudStorageInfo(
    val usedBytes: Long,
    val totalBytes: Long,
    val mediaCount: Int
) {
    val usedPercentage: Float get() = if (totalBytes > 0) usedBytes.toFloat() / totalBytes else 0f
    val usedGb: Double get() = usedBytes / (1024.0 * 1024.0 * 1024.0)
    val totalGb: Double get() = totalBytes / (1024.0 * 1024.0 * 1024.0)
}
