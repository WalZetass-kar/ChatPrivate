package com.duochat.app.ui.screens.pairing

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.domain.model.Pairing
import com.duochat.app.domain.repository.PairingRepository
import com.duochat.app.domain.repository.PairingResult
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.components.NeubrutalistCard
import com.duochat.app.ui.components.NeubrutalistChip
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.components.NeubrutalistTextField
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.CardCornerShape
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceContainerLow
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PairingScreen(
    currentUserId: String,
    pairingRepository: PairingRepository,
    onPairingSuccess: (conversationId: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pairingCode by remember { mutableStateOf("DUO-7842") }
    var partnerCodeInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isPairingLoading by remember { mutableStateOf(false) }
    var isCopied by remember { mutableStateOf(false) }

    LaunchedEffect(currentUserId) {
        val result = pairingRepository.generatePairingCode(currentUserId)
        result.onSuccess { pairing ->
            pairingCode = pairing.code
        }
    }

    // Auto-navigate host phone when partner connects
    LaunchedEffect(pairingCode) {
        if (pairingCode.isNotBlank() && pairingCode.startsWith("DUO-")) {
            pairingRepository.observePairing(pairingCode, currentUserId).collect { result ->
                if (result is PairingResult.Success) {
                    Toast.makeText(context, "Pasanganmu telah terhubung! 💕", Toast.LENGTH_SHORT).show()
                    onPairingSuccess(result.conversationId)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Interactive Mascot Header Visual
            Box(
                modifier = Modifier
                    .size(width = 160.dp, height = 110.dp),
                contentAlignment = Alignment.Center
            ) {
                // Mascot 1 (Partner - Cream/White)
                Box(
                    modifier = Modifier
                        .offset(x = (-24).dp, y = (-10).dp)
                        .size(62.dp)
                        .background(SurfaceCrisp, RoundedCornerShape(16.dp))
                        .border(2.5.dp, InkBlack, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(5.dp).background(InkBlack, CircleShape))
                            Box(modifier = Modifier.size(5.dp).background(InkBlack, CircleShape))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.dp)
                                .background(InkBlack, CircleShape)
                        )
                    }
                }

                // Mascot 2 (You - Sunny Pastel Yellow)
                Box(
                    modifier = Modifier
                        .offset(x = 24.dp, y = 14.dp)
                        .size(62.dp)
                        .background(AccentYellow, RoundedCornerShape(16.dp))
                        .border(2.5.dp, InkBlack, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.size(5.dp).background(InkBlack, CircleShape))
                            Box(modifier = Modifier.size(5.dp).background(InkBlack, CircleShape))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(3.dp)
                                .background(InkBlack, CircleShape)
                        )
                    }
                }

                // Floating Heart Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 4.dp)
                        .size(28.dp)
                        .background(AccentCoral, CircleShape)
                        .border(2.dp, InkBlack, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Hubungkan Duo Kamu",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary,
                letterSpacing = (-0.02).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Satu aplikasi. Dua orang. Sepenuhnya privat.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Neubrutalist Card: Share Your Code
            NeubrutalistCard(
                backgroundColor = SurfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(AccentCoral, CircleShape)
                                    .border(1.5.dp, InkBlack, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Kode Pairing Kamu",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .background(SurfaceCrisp, RoundedCornerShape(6.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Langkah 1 dari 2",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Real Neubrutalist QR Code
                    val qrBitmap = remember(pairingCode) {
                        com.duochat.app.util.QrCodeHelper.generateQrBitmap(pairingCode, 512)
                    }
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .background(SurfaceCrisp, RoundedCornerShape(12.dp))
                            .border(2.5.dp, InkBlack, RoundedCornerShape(12.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "QR Code Pairing",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Code Pill Container
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AccentYellow, RoundedCornerShape(12.dp))
                            .border(2.dp, InkBlack, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PERLIHATKAN KE PASANGAN",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = pairingCode,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 2.sp,
                                color = InkBlack
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Copy button
                            NeubrutalistIconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("DuoChat Pairing Code", pairingCode)
                                    clipboard.setPrimaryClip(clip)
                                    isCopied = true
                                    Toast.makeText(context, "Kode disalin ke clipboard! 📋", Toast.LENGTH_SHORT).show()
                                },
                                size = 36.dp,
                                backgroundColor = SurfaceCrisp,
                                borderWidth = 1.5.dp,
                                shadowOffset = 2.dp
                            ) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Default.Done else Icons.Default.ContentCopy,
                                    contentDescription = "Copy",
                                    tint = InkBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            // Share button
                            NeubrutalistIconButton(
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, "Yuk hubungkan chat privat kita di DuoChat! Kode pairing: $pairingCode")
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Bagikan Kode Pairing"))
                                },
                                size = 36.dp,
                                backgroundColor = SurfaceCrisp,
                                borderWidth = 1.5.dp,
                                shadowOffset = 2.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = InkBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Divider: OR Stamp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(InkBlack)
                )
                Box(
                    modifier = Modifier
                        .background(PrimaryPink, RoundedCornerShape(8.dp))
                        .border(2.dp, InkBlack, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "ATAU",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkBlack
                    )
                }
            }

            // Secondary Neubrutalist Card: Enter Partner's Code
            NeubrutalistCard(
                backgroundColor = SurfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(PrimaryPink, CircleShape)
                                .border(1.5.dp, InkBlack, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Punya Kode dari Pasangan?",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Masukkan kode pairing dari pasanganmu untuk langsung terhubung.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    NeubrutalistTextField(
                        value = partnerCodeInput,
                        onValueChange = { input ->
                            // Auto-format DUO-XXXX
                            var clean = input.uppercase().filter { it.isLetterOrDigit() || it == '-' }
                            if (clean.length == 3 && !clean.contains("-")) {
                                clean = "$clean-"
                            }
                            partnerCodeInput = clean.take(8)
                        },
                        placeholder = "Contoh: DUO-3129",
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Scan",
                                tint = InkBlack,
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .size(22.dp)
                                    .clickable {
                                        com.duochat.app.util.QrCodeHelper.scanQrCode(
                                            context = context,
                                            onSuccess = { scannedCode ->
                                                partnerCodeInput = scannedCode
                                                Toast.makeText(context, "Kode terdeteksi: $scannedCode! Menghubungkan...", Toast.LENGTH_SHORT).show()
                                                isPairingLoading = true
                                                scope.launch {
                                                    val res = pairingRepository.enterPairingCode(currentUserId, scannedCode)
                                                    isPairingLoading = false
                                                    when (res) {
                                                        is PairingResult.Success -> {
                                                            Toast.makeText(context, "Berhasil terhubung dengan pasangan! 🎉", Toast.LENGTH_SHORT).show()
                                                            onPairingSuccess(res.conversationId)
                                                        }
                                                        is PairingResult.InvalidCode -> errorMessage = res.message
                                                        is PairingResult.Expired -> errorMessage = res.message
                                                        is PairingResult.AlreadyPaired -> errorMessage = res.message
                                                        is PairingResult.Error -> errorMessage = res.message
                                                    }
                                                }
                                            },
                                            onFailure = { err ->
                                                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                            )
                        }
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "⚠️ $errorMessage",
                            fontSize = 12.sp,
                            color = Color(0xFFBA1A1A),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    NeubrutalistButton(
                        onClick = {
                            if (partnerCodeInput.length >= 6) {
                                isPairingLoading = true
                                errorMessage = null
                                scope.launch {
                                    val res = pairingRepository.enterPairingCode(currentUserId, partnerCodeInput.trim().uppercase())
                                    isPairingLoading = false
                                    when (res) {
                                        is PairingResult.Success -> {
                                            Toast.makeText(context, "Berhasil terhubung dengan pasangan! 🎉", Toast.LENGTH_SHORT).show()
                                            onPairingSuccess(res.conversationId)
                                        }
                                        is PairingResult.InvalidCode -> errorMessage = res.message
                                        is PairingResult.Expired -> errorMessage = res.message
                                        is PairingResult.AlreadyPaired -> errorMessage = res.message
                                        is PairingResult.Error -> errorMessage = res.message
                                    }
                                }
                            } else {
                                errorMessage = "Masukkan kode pairing lengkap (contoh: DUO-3129)"
                            }
                        },
                        enabled = !isPairingLoading,
                        variant = NeubrutalistButtonVariant.Primary
                    ) {
                        Text(
                            text = if (isPairingLoading) "Menghubungkan..." else "Hubungkan Sekarang 🔐",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkBlack
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StylizedQrPattern() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Corners
        drawRect(color = Color(0xFF171717), topLeft = Offset(0f, 0f), size = Size(w * 0.32f, h * 0.32f))
        drawRect(color = Color.White, topLeft = Offset(w * 0.06f, h * 0.06f), size = Size(w * 0.20f, h * 0.20f))
        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.10f, h * 0.10f), size = Size(w * 0.12f, h * 0.12f))

        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.68f, 0f), size = Size(w * 0.32f, h * 0.32f))
        drawRect(color = Color.White, topLeft = Offset(w * 0.74f, h * 0.06f), size = Size(w * 0.20f, h * 0.20f))
        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.78f, h * 0.10f), size = Size(w * 0.12f, h * 0.12f))

        drawRect(color = Color(0xFF171717), topLeft = Offset(0f, h * 0.68f), size = Size(w * 0.32f, h * 0.32f))
        drawRect(color = Color.White, topLeft = Offset(w * 0.06f, h * 0.74f), size = Size(w * 0.20f, h * 0.20f))
        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.10f, h * 0.78f), size = Size(w * 0.12f, h * 0.12f))

        // Center cute pink heart block
        drawRect(color = Color(0xFFF6A6C8), topLeft = Offset(w * 0.40f, h * 0.40f), size = Size(w * 0.20f, h * 0.20f))
        drawCircle(color = Color(0xFF171717), radius = w * 0.04f, center = Offset(w * 0.5f, h * 0.5f))

        // Decorative bits
        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.40f, h * 0.10f), size = Size(w * 0.08f, h * 0.15f))
        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.10f, h * 0.40f), size = Size(w * 0.15f, h * 0.08f))
        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.68f, h * 0.68f), size = Size(w * 0.12f, h * 0.12f))
        drawRect(color = Color(0xFF171717), topLeft = Offset(w * 0.82f, h * 0.40f), size = Size(w * 0.08f, h * 0.20f))
    }
}
