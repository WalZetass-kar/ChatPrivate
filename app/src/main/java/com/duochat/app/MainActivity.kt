package com.duochat.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.duochat.app.ui.navigation.DuoChatNavGraph
import com.duochat.app.ui.navigation.Screen
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.DuoChatTheme

class MainActivity : ComponentActivity() {
    private val openRoute = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val appContainer = (application as DuoChatApp).container
        handleIntent(intent)

        // Request notification permission on Android 13+ (Tiramisu)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                androidx.core.app.ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    101
                )
            }
        }

        setContent {
            DuoChatTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BgCanvas
                ) {
                    DuoChatNavGraph(
                        container = appContainer,
                        initialNavRoute = openRoute.value
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra("open_chat", false) == true) {
            openRoute.value = Screen.Chat.route
        } else if (intent?.getBooleanExtra("open_call", false) == true) {
            val isVideo = intent.getBooleanExtra("is_video", false)
            openRoute.value = if (isVideo) Screen.CallVideo.route else Screen.CallAudio.route
        }
    }
}
