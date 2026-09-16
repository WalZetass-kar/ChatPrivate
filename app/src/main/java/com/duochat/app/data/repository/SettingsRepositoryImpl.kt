package com.duochat.app.data.repository

import com.duochat.app.data.local.SessionDataStore
import com.duochat.app.domain.model.UserSettings
import com.duochat.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class SettingsRepositoryImpl(
    private val sessionDataStore: SessionDataStore
) : SettingsRepository {

    override val userSettings: Flow<UserSettings> = sessionDataStore.userSettingsFlow

    override suspend fun updateSettings(update: (UserSettings) -> UserSettings) {
        sessionDataStore.updateSettings(update)
    }
}
