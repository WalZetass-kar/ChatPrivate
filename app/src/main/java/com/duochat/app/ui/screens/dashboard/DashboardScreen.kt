package com.duochat.app.ui.screens.dashboard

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
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.domain.model.User
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.components.NeubrutalistCard
import com.duochat.app.ui.components.NeubrutalistDialog
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    currentUser: User?,
    onOpenChatClick: () -> Unit,
    onAudioCallClick: () -> Unit,
    onVideoCallClick: () -> Unit,
    onPairingClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onCamouflageClick: () -> Unit,
    onUnpairClick: () -> Unit
) {
    val context = LocalContext.current
    val isPaired = currentUser?.partnerId != null || currentUser?.conversationId != null
    val partnerName = currentUser?.partnerDisplayName ?: "Pasanganmu"
    val partnerAvatar = currentUser?.partnerAvatarUrl ?: "🐻"

    var showUnpairDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // 1. Top Header Profile Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onProfileClick() }
                ) {
                    // User Avatar Box
                    val isUserPhoto = currentUser?.avatarUrl?.let {
                        it.startsWith("http://") || it.startsWith("https://") || it.startsWith("content://") || it.startsWith("/")
                    } ?: false

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(PrimaryPink, RoundedCornerShape(14.dp))
                            .border(2.5.dp, InkBlack, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isUserPhoto) {
                            AsyncImage(
                                model = currentUser?.avatarUrl,
                                contentDescription = "Foto Profil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = currentUser?.avatarUrl ?: "🐱",
                                fontSize = 24.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Halo, ${currentUser?.displayName ?: "Kamu"}!",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = currentUser?.status ?: "Siap mengobrol ✨",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary,
                            maxLines = 1
                        )
                    }
                }

                NeubrutalistIconButton(
                    onClick = onPrivacyClick,
                    backgroundColor = SurfaceCrisp,
                    size = 40.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Privasi",
                        tint = InkBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Status Pasangan (Card Utama)
            if (!isPaired) {
                // Not Paired State Card
                NeubrutalistCard(
                    backgroundColor = AccentYellow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(SurfaceCrisp, CircleShape)
                                .border(2.dp, InkBlack, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Belum Ada Pasangan",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Hubungkan DuoChat dengan pasanganmu menggunakan kode pairing unik agar obrolan aktif.",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        NeubrutalistButton(
                            onClick = onPairingClick,
                            variant = NeubrutalistButtonVariant.Primary
                        ) {
                            Text(
                                text = "Hubungkan Pasangan Sekarang 🔗",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkBlack
                            )
                        }
                    }
                }
            } else {
                // Paired Intimate Duo Card
                NeubrutalistCard(
                    backgroundColor = SurfaceCrisp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Double Avatar Heart Bridge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Kamu
                            val isUserPhotoCard = currentUser?.avatarUrl?.let {
                                it.startsWith("http://") || it.startsWith("https://") || it.startsWith("content://") || it.startsWith("/")
                            } ?: false

                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .background(PrimaryPink, RoundedCornerShape(18.dp))
                                    .border(2.5.dp, InkBlack, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isUserPhotoCard) {
                                    AsyncImage(
                                        model = currentUser?.avatarUrl,
                                        contentDescription = "Foto Kamu",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(text = currentUser?.avatarUrl ?: "🐱", fontSize = 30.sp)
                                }
                            }

                            // Heart Bridge
                            Box(
                                modifier = Modifier
                                    .offset(y = (-6).dp)
                                    .padding(horizontal = 10.dp)
                                    .size(34.dp)
                                    .background(AccentCoral, CircleShape)
                                    .border(2.dp, InkBlack, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Pasangan
                            val isPartnerPhotoCard = partnerAvatar.let {
                                it.startsWith("http://") || it.startsWith("https://") || it.startsWith("content://") || it.startsWith("/")
                            }

                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .background(AccentYellow, RoundedCornerShape(18.dp))
                                    .border(2.5.dp, InkBlack, RoundedCornerShape(18.dp))
                                    .clip(RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPartnerPhotoCard) {
                                    AsyncImage(
                                        model = partnerAvatar,
                                        contentDescription = "Foto Pasangan",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(text = partnerAvatar, fontSize = 30.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = partnerName,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = TextPrimary
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(AccentEmerald, CircleShape)
                                        .border(1.dp, InkBlack, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Online sekarang",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Tombol Buka Chat Utama
                        NeubrutalistButton(
                            onClick = onOpenChatClick,
                            variant = NeubrutalistButtonVariant.Primary
                        ) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Buka Ruang Obrolan 💬",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkBlack
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Tombol Telepon & Video Call
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                NeubrutalistButton(
                                    onClick = onAudioCallClick,
                                    variant = NeubrutalistButtonVariant.Light
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Call,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Telepon",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkBlack
                                    )
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                NeubrutalistButton(
                                    onClick = onVideoCallClick,
                                    variant = NeubrutalistButtonVariant.Destructive
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = null,
                                        tint = InkBlack,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Video Call",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkBlack
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Menu & Pengaturan Utama
            Text(
                text = "Pengaturan & Opsi",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DashboardMenuItem(
                    icon = Icons.Default.Settings,
                    title = "Pengaturan",
                    subtitle = "Profil, nama & foto, privasi, berkas & keamanan",
                    badgeColor = PrimaryPink,
                    onClick = onProfileClick
                )

                if (isPaired) {
                    DashboardMenuItem(
                        icon = Icons.Default.LinkOff,
                        title = "Putus Hubungan (Unpair)",
                        subtitle = "Hapus koneksi duo dengan pasangan",
                        badgeColor = Color(0xFFFFDAD6),
                        titleColor = Color(0xFFBA1A1A),
                        onClick = { showUnpairDialog = true }
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }

        // Dialog Konfirmasi Unpair
        if (showUnpairDialog) {
            NeubrutalistDialog(
                onDismissRequest = { showUnpairDialog = false },
                title = "Putus Hubungan Duo?",
                message = "Apakah kamu yakin ingin memutuskan hubungan dengan $partnerName? Obrolan akan ditutup dan kamu bisa menghubungkan pasangan baru.",
                confirmButtonText = "Ya, Putus Hubungan",
                dismissButtonText = "Batal",
                onConfirm = {
                    showUnpairDialog = false
                    onUnpairClick()
                }
            )
        }
    }
}

@Composable
private fun DashboardMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeColor: Color,
    titleColor: Color = TextPrimary,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        // Shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = 2.5.dp)
                .background(InkBlack, RoundedCornerShape(12.dp))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceCrisp, RoundedCornerShape(12.dp))
                .border(2.dp, InkBlack, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(badgeColor, RoundedCornerShape(10.dp))
                        .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
