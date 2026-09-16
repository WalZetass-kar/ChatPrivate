package com.duochat.app.ui.screens.profile

import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.R
import com.duochat.app.domain.model.User
import com.duochat.app.domain.repository.AuthRepository
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.components.NeubrutalistCard
import com.duochat.app.ui.components.NeubrutalistTextField
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun SetupProfileScreen(
    currentUser: User?,
    authRepository: AuthRepository,
    onProfileSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var displayName by remember { mutableStateOf(currentUser?.displayName?.takeIf { it != "User" && it != "Kamu" } ?: "") }
    var selectedAvatar by remember { mutableStateOf(currentUser?.avatarUrl ?: "🐱") }
    var statusMood by remember { mutableStateOf(currentUser?.status ?: "Lagi kangen kamu ❤️") }
    var isLoading by remember { mutableStateOf(false) }

    val avatarOptions = listOf("🐱", "🐻", "🐰", "🦊", "🐼", "🐶", "🦁", "🐧")
    val moodOptions = listOf("Lagi kangen kamu ❤️", "Lagi santai ✨", "Lagi sibuk 💼", "Ngantuk banget 😴")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // App Logo
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.5.dp, InkBlack, RoundedCornerShape(18.dp))
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Atur Profil Kamu",
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Pilih avatar dan nama panggilan agar pasanganmu langsung mengenalimu.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Card 1: Avatar Selector
            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "PILIH AVATAR",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Selected Large Avatar Preview
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(PrimaryPink, RoundedCornerShape(22.dp))
                            .border(3.dp, InkBlack, RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = selectedAvatar, fontSize = 42.sp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 8-Avatar Option Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        avatarOptions.take(4).forEach { emoji ->
                            AvatarChoiceItem(
                                emoji = emoji,
                                isSelected = selectedAvatar == emoji,
                                onClick = { selectedAvatar = emoji }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        avatarOptions.drop(4).forEach { emoji ->
                            AvatarChoiceItem(
                                emoji = emoji,
                                isSelected = selectedAvatar == emoji,
                                onClick = { selectedAvatar = emoji }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card 2: Nama Panggilan Input
            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "NAMA PANGGILAN",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NeubrutalistTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        placeholder = "Contoh: Raka, Sayang, Ayang...",
                        singleLine = true
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card 3: Status / Mood Saat Ini
            NeubrutalistCard(
                backgroundColor = SurfaceCrisp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "STATUS SAAT INI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        moodOptions.forEach { mood ->
                            val isSelected = statusMood == mood
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isSelected) AccentYellow else BgCanvas,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                                    .clickable { statusMood = mood }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = mood,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save and Continue Button
            NeubrutalistButton(
                onClick = {
                    val finalName = displayName.trim()
                    if (finalName.isBlank()) {
                        Toast.makeText(context, "Silakan isi nama panggilanmu terlebih dahulu", Toast.LENGTH_SHORT).show()
                        return@NeubrutalistButton
                    }

                    isLoading = true
                    scope.launch {
                        authRepository.updateUserProfile(
                            displayName = finalName,
                            status = statusMood,
                            avatarUrl = selectedAvatar
                        )
                        isLoading = false
                        Toast.makeText(context, "Profil berhasil disimpan! ✨", Toast.LENGTH_SHORT).show()
                        onProfileSaved()
                    }
                },
                enabled = !isLoading,
                variant = NeubrutalistButtonVariant.Primary
            ) {
                Text(
                    text = if (isLoading) "Menyimpan..." else "Simpan & Lanjutkan 🚀",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBlack
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
private fun AvatarChoiceItem(
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .background(
                if (isSelected) AccentYellow else SurfaceCrisp,
                RoundedCornerShape(12.dp)
            )
            .border(
                if (isSelected) 2.5.dp else 1.5.dp,
                InkBlack,
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 24.sp)
    }
}
