package com.duochat.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.duochat.app.domain.model.User
import com.duochat.app.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "duochat_preferences")

class SessionDataStore(private val context: Context) {

    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val AUTH_ID = stringPreferencesKey("auth_id")
        val NAME = stringPreferencesKey("name")
        val EMAIL = stringPreferencesKey("email")
        val AVATAR_URL = stringPreferencesKey("avatar_url")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val STATUS = stringPreferencesKey("status")
        val PARTNER_ID = stringPreferencesKey("partner_id")
        val PARTNER_DISPLAY_NAME = stringPreferencesKey("partner_display_name")
        val PARTNER_AVATAR_URL = stringPreferencesKey("partner_avatar_url")
        val CONVERSATION_ID = stringPreferencesKey("conversation_id")
        val IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
        val IS_PROFILE_SETUP = booleanPreferencesKey("is_profile_setup")

        // Settings keys
        val NOTIFICATION_ENABLED = booleanPreferencesKey("notification_enabled")
        val READ_RECEIPT_ENABLED = booleanPreferencesKey("read_receipt_enabled")
        val TYPING_INDICATOR_ENABLED = booleanPreferencesKey("typing_indicator_enabled")
        val LAST_SEEN_VISIBILITY = booleanPreferencesKey("last_seen_visibility")
        val STEALTH_MODE_ENABLED = booleanPreferencesKey("stealth_mode_enabled")
        val GHOST_NOTIFICATION_ENABLED = booleanPreferencesKey("ghost_notification_enabled")
        val AUTO_SCRAMBLE_METADATA = booleanPreferencesKey("auto_scramble_metadata")
        val DISAPPEARING_HOURS = intPreferencesKey("disappearing_hours")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val PIN_CODE = stringPreferencesKey("pin_code")
    }

    val currentUserFlow: Flow<User?> = context.dataStore.data.map { prefs ->
        val userId = prefs[Keys.USER_ID]
        if (userId.isNullOrEmpty()) {
            null
        } else {
            User(
                userId = userId,
                authId = prefs[Keys.AUTH_ID] ?: "",
                name = prefs[Keys.NAME] ?: "User",
                email = prefs[Keys.EMAIL] ?: "",
                avatarUrl = prefs[Keys.AVATAR_URL],
                displayName = prefs[Keys.DISPLAY_NAME] ?: (prefs[Keys.NAME] ?: "User"),
                status = prefs[Keys.STATUS] ?: "Lagi santai ✨",
                partnerId = prefs[Keys.PARTNER_ID],
                partnerDisplayName = prefs[Keys.PARTNER_DISPLAY_NAME],
                partnerAvatarUrl = prefs[Keys.PARTNER_AVATAR_URL],
                conversationId = prefs[Keys.CONVERSATION_ID]
            )
        }
    }

    val isOnboardedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_ONBOARDED] ?: false
    }

    val isProfileSetupFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.IS_PROFILE_SETUP] ?: false
    }

    val userSettingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            userId = prefs[Keys.USER_ID] ?: "",
            notificationEnabled = prefs[Keys.NOTIFICATION_ENABLED] ?: true,
            readReceiptEnabled = prefs[Keys.READ_RECEIPT_ENABLED] ?: true,
            typingIndicatorEnabled = prefs[Keys.TYPING_INDICATOR_ENABLED] ?: true,
            lastSeenVisibility = prefs[Keys.LAST_SEEN_VISIBILITY] ?: true,
            stealthModeEnabled = prefs[Keys.STEALTH_MODE_ENABLED] ?: false,
            ghostNotificationEnabled = prefs[Keys.GHOST_NOTIFICATION_ENABLED] ?: false,
            autoScrambleMetadata = prefs[Keys.AUTO_SCRAMBLE_METADATA] ?: true,
            disappearingHours = prefs[Keys.DISAPPEARING_HOURS] ?: 0,
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
            pinCode = prefs[Keys.PIN_CODE] ?: "739400"
        )
    }

    suspend fun saveUser(user: User) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_ID] = user.userId
            prefs[Keys.AUTH_ID] = user.authId
            prefs[Keys.NAME] = user.name
            prefs[Keys.EMAIL] = user.email
            if (user.avatarUrl != null) prefs[Keys.AVATAR_URL] = user.avatarUrl else prefs.remove(Keys.AVATAR_URL)
            prefs[Keys.DISPLAY_NAME] = user.displayName
            prefs[Keys.STATUS] = user.status
            if (user.partnerId != null) prefs[Keys.PARTNER_ID] = user.partnerId else prefs.remove(Keys.PARTNER_ID)
            if (user.partnerDisplayName != null) prefs[Keys.PARTNER_DISPLAY_NAME] = user.partnerDisplayName else prefs.remove(Keys.PARTNER_DISPLAY_NAME)
            if (user.partnerAvatarUrl != null) prefs[Keys.PARTNER_AVATAR_URL] = user.partnerAvatarUrl else prefs.remove(Keys.PARTNER_AVATAR_URL)
            if (user.conversationId != null) prefs[Keys.CONVERSATION_ID] = user.conversationId else prefs.remove(Keys.CONVERSATION_ID)
        }
    }

    suspend fun setOnboarded(onboarded: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_ONBOARDED] = onboarded
        }
    }

    suspend fun setProfileSetup(setup: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IS_PROFILE_SETUP] = setup
        }
    }

    suspend fun updateSettings(update: (UserSettings) -> UserSettings) {
        context.dataStore.edit { prefs ->
            val current = UserSettings(
                userId = prefs[Keys.USER_ID] ?: "",
                notificationEnabled = prefs[Keys.NOTIFICATION_ENABLED] ?: true,
                readReceiptEnabled = prefs[Keys.READ_RECEIPT_ENABLED] ?: true,
                typingIndicatorEnabled = prefs[Keys.TYPING_INDICATOR_ENABLED] ?: true,
                lastSeenVisibility = prefs[Keys.LAST_SEEN_VISIBILITY] ?: true,
                stealthModeEnabled = prefs[Keys.STEALTH_MODE_ENABLED] ?: false,
                ghostNotificationEnabled = prefs[Keys.GHOST_NOTIFICATION_ENABLED] ?: false,
                autoScrambleMetadata = prefs[Keys.AUTO_SCRAMBLE_METADATA] ?: true,
                disappearingHours = prefs[Keys.DISAPPEARING_HOURS] ?: 0,
                biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: true,
                pinCode = prefs[Keys.PIN_CODE] ?: "739400"
            )
            val updated = update(current)
            prefs[Keys.NOTIFICATION_ENABLED] = updated.notificationEnabled
            prefs[Keys.READ_RECEIPT_ENABLED] = updated.readReceiptEnabled
            prefs[Keys.TYPING_INDICATOR_ENABLED] = updated.typingIndicatorEnabled
            prefs[Keys.LAST_SEEN_VISIBILITY] = updated.lastSeenVisibility
            prefs[Keys.STEALTH_MODE_ENABLED] = updated.stealthModeEnabled
            prefs[Keys.GHOST_NOTIFICATION_ENABLED] = updated.ghostNotificationEnabled
            prefs[Keys.AUTO_SCRAMBLE_METADATA] = updated.autoScrambleMetadata
            prefs[Keys.DISAPPEARING_HOURS] = updated.disappearingHours
            prefs[Keys.BIOMETRIC_ENABLED] = updated.biometricEnabled
            prefs[Keys.PIN_CODE] = updated.pinCode
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.AUTH_ID)
            prefs.remove(Keys.NAME)
            prefs.remove(Keys.EMAIL)
            prefs.remove(Keys.AVATAR_URL)
            prefs.remove(Keys.DISPLAY_NAME)
            prefs.remove(Keys.STATUS)
            prefs.remove(Keys.PARTNER_ID)
            prefs.remove(Keys.PARTNER_DISPLAY_NAME)
            prefs.remove(Keys.PARTNER_AVATAR_URL)
            prefs.remove(Keys.CONVERSATION_ID)
            prefs.remove(Keys.IS_PROFILE_SETUP)
        }
    }
}
