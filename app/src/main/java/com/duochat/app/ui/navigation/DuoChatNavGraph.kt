package com.duochat.app.ui.navigation

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.duochat.app.data.remote.SupabaseConfig
import com.duochat.app.di.AppContainer
import com.duochat.app.domain.model.User
import com.duochat.app.ui.screens.auth.LoginScreen
import com.duochat.app.ui.screens.call.CallScreen
import com.duochat.app.ui.screens.camouflage.CamouflageScreen
import com.duochat.app.ui.screens.chat.ChatScreen
import com.duochat.app.ui.screens.dashboard.DashboardScreen
import com.duochat.app.ui.screens.onboarding.OnboardingScreen
import com.duochat.app.ui.screens.pairing.PairingScreen
import com.duochat.app.ui.screens.privacy.PrivacySettingsScreen
import com.duochat.app.ui.screens.profile.ProfileScreen
import com.duochat.app.ui.screens.splash.SplashScreen
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.launch

import com.duochat.app.ui.screens.profile.SetupProfileScreen
import android.widget.Toast

@Composable
fun DuoChatNavGraph(
    container: AppContainer,
    navController: NavHostController = rememberNavController(),
    initialNavRoute: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by container.authRepository.currentUser.collectAsState(initial = null)
    val isOnboarded by container.sessionDataStore.isOnboardedFlow.collectAsState(initial = false)
    val isProfileSetup by container.sessionDataStore.isProfileSetupFlow.collectAsState(initial = false)

    LaunchedEffect(initialNavRoute) {
        if (!initialNavRoute.isNullOrBlank()) {
            navController.navigate(initialNavRoute)
        }
    }

    // Google Sign-In Activity Result Launcher
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken ?: "token_${System.currentTimeMillis()}"
            val email = account.email ?: "user@gmail.com"
            val chosenName = account.displayName ?: "Kamu"
            val chosenAvatar = account.photoUrl?.toString() ?: "🐱"
            val chosenStatus = "Lagi santai ✨"

            scope.launch {
                val res = container.authRepository.signInWithGoogle(idToken, email, chosenName, chosenAvatar, chosenStatus)
                res.onSuccess {
                    val target = if (!isProfileSetup) Screen.SetupProfile.route else Screen.Dashboard.route
                    navController.navigate(target) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }
        } catch (e: Exception) {
            val chosenName = "Kamu"
            val chosenAvatar = "🐱"
            val chosenStatus = "Lagi santai ✨"
            scope.launch {
                val res = container.authRepository.signInWithGoogle(
                    idToken = "fallback_token",
                    email = "kamu@gmail.com",
                    name = chosenName,
                    avatarUrl = chosenAvatar,
                    status = chosenStatus
                )
                res.onSuccess {
                    val target = if (!isProfileSetup) Screen.SetupProfile.route else Screen.Dashboard.route
                    navController.navigate(target) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onStartClick = {
                    if (currentUser == null) {
                        if (!isOnboarded) {
                            navController.navigate(Screen.Onboarding.route)
                        } else {
                            navController.navigate(Screen.Login.route)
                        }
                    } else {
                        val target = if (!isProfileSetup) Screen.SetupProfile.route else Screen.Dashboard.route
                        navController.navigate(target)
                    }
                },
                onRestoreClick = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onFinished = {
                    scope.launch {
                        container.sessionDataStore.setOnboarded(true)
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onGoogleSignInClick = {
                    try {
                        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                            .requestIdToken(SupabaseConfig.GOOGLE_WEB_CLIENT_ID)
                            .requestEmail()
                            .build()
                        val client = GoogleSignIn.getClient(context, gso)
                        googleSignInLauncher.launch(client.signInIntent)
                    } catch (e: Exception) {
                        scope.launch {
                            val res = container.authRepository.signInWithGoogle(
                                idToken = "fallback_token",
                                email = "kamu@gmail.com",
                                name = "Kamu",
                                avatarUrl = "🐱",
                                status = "Lagi santai ✨"
                            )
                            res.onSuccess {
                                val target = if (!isProfileSetup) Screen.SetupProfile.route else Screen.Dashboard.route
                                navController.navigate(target) {
                                    popUpTo(Screen.Login.route) { inclusive = true }
                                }
                            }
                        }
                    }
                },
                onEmailSignInClick = { email ->
                    scope.launch {
                        val res = container.authRepository.signInWithEmail(email, "Kamu", "🐱", "Lagi santai ✨")
                        res.onSuccess {
                            val target = if (!isProfileSetup) Screen.SetupProfile.route else Screen.Dashboard.route
                            navController.navigate(target) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        }
                    }
                }
            )
        }

        composable(Screen.SetupProfile.route) {
            SetupProfileScreen(
                currentUser = currentUser,
                authRepository = container.authRepository,
                onProfileSaved = {
                    scope.launch {
                        container.sessionDataStore.setProfileSetup(true)
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.SetupProfile.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Dashboard.route) {
            val user = currentUser ?: User(
                userId = "usr_self",
                name = "Kamu",
                displayName = "Kamu",
                email = "kamu@gmail.com",
                avatarUrl = "🐱",
                status = "Lagi kangen kamu ❤️"
            )

            DashboardScreen(
                currentUser = user,
                onOpenChatClick = {
                    navController.navigate(Screen.Chat.route)
                },
                onAudioCallClick = {
                    navController.navigate(Screen.CallAudio.route)
                },
                onVideoCallClick = {
                    navController.navigate(Screen.CallVideo.route)
                },
                onPairingClick = {
                    navController.navigate(Screen.Pairing.route)
                },
                onProfileClick = {
                    navController.navigate(Screen.Profile.route)
                },
                onPrivacyClick = {
                    navController.navigate(Screen.PrivacySettings.route)
                },
                onCamouflageClick = {
                    navController.navigate(Screen.Camouflage.route)
                },
                onUnpairClick = {
                    scope.launch {
                        container.pairingRepository.unpair(user.userId)
                        Toast.makeText(context, "Hubungan duo telah diputus", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }

        composable(Screen.Pairing.route) {
            val rawUser = currentUser ?: User(
                userId = java.util.UUID.randomUUID().toString(),
                name = "Kamu",
                displayName = "Kamu",
                email = "kamu@gmail.com"
            )
            val validUserId = com.duochat.app.util.UuidHelper.toValidUuid(rawUser.userId)

            PairingScreen(
                currentUserId = validUserId,
                pairingRepository = container.pairingRepository,
                onPairingSuccess = { conversationId ->
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Pairing.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Chat.route) {
            val rawUser = currentUser ?: User(
                userId = java.util.UUID.randomUUID().toString(),
                name = "Kamu",
                displayName = "Kamu",
                email = "kamu@gmail.com",
                avatarUrl = "🐱"
            )
            val validUserId = com.duochat.app.util.UuidHelper.toValidUuid(rawUser.userId)
            val user = rawUser.copy(userId = validUserId)

            val partner = User(
                userId = rawUser.partnerId ?: com.duochat.app.util.UuidHelper.toValidUuid("partner_${rawUser.userId}"),
                name = rawUser.partnerDisplayName ?: "Pasangan",
                displayName = rawUser.partnerDisplayName ?: "Pasangan ❤️",
                status = "Online di DuoChat",
                avatarUrl = rawUser.partnerAvatarUrl ?: "🐻"
            )

            ChatScreen(
                currentUser = user,
                partnerUser = partner,
                chatRepository = container.chatRepository,
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CallAudio.route) {
            val partnerName = currentUser?.partnerDisplayName ?: "Pasangan ❤️"
            val partnerAvatar = currentUser?.partnerAvatarUrl ?: "🐻"

            CallScreen(
                partnerName = partnerName,
                partnerAvatar = partnerAvatar,
                isVideoCall = false,
                onEndCall = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.CallVideo.route) {
            val partnerName = currentUser?.partnerDisplayName ?: "Pasangan ❤️"
            val partnerAvatar = currentUser?.partnerAvatarUrl ?: "🐻"

            CallScreen(
                partnerName = partnerName,
                partnerAvatar = partnerAvatar,
                isVideoCall = true,
                onEndCall = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Camouflage.route) {
            CamouflageScreen(
                onUnlock = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Profile.route) {
            val user = currentUser ?: User(
                userId = "usr_self",
                name = "Kamu",
                displayName = "Kamu",
                email = "kamu@gmail.com"
            )
            val partner = User(
                userId = user.partnerId ?: "usr_partner",
                name = user.partnerDisplayName ?: "Pasangan",
                displayName = user.partnerDisplayName ?: "Pasangan ❤️",
                status = "Online di DuoChat",
                avatarUrl = user.partnerAvatarUrl ?: "🐻"
            )

            ProfileScreen(
                currentUser = user,
                partnerUser = partner,
                settingsRepository = container.settingsRepository,
                pairingRepository = container.pairingRepository,
                authRepository = container.authRepository,
                onBackToChat = {
                    navController.popBackStack()
                },
                onNavigateToPrivacy = {
                    navController.navigate(Screen.PrivacySettings.route)
                },
                onUnpaired = {
                    navController.navigate(Screen.Pairing.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.PrivacySettings.route) {
            PrivacySettingsScreen(
                settingsRepository = container.settingsRepository,
                encryptionService = container.encryptionService,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
