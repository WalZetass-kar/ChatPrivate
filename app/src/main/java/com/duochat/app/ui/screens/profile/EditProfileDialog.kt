package com.duochat.app.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.duochat.app.domain.model.User
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.components.NeubrutalistCard
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.components.NeubrutalistTextField
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    currentUser: User,
    isLoading: Boolean,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onSave: (displayName: String, status: String, avatarUrl: String) -> Unit
) {
    var displayName by remember { mutableStateOf(currentUser.displayName) }
    var statusText by remember { mutableStateOf(currentUser.status) }
    var selectedAvatar by remember { mutableStateOf(currentUser.avatarUrl ?: "🐱") }
    var localError by remember { mutableStateOf<String?>(null) }

    val avatarOptions = listOf("🐱", "🐻", "🐰", "🦊", "🐼", "🐶", "🦁", "🐧")

    // Image Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedAvatar = uri.toString()
        }
    }

    val isImageUri = selectedAvatar.startsWith("content://") ||
            selectedAvatar.startsWith("http://") ||
            selectedAvatar.startsWith("https://") ||
            selectedAvatar.startsWith("/")

    BasicAlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() }
    ) {
        NeubrutalistCard(
            backgroundColor = SurfaceCrisp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Edit Profil",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )

                    NeubrutalistIconButton(
                        onClick = onDismiss,
                        size = 32.dp,
                        backgroundColor = BgCanvas,
                        borderWidth = 1.5.dp,
                        shadowOffset = 1.5.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = InkBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Avatar / Photo Preview Box
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(PrimaryPink, RoundedCornerShape(26.dp))
                        .border(3.dp, InkBlack, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isImageUri) {
                        AsyncImage(
                            model = selectedAvatar,
                            contentDescription = "Foto Profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(90.dp)
                        )
                    } else {
                        Text(text = selectedAvatar, fontSize = 48.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tombol Buka Galeri
                NeubrutalistButton(
                    onClick = { photoPickerLauncher.launch("image/*") },
                    variant = NeubrutalistButtonVariant.Light,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Pilih Foto dari Galeri 📷",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Opsi Avatar Emoji Cepat
                Text(
                    text = "ATAU PILIH AVATAR",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    avatarOptions.take(4).forEach { emoji ->
                        AvatarChoicePill(
                            emoji = emoji,
                            isSelected = selectedAvatar == emoji,
                            onClick = { selectedAvatar = emoji }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    avatarOptions.drop(4).forEach { emoji ->
                        AvatarChoicePill(
                            emoji = emoji,
                            isSelected = selectedAvatar == emoji,
                            onClick = { selectedAvatar = emoji }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nama Panggilan Field
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "NAMA TAMPILAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = TextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    NeubrutalistTextField(
                        value = displayName,
                        onValueChange = {
                            displayName = it
                            localError = null
                        },
                        placeholder = "Masukkan nama panggilan...",
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Status Mood Field
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "STATUS / PESAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = TextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    NeubrutalistTextField(
                        value = statusText,
                        onValueChange = { statusText = it },
                        placeholder = "Contoh: Lagi santai ✨",
                        singleLine = true
                    )
                }

                val activeError = localError ?: errorMessage
                if (!activeError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "⚠️ $activeError",
                        fontSize = 12.sp,
                        color = Color(0xFFBA1A1A),
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Tombol Simpan & Batal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        NeubrutalistButton(
                            onClick = onDismiss,
                            variant = NeubrutalistButtonVariant.Secondary,
                            enabled = !isLoading
                        ) {
                            Text(
                                text = "Batal",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1.5f)) {
                        NeubrutalistButton(
                            onClick = {
                                val cleanName = displayName.trim()
                                if (cleanName.isBlank()) {
                                    localError = "Nama tampilan tidak boleh kosong."
                                    return@NeubrutalistButton
                                }
                                onSave(cleanName, statusText.trim(), selectedAvatar)
                            },
                            variant = NeubrutalistButtonVariant.Primary,
                            enabled = !isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isLoading) "Menyimpan..." else "Simpan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkBlack
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarChoicePill(
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .background(
                if (isSelected) AccentYellow else BgCanvas,
                RoundedCornerShape(10.dp)
            )
            .border(
                if (isSelected) 2.5.dp else 1.5.dp,
                InkBlack,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 22.sp)
    }
}
