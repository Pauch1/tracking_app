package com.trackingapp.data.remote

import android.content.Context
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.FileContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File as DriveFile
import com.trackingapp.domain.model.CloudStorageInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Collections
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GoogleDriveService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var driveService: Drive? = null
    private var appFolderId: String? = null

    companion object {
        private const val APP_FOLDER_NAME = "TrackingApp"
        private const val FOLDER_MIME_TYPE = "application/vnd.google-apps.folder"
    }

    fun isSignedIn(): Boolean {
        return GoogleSignIn.getLastSignedInAccount(context) != null
    }

    private fun getDriveService(): Drive? {
        if (driveService != null) return driveService

        val account = GoogleSignIn.getLastSignedInAccount(context) ?: return null

        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            Collections.singleton(DriveScopes.DRIVE_FILE)
        ).apply {
            selectedAccount = account.account
        }

        driveService = Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("TrackingApp")
            .build()

        return driveService
    }

    suspend fun getOrCreateAppFolder(): String? = withContext(Dispatchers.IO) {
        if (appFolderId != null) return@withContext appFolderId

        val drive = getDriveService() ?: return@withContext null

        try {
            // Search for existing folder
            val result = drive.files().list()
                .setQ("mimeType='$FOLDER_MIME_TYPE' and name='$APP_FOLDER_NAME' and trashed=false")
                .setSpaces("drive")
                .execute()

            if (result.files.isNotEmpty()) {
                appFolderId = result.files[0].id
                return@withContext appFolderId
            }

            // Create new folder
            val folderMetadata = DriveFile().apply {
                name = APP_FOLDER_NAME
                mimeType = FOLDER_MIME_TYPE
            }

            val folder = drive.files().create(folderMetadata)
                .setFields("id")
                .execute()

            appFolderId = folder.id
            appFolderId
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun uploadFile(
        file: File,
        fileName: String,
        mimeType: String,
        folderId: String?
    ): String? = withContext(Dispatchers.IO) {
        val drive = getDriveService() ?: return@withContext null

        try {
            val fileMetadata = DriveFile().apply {
                name = fileName
                if (folderId != null) {
                    parents = listOf(folderId)
                }
            }

            val mediaContent = FileContent(mimeType, file)

            val uploadedFile = drive.files().create(fileMetadata, mediaContent)
                .setFields("id, webViewLink")
                .execute()

            // Return the file ID as cloud URL
            uploadedFile.id
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun downloadFile(fileId: String, destination: File): Boolean = withContext(Dispatchers.IO) {
        val drive = getDriveService() ?: return@withContext false

        try {
            FileOutputStream(destination).use { outputStream ->
                drive.files().get(fileId)
                    .executeMediaAndDownloadTo(outputStream)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun deleteFile(fileId: String): Boolean = withContext(Dispatchers.IO) {
        val drive = getDriveService() ?: return@withContext false

        try {
            drive.files().delete(fileId).execute()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getStorageQuota(): CloudStorageInfo = withContext(Dispatchers.IO) {
        val drive = getDriveService()
            ?: return@withContext CloudStorageInfo(0, 0, 0)

        try {
            val about = drive.about().get()
                .setFields("storageQuota")
                .execute()

            val quota = about.storageQuota
            CloudStorageInfo(
                totalBytes = quota.limit ?: 0,
                usedBytes = quota.usage ?: 0,
                appUsedBytes = quota.usageInDrive ?: 0
            )
        } catch (e: Exception) {
            e.printStackTrace()
            CloudStorageInfo(0, 0, 0)
        }
    }

    suspend fun listFilesInFolder(folderId: String): List<DriveFile> = withContext(Dispatchers.IO) {
        val drive = getDriveService() ?: return@withContext emptyList()

        try {
            val result = drive.files().list()
                .setQ("'$folderId' in parents and trashed=false")
                .setSpaces("drive")
                .setFields("files(id, name, mimeType, size, createdTime)")
                .execute()

            result.files ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun signOut() {
        driveService = null
        appFolderId = null
    }
}
