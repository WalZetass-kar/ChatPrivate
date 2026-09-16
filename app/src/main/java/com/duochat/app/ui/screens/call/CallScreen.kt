package com.duochat.app.ui.screens.call

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.duochat.app.notification.NotificationHelper
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.EmeraldOnline
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay

enum class CallStage {
    CALLING,   // Memanggil...
    RINGING,   // Berdering...
    INCOMING,  // Panggilan Masuk (Ada tombol Terima & Tolak)
    CONNECTED, // Terhubung (Timer berjalan)
    ENDED      // Panggilan Berakhir
}

@Composable
fun CallScreen(
    partnerName: String,
    partnerAvatar: String,
    isVideoCall: Boolean = false,
    isIncomingCall: Boolean = false,
    onEndCall: () -> Unit
) {
    val context = LocalContext.current
    var callStage by remember { mutableStateOf(if (isIncomingCall) CallStage.INCOMING else CallStage.CALLING) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeakerOn by remember { mutableStateOf(true) }
    var isVideoActive by remember { mutableStateOf(isVideoCall) }
    var callSeconds by remember { mutableIntStateOf(0) }

    // Simulated Outgoing Call Flow: CALLING (2.5s) -> RINGING
    LaunchedEffect(callStage) {
        if (callStage == CallStage.CALLING) {
            delay(2500)
            callStage = CallStage.RINGING
        }
    }

    // Call duration timer: HANYA berjalan saat callStage == CONNECTED
    LaunchedEffect(callStage) {
        if (callStage == CallStage.CONNECTED) {
            callSeconds = 0
            while (callStage == CallStage.CONNECTED) {
                delay(1000)
                callSeconds++
            }
        }
    }

    // Pemicu Notifikasi Panggilan Masuk ke System Shade
    LaunchedEffect(callStage) {
        if (callStage == CallStage.INCOMING) {
            NotificationHelper.showIncomingCallNotification(
                context = context,
                callerName = partnerName,
                isVideo = isVideoActive
            )
        } else if (callStage == CallStage.CONNECTED || callStage == CallStage.ENDED) {
            NotificationHelper.cancelCallNotification(context)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            NotificationHelper.cancelCallNotification(context)
        }
    }

    val minutes = callSeconds / 60
    val seconds = callSeconds % 60
    val durationFormatted = String.format("%02d:%02d", minutes, seconds)

    // Pulse animation for avatar ring
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (callStage == CallStage.CONNECTED) 1.04f else 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isVideoActive) Color(0xFF1E1E2E) else BgCanvas)
            .statusBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Call Status Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isVideoActive) Color(0xFF313244) else AccentYellow,
                            RoundedCornerShape(8.dp)
                        )
                        .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isVideoActive) "📹 VIDEO CALL" else "📞 AUDIO CALL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isVideoActive) Color.White else InkBlack
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = partnerName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isVideoActive) Color.White else TextPrimary
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Call State Subtitle
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val statusDotColor = when (callStage) {
                        CallStage.CONNECTED -> EmeraldOnline
                        CallStage.RINGING -> AccentYellow
                        CallStage.CALLING -> AccentCoral
                        CallStage.INCOMING -> AccentEmerald
                        CallStage.ENDED -> Color.Gray
                    }

                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(statusDotColor, CircleShape)
                            .border(1.dp, InkBlack, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    val statusText = when (callStage) {
                        CallStage.CALLING -> "Memanggil..."
                        CallStage.RINGING -> "Berdering..."
                        CallStage.INCOMING -> "Panggilan Masuk..."
                        CallStage.CONNECTED -> "Terhubung ($durationFormatted)"
                        CallStage.ENDED -> "Panggilan Berakhir"
                    }

                    Text(
                        text = statusText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isVideoActive) Color(0xFFA6ADC8) else TextSecondary
                    )
                }
            }

            // 2. Center Visual (Avatar with Ring or Simulated Video View)
            if (!isVideoActive) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(200.dp)
                ) {
                    // Pulsing Ring
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .scale(pulseScale)
                            .background(
                                if (callStage == CallStage.CONNECTED) PrimaryPink.copy(alpha = 0.35f) else AccentYellow.copy(alpha = 0.45f),
                                CircleShape
                            )
                            .border(2.dp, InkBlack, CircleShape)
                    )

                    // Partner Avatar Box
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .background(PrimaryPink, RoundedCornerShape(36.dp))
                            .border(3.5.dp, InkBlack, RoundedCornerShape(36.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = partnerAvatar, fontSize = 68.sp)
                    }
                }
            } else {
                // Video Call View
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(Color(0xFF313244), RoundedCornerShape(20.dp))
                        .border(3.dp, InkBlack, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = partnerAvatar, fontSize = 64.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (callStage == CallStage.CONNECTED) "Kamera Aktif • Duo HD" else "Menghubungkan video...",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Self preview in corner
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp)
                            .size(width = 80.dp, height = 110.dp)
                            .background(Color(0xFF45475A), RoundedCornerShape(12.dp))
                            .border(2.dp, InkBlack, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🐱", fontSize = 28.sp)
                    }
                }
            }

            // Simulated Answer Action Banner if waiting for answer
            if (callStage == CallStage.RINGING || callStage == CallStage.CALLING) {
                Box(
                    modifier = Modifier
                        .background(AccentEmerald, RoundedCornerShape(12.dp))
                        .border(2.dp, InkBlack, RoundedCornerShape(12.dp))
                        .clickable {
                            callStage = CallStage.CONNECTED
                            Toast.makeText(context, "Panggilan terhubung! 🎙️", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhoneInTalk,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Angkat Panggilan (Simulasi Jawaban)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkBlack
                        )
                    }
                }
            }

            // 3. Bottom Controls Area
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                if (callStage == CallStage.INCOMING) {
                    // Two prominent buttons: Tolak vs Terima
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Decline
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            NeubrutalistIconButton(
                                onClick = {
                                    callStage = CallStage.ENDED
                                    onEndCall()
                                },
                                size = 68.dp,
                                backgroundColor = AccentCoral,
                                borderWidth = 3.dp,
                                shadowOffset = 3.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CallEnd,
                                    contentDescription = "Tolak Panggilan",
                                    tint = InkBlack,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Tolak", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }

                        // Accept
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            NeubrutalistIconButton(
                                onClick = {
                                    callStage = CallStage.CONNECTED
                                    Toast.makeText(context, "Panggilan diterima! 🎙️", Toast.LENGTH_SHORT).show()
                                },
                                size = 68.dp,
                                backgroundColor = AccentEmerald,
                                borderWidth = 3.dp,
                                shadowOffset = 3.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Call,
                                    contentDescription = "Terima Panggilan",
                                    tint = InkBlack,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Terima", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }
                } else {
                    // Connected / In-Call Controls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mute Button
                        NeubrutalistIconButton(
                            onClick = { isMuted = !isMuted },
                            size = 54.dp,
                            backgroundColor = if (isMuted) AccentCoral else SurfaceCrisp,
                            borderWidth = 2.5.dp,
                            shadowOffset = 2.5.dp
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = InkBlack,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Video Call Toggle / Camera Switch
                        NeubrutalistIconButton(
                            onClick = {
                                if (isVideoActive) {
                                    Toast.makeText(context, "Kamera diputar", Toast.LENGTH_SHORT).show()
                                } else {
                                    isVideoActive = true
                                }
                            },
                            size = 54.dp,
                            backgroundColor = if (isVideoActive) AccentYellow else SurfaceCrisp,
                            borderWidth = 2.5.dp,
                            shadowOffset = 2.5.dp
                        ) {
                            Icon(
                                imageVector = if (isVideoActive) Icons.Default.Cameraswitch else Icons.Default.Videocam,
                                contentDescription = "Camera",
                                tint = InkBlack,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Speaker Toggle Button
                        NeubrutalistIconButton(
                            onClick = { isSpeakerOn = !isSpeakerOn },
                            size = 54.dp,
                            backgroundColor = if (isSpeakerOn) AccentEmerald else SurfaceCrisp,
                            borderWidth = 2.5.dp,
                            shadowOffset = 2.5.dp
                        ) {
                            Icon(
                                imageVector = if (isSpeakerOn) Icons.AutoMirrored.Filled.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Speaker",
                                tint = InkBlack,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // End Call Red Button
                        NeubrutalistIconButton(
                            onClick = {
                                callStage = CallStage.ENDED
                                onEndCall()
                            },
                            size = 58.dp,
                            backgroundColor = AccentCoral,
                            borderWidth = 3.dp,
                            shadowOffset = 3.dp
                        ) {
                            Icon(
                                imageVector = Icons.Default.CallEnd,
                                contentDescription = "End Call",
                                tint = InkBlack,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
