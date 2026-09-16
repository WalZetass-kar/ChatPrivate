package com.duochat.app.ui.screens.onboarding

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.ui.components.NeubrutalistButton
import com.duochat.app.ui.components.NeubrutalistButtonVariant
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

data class OnboardingPageData(
    val badge: String,
    val title: String,
    val description: String,
    val emoji: String,
    val cardColor: Color
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit
) {
    var currentPage by remember { mutableIntStateOf(0) }

    val pages = listOf(
        OnboardingPageData(
            badge = "LANGKAH 1",
            title = "Cuma Kamu dan Dia",
            description = "Ruang obrolan intim yang hanya menampung 2 orang. Tanpa grup, tanpa pesan berantai, tanpa distraksi dunia luar.",
            emoji = "🐱❤️🐻",
            cardColor = PrimaryPink
        ),
        OnboardingPageData(
            badge = "LANGKAH 2",
            title = "Pesan Lebih Privat",
            description = "Terenkripsi aman. Berbagi foto, voice note, dan catatan penting tanpa khawatir bocor ke luar.",
            emoji = "🔐✨",
            cardColor = AccentYellow
        ),
        OnboardingPageData(
            badge = "LANGKAH 3",
            title = "Hubungkan Sekarang",
            description = "Gunakan kode pairing unik 8 digit atau scan QR. Sekali terhubung, channel pribadi langsung aktif selamanya.",
            emoji = "🎉🚀",
            cardColor = AccentCoral
        )
    )

    val currentData = pages[currentPage]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar: Step & Skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(AccentYellow, CircleShape)
                        .border(2.dp, InkBlack, CircleShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${currentPage + 1} dari 3",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkBlack
                    )
                }

                if (currentPage < 2) {
                    TextButton(onClick = onFinished) {
                        Text(
                            text = "Lewati",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Main Graphic & Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Large Hero Box
                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Shadow
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .offset(x = 6.dp, y = 6.dp)
                            .background(InkBlack, RoundedCornerShape(28.dp))
                    )

                    // Hero Card
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .background(currentData.cardColor, RoundedCornerShape(28.dp))
                            .border(3.5.dp, InkBlack, RoundedCornerShape(28.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = currentData.emoji,
                            fontSize = 54.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = currentData.title,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentData.description,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Page Dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val isSelected = index == currentPage
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 24.dp else 10.dp, 10.dp)
                                .background(
                                    if (isSelected) PrimaryPink else SurfaceCrisp,
                                    RoundedCornerShape(5.dp)
                                )
                                .border(1.5.dp, InkBlack, RoundedCornerShape(5.dp))
                        )
                    }
                }
            }

            // Bottom CTA
            NeubrutalistButton(
                onClick = {
                    if (currentPage < 2) {
                        currentPage++
                    } else {
                        onFinished()
                    }
                },
                variant = NeubrutalistButtonVariant.Primary
            ) {
                Text(
                    text = if (currentPage < 2) "Lanjut" else "Mulai Sekarang ✨",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkBlack
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (currentPage < 2) Icons.Default.ArrowForward else Icons.Default.Done,
                    contentDescription = null,
                    tint = InkBlack,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
