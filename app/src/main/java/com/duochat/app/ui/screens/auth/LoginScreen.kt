package com.duochat.app.ui.screens.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.R
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.components.NeubrutalistCard
import com.duochat.app.ui.components.NeubrutalistTextField
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

@Composable
fun LoginScreen(
    onGoogleSignInClick: () -> Unit,
    onEmailSignInClick: (String) -> Unit,
    errorMessage: String? = null
) {
    var emailInput by remember { mutableStateOf("") }
    var showEmailForm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
            .padding(horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // App Logo
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(3.dp, InkBlack, RoundedCornerShape(26.dp))
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "DuoChat",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Satu aplikasi. Dua orang. Lebih privat.",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFDAD6), RoundedCornerShape(10.dp))
                        .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "⚠️ $errorMessage",
                        color = Color(0xFF93000A),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Tombol Masuk dengan Google
            NeubrutalistButton(
                onClick = onGoogleSignInClick,
                variant = NeubrutalistButtonVariant.Primary
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(SurfaceCrisp, CircleShape)
                        .border(1.5.dp, InkBlack, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = InkBlack
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Lanjut dengan Google",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBlack
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Opsi Masuk Cepat dengan Email
            if (!showEmailForm) {
                NeubrutalistButton(
                    onClick = { showEmailForm = true },
                    variant = NeubrutalistButtonVariant.Light
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Masuk dengan Email",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = InkBlack
                    )
                }
            } else {
                NeubrutalistCard(
                    backgroundColor = SurfaceCrisp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "ALAMAT EMAIL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )

                        NeubrutalistTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            placeholder = "contoh: kamu@gmail.com",
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.padding(end = 8.dp).size(18.dp)
                                )
                            },
                            singleLine = true
                        )

                        NeubrutalistButton(
                            onClick = {
                                if (emailInput.isNotBlank()) {
                                    onEmailSignInClick(emailInput.trim())
                                }
                            },
                            enabled = emailInput.isNotBlank(),
                            variant = NeubrutalistButtonVariant.Primary
                        ) {
                            Text(
                                text = "Masuk Sekarang 🚀",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = InkBlack
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
