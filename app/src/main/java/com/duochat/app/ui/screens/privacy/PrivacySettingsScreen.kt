package com.duochat.app.ui.screens.privacy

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
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnKey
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.domain.model.UserSettings
import com.duochat.app.domain.repository.SettingsRepository
import com.duochat.app.security.EncryptionService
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
import com.duochat.app.ui.theme.CardCornerShape
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceContainerHigh
import com.duochat.app.ui.theme.SurfaceContainerLow
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PrivacySettingsScreen(
    settingsRepository: SettingsRepository,
    encryptionService: EncryptionService,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by settingsRepository.userSettings.collectAsState(initial = UserSettings(userId = ""))

    var showPassphraseDialog by remember { mutableStateOf(false) }
    val masterPassphrase = remember { encryptionService.generateMasterPassphrase() }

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

            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NeubrutalistIconButton(
                    onClick = onBackClick,
                    size = 38.dp,
                    borderWidth = 2.dp,
                    shadowOffset = 2.dp
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Privasi & Keamanan",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Pengaturan keamanan & proteksi lokal",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section: Chat Privacy Indicators
            Text(
                text = "INDIKATOR CHAT",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Read Receipts Toggle
                    SettingToggleRow(
                        title = "Laporan Dibaca (Read Receipts)",
                        subtitle = "Kirim centang dua biru saat pesan dibaca",
                        checked = settings.readReceiptEnabled,
                        onCheckedChange = { checked ->
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(readReceiptEnabled = checked) }
                            }
                        }
                    )

                    // Typing Indicator Toggle
                    SettingToggleRow(
                        title = "Indikator Mengetik",
                        subtitle = "Tampilkan status saat kamu sedang mengetik",
                        checked = settings.typingIndicatorEnabled,
                        onCheckedChange = { checked ->
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(typingIndicatorEnabled = checked) }
                            }
                        }
                    )

                    // Last Seen Visibility
                    SettingToggleRow(
                        title = "Waktu Terakhir Dilihat",
                        subtitle = "Izinkan pasangan melihat status online & terakhir aktif",
                        checked = settings.lastSeenVisibility,
                        onCheckedChange = { checked ->
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(lastSeenVisibility = checked) }
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section: Notifikasi
            Text(
                text = "PEMBERITAHUAN",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingToggleRow(
                        title = "Notifikasi Pesan Baru",
                        subtitle = "Terima peringatan saat pasangan mengirim pesan",
                        checked = settings.notificationEnabled,
                        onCheckedChange = { checked ->
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(notificationEnabled = checked) }
                            }
                        }
                    )

                    SettingToggleRow(
                        title = "Sembunyikan Isi Notifikasi",
                        subtitle = "Hanya tampilkan 'DuoChat • Pesan baru' tanpa isi",
                        checked = true,
                        onCheckedChange = { }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section: Kunci Aplikasi & Keystore
            Text(
                text = "KUNCI APLIKASI & KEBERSIHAN DATA",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextSecondary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
            )

            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Biometric Unlock
                    SettingToggleRow(
                        title = "Buka Kunci Biometrik",
                        subtitle = "Gunakan sidik jari atau Face Unlock untuk membuka chat",
                        checked = settings.biometricEnabled,
                        onCheckedChange = { checked ->
                            scope.launch {
                                settingsRepository.updateSettings { it.copy(biometricEnabled = checked) }
                            }
                        }
                    )

                    // PIN Code Setup
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PIN Rahasia Cepat (6 Digit)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "PIN saat ini: • • • • • •",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(AccentYellow, RoundedCornerShape(8.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                                .clickable {
                                    Toast.makeText(context, "PIN 6-digit aktif & terproteksi Keystore", Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Ubah PIN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }

                    // 12-word seed phrase view
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "12 Kata Frasa Sandi Master",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Satu-satunya kunci pemulihan jika ganti HP",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(PrimaryPink, RoundedCornerShape(8.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                                .clickable { showPassphraseDialog = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Lihat Kunci",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Section: Status Kriptografi Riil
            NeubrutalistCard(
                backgroundColor = AccentYellow.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(SurfaceCrisp, RoundedCornerShape(8.dp))
                                .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Status Kriptografi & Audit",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "• Algoritma: AES-256-GCM Authenticated Encryption\n" +
                               "• Material Kunci: Android KeyStore (Hardware TEE / Secure Enclave)\n" +
                               "• Database Supabase: Server hanya menyimpan Ciphertext & Nonce acak\n" +
                               "• Plaintext Logging: Nonaktif (Zero Plaintext Logging)",
                        fontSize = 11.sp,
                        color = TextPrimary,
                        lineHeight = 17.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // 12-Word Passphrase Dialog
        if (showPassphraseDialog) {
            NeubrutalistDialog(
                onDismissRequest = { showPassphraseDialog = false },
                title = "12 Kata Frasa Sandi Rahasia",
                message = "Catat 12 kata ini secara offline di tempat yang aman. Jangan bagikan ke orang lain selain pasanganmu!",
                confirmButtonText = "Sudah Dicatat",
                onConfirm = { showPassphraseDialog = false }
            ) {
                Column {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceContainerLow, RoundedCornerShape(12.dp))
                            .border(1.5.dp, InkBlack, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val chunked = masterPassphrase.chunked(3)
                        chunked.forEachIndexed { rowIndex, rowWords ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowWords.forEachIndexed { colIndex, word ->
                                    val number = rowIndex * 3 + colIndex + 1
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(SurfaceCrisp, RoundedCornerShape(6.dp))
                                            .border(1.dp, InkBlack, RoundedCornerShape(6.dp))
                                            .padding(vertical = 4.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$number. $word",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = InkBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        NeubrutalistSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
