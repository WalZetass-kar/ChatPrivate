package com.duochat.app.ui.screens.chat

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.ui.components.NeubrutalistBottomSheet
import com.duochat.app.ui.components.NeubrutalistChip
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.components.NeubrutalistSwitch
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.AccentMutedPink
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.CardCornerShape
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

@Composable
fun AttachmentTrayBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    onSelectPhoto: () -> Unit,
    onSelectVoice: () -> Unit,
    onSelectCanvas: () -> Unit,
    onSelectVaultFile: () -> Unit,
    onSelectMood: () -> Unit,
    onSelectLocation: () -> Unit
) {
    var autoScramble by remember { mutableStateOf(true) }

    NeubrutalistBottomSheet(
        visible = visible,
        onDismissRequest = onDismissRequest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            // Header with partner name and dismiss close button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Bagikan Khusus Berdua",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .background(AccentCoral, CircleShape)
                                .border(1.5.dp, InkBlack, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kirim foto, berkas, atau suara langsung",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                NeubrutalistIconButton(
                    onClick = onDismissRequest,
                    size = 36.dp,
                    backgroundColor = SurfaceCrisp,
                    borderWidth = 2.dp,
                    shadowOffset = 2.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2-column Grid of Attachment Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AttachmentGridCard(
                    title = "Galeri & Foto",
                    subtitle = "Kirim foto / video",
                    icon = Icons.Default.FolderSpecial,
                    backgroundColor = AccentCoral,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSelectPhoto()
                        onDismissRequest()
                    }
                )
                AttachmentGridCard(
                    title = "Voice Note",
                    subtitle = "Pesan suara",
                    icon = Icons.Default.Mic,
                    backgroundColor = PrimaryPink,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSelectVoice()
                        onDismissRequest()
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AttachmentGridCard(
                    title = "Dokumen",
                    subtitle = "Berkas & file",
                    icon = Icons.Default.CleaningServices,
                    backgroundColor = AccentYellow,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSelectVaultFile()
                        onDismissRequest()
                    }
                )
                AttachmentGridCard(
                    title = "Coret Gambar",
                    subtitle = "Gambar bersama",
                    icon = Icons.Default.Draw,
                    backgroundColor = SurfaceCrisp,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSelectCanvas()
                        onDismissRequest()
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AttachmentGridCard(
                    title = "Stiker & Mood",
                    subtitle = "Kirim emoji lucu",
                    icon = Icons.Default.Mood,
                    backgroundColor = AccentMutedPink,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSelectMood()
                        onDismissRequest()
                    }
                )
                AttachmentGridCard(
                    title = "Lokasi",
                    subtitle = "Bagikan lokasi",
                    icon = Icons.Default.NearMe,
                    backgroundColor = Color(0xFFFFB2B6),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        onSelectLocation()
                        onDismissRequest()
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Auto-scramble Metadata Card
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 3.dp)
                        .background(InkBlack, CardCornerShape)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceCrisp, CardCornerShape)
                        .border(2.5.dp, InkBlack, CardCornerShape)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(AccentYellow, RoundedCornerShape(10.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Auto-scramble metadata",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "EXIF, GPS & timestamp dihapus otomatis",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    NeubrutalistSwitch(
                        checked = autoScramble,
                        onCheckedChange = { autoScramble = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Technical Key Enclave Micro-copy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.EnhancedEncryption,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Privasi terjaga aman & terenkripsi",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }

                Text(
                    text = "Hapus Riwayat",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AttachmentGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(modifier = modifier) {
        // Shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .background(InkBlack, RoundedCornerShape(16.dp))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, RoundedCornerShape(16.dp))
                .border(2.5.dp, InkBlack, RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SurfaceCrisp, RoundedCornerShape(10.dp))
                    .border(2.dp, InkBlack, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = InkBlack,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .background(SurfaceCrisp.copy(alpha = 0.85f), RoundedCornerShape(6.dp))
                        .border(1.dp, InkBlack, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = subtitle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = InkBlack
                    )
                }
            }
        }
    }
}
