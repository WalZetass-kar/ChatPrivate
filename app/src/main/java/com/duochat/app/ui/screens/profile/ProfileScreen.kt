package com.duochat.app.ui.screens.profile

import android.widget.Toast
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.duochat.app.domain.model.User
import com.duochat.app.domain.model.UserSettings
import com.duochat.app.domain.repository.AuthRepository
import com.duochat.app.domain.repository.PairingRepository
import com.duochat.app.domain.repository.SettingsRepository
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.components.NeubrutalistCard
import com.duochat.app.ui.components.NeubrutalistDialog
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.components.NeubrutalistSwitch
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceContainerLow
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    currentUser: User,
    partnerUser: User,
    settingsRepository: SettingsRepository,
    pairingRepository: PairingRepository,
    authRepository: AuthRepository,
    onBackToChat: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onUnpaired: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val liveCurrentUser by authRepository.currentUser.collectAsState(initial = currentUser)
    val effectiveUser = liveCurrentUser ?: currentUser
    val settings by settingsRepository.userSettings.collectAsState(initial = UserSettings(userId = effectiveUser.userId))

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var isUpdatingProfile by remember { mutableStateOf(false) }
    var editProfileError by remember { mutableStateOf<String?>(null) }
    var showUnpairDialog by remember { mutableStateOf(false) }

    val isPaired = !effectiveUser.partnerId.isNullOrBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeubrutalistIconButton(
                    onClick = onBackToChat,
                    size = 40.dp,
                    backgroundColor = SurfaceCrisp
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Kembali",
                        tint = InkBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Pengaturan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = TextPrimary
                )

                NeubrutalistIconButton(
                    onClick = onNavigateToPrivacy,
                    size = 40.dp,
                    backgroundColor = AccentYellow
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Privasi",
                        tint = InkBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 1. Kartu Profil Pengguna (Kamu)
            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val avatarUrl = effectiveUser.avatarUrl ?: "🐱"
                    val isImageAvatar = avatarUrl.startsWith("http://") ||
                            avatarUrl.startsWith("https://") ||
                            avatarUrl.startsWith("content://") ||
                            avatarUrl.startsWith("/")

                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .background(PrimaryPink, CircleShape)
                            .border(2.5.dp, InkBlack, CircleShape)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isImageAvatar) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = "Foto Profil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(text = avatarUrl, fontSize = 42.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = effectiveUser.displayName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = effectiveUser.status,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (effectiveUser.email.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = effectiveUser.email,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = TextSecondary.copy(alpha = 0.8f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tombol Edit Profil
                    NeubrutalistButton(
                        onClick = {
                            editProfileError = null
                            showEditProfileDialog = true
                        },
                        variant = NeubrutalistButtonVariant.Primary
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Edit Profil & Foto",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkBlack
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Info Pasangan Duo
            if (isPaired) {
                NeubrutalistCard(
                    backgroundColor = AccentCoral.copy(alpha = 0.15f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = AccentCoral,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pasangan Duo",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val partnerAvatar = effectiveUser.partnerAvatarUrl ?: partnerUser.avatarUrl ?: "🐻"
                        val isPartnerImage = partnerAvatar.startsWith("http://") ||
                                partnerAvatar.startsWith("https://") ||
                                partnerAvatar.startsWith("content://") ||
                                partnerAvatar.startsWith("/")

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(AccentYellow, CircleShape)
                                .border(2.dp, InkBlack, CircleShape)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPartnerImage) {
                                AsyncImage(
                                    model = partnerAvatar,
                                    contentDescription = "Foto Pasangan",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(text = partnerAvatar, fontSize = 32.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = effectiveUser.partnerDisplayName ?: partnerUser.displayName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(AccentEmerald, CircleShape)
                                    .border(1.dp, InkBlack, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Terhubung di DuoChat",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        NeubrutalistButton(
                            onClick = onBackToChat,
                            variant = NeubrutalistButtonVariant.Secondary
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Buka Ruang Obrolan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Section Header: Pengaturan Aplikasi
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = AccentCoral,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Preferensi & Keamanan",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Setting 1: Mode Kamuflase (Kalkulator)
            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(SurfaceContainerLow, RoundedCornerShape(10.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Mode Kamuflase",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Ganti ikon aplikasi jadi Kalkulator",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    NeubrutalistSwitch(
                        checked = settings.stealthModeEnabled,
                        onCheckedChange = { isChecked ->
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(stealthModeEnabled = isChecked) }
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Setting 2: Batas Waktu Pesan Hilang
            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(AccentYellow, RoundedCornerShape(10.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Pesan Hilang Otomatis",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Hapus riwayat pesan setelah jangka waktu",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(0 to "Matikan", 24 to "24 Jam", 168 to "7 Hari").forEach { (hours, label) ->
                            val selected = settings.disappearingHours == hours
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (selected) PrimaryPink else SurfaceContainerLow,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp))
                                    .clickable {
                                        scope.launch {
                                            settingsRepository.updateSettings { it.copy(disappearingHours = hours) }
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = InkBlack
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Setting 3: Notifikasi Samar
            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(AccentCoral.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Notifikasi Samar",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Samarkan notifikasi saat layar terkunci",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    NeubrutalistSwitch(
                        checked = settings.ghostNotificationEnabled,
                        onCheckedChange = { isChecked ->
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(ghostNotificationEnabled = isChecked) }
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Setting 4: Pengaturan Privasi & Kunci PIN
            NeubrutalistButton(
                onClick = onNavigateToPrivacy,
                variant = NeubrutalistButtonVariant.Light
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Buka Kunci PIN & Privasi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBlack
                )
            }

            // 4. Putus Hubungan Duo (Hanya jika terhubung)
            if (isPaired) {
                Spacer(modifier = Modifier.height(20.dp))

                NeubrutalistButton(
                    onClick = { showUnpairDialog = true },
                    variant = NeubrutalistButtonVariant.Destructive
                ) {
                    Icon(
                        imageVector = Icons.Default.HeartBroken,
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Putuskan Hubungan Duo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkBlack
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Dialog Edit Profil
        if (showEditProfileDialog) {
            EditProfileDialog(
                currentUser = effectiveUser,
                isLoading = isUpdatingProfile,
                errorMessage = editProfileError,
                onDismiss = {
                    if (!isUpdatingProfile) {
                        showEditProfileDialog = false
                    }
                },
                onSave = { newName, newStatus, newAvatar ->
                    scope.launch {
                        isUpdatingProfile = true
                        editProfileError = null
                        val res = authRepository.updateUserProfile(
                            displayName = newName,
                            status = newStatus,
                            avatarUrl = newAvatar
                        )
                        isUpdatingProfile = false
                        res.onSuccess {
                            showEditProfileDialog = false
                            Toast.makeText(context, "Profil berhasil disimpan!", Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            editProfileError = err.message ?: "Gagal memperbarui profil"
                        }
                    }
                }
            )
        }

        // Dialog Konfirmasi Putus Hubungan
        if (showUnpairDialog) {
            val partnerName = effectiveUser.partnerDisplayName ?: partnerUser.displayName
            NeubrutalistDialog(
                onDismissRequest = { showUnpairDialog = false },
                title = "Putuskan Hubungan?",
                message = "Apakah kamu yakin ingin memutuskan hubungan duo dengan $partnerName? Obrolan bersama akan ditutup.",
                confirmButtonText = "Ya, Putuskan",
                dismissButtonText = "Batal",
                isDestructive = true,
                onConfirm = {
                    scope.launch {
                        showUnpairDialog = false
                        pairingRepository.unpair(effectiveUser.userId)
                        Toast.makeText(context, "Hubungan telah diputuskan.", Toast.LENGTH_SHORT).show()
                        onUnpaired()
                    }
                }
            )
        }
    }
}
