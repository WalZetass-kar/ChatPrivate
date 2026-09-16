package com.duochat.app.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Onboarding : Screen("onboarding")
    data object SetupProfile : Screen("setup_profile")
    data object Dashboard : Screen("dashboard")
    data object Pairing : Screen("pairing")
    data object Chat : Screen("chat")
    data object Profile : Screen("profile")
    data object PrivacySettings : Screen("privacy_settings")
    data object CallAudio : Screen("call_audio")
    data object CallVideo : Screen("call_video")
    data object Camouflage : Screen("camouflage")
}
