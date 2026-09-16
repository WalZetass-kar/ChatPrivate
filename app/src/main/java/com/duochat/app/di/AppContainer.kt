package com.duochat.app.di

import android.content.Context
import com.duochat.app.data.local.OfflineMessageQueue
import com.duochat.app.data.local.SessionDataStore
import com.duochat.app.data.remote.SupabaseClient
import com.duochat.app.data.repository.AuthRepositoryImpl
import com.duochat.app.data.repository.ChatRepositoryImpl
import com.duochat.app.data.repository.PairingRepositoryImpl
import com.duochat.app.data.repository.SettingsRepositoryImpl
import com.duochat.app.domain.repository.AuthRepository
import com.duochat.app.domain.repository.ChatRepository
import com.duochat.app.domain.repository.PairingRepository
import com.duochat.app.domain.repository.SettingsRepository
import com.duochat.app.security.AesGcmEncryptionService
import com.duochat.app.security.EncryptionService
import com.duochat.app.security.KeystoreManager

class AppContainer(private val context: Context) {

    val keystoreManager: KeystoreManager by lazy {
        KeystoreManager()
    }

    val encryptionService: EncryptionService by lazy {
        AesGcmEncryptionService(keystoreManager)
    }

    val sessionDataStore: SessionDataStore by lazy {
        SessionDataStore(context)
    }

    val supabaseClient: SupabaseClient by lazy {
        SupabaseClient()
    }

    val offlineMessageQueue: OfflineMessageQueue by lazy {
        OfflineMessageQueue()
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(context, sessionDataStore, supabaseClient)
    }

    val pairingRepository: PairingRepository by lazy {
        PairingRepositoryImpl(sessionDataStore, supabaseClient)
    }

    val chatRepository: ChatRepository by lazy {
        ChatRepositoryImpl(context, sessionDataStore, encryptionService, offlineMessageQueue, supabaseClient)
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(sessionDataStore)
    }
}
