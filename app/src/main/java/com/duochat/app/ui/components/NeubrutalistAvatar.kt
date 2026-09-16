package com.duochat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp

@Composable
fun NeubrutalistAvatar(
    imageUrl: String?,
    displayName: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    backgroundColor: Color = AccentYellow,
    isOnline: Boolean? = null,
    badgeText: String? = null
) {
    Box(modifier = modifier) {
        // Shadow
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = 2.5.dp, y = 2.5.dp)
                .background(InkBlack, CircleShape)
        )

        // Avatar circle
        Box(
            modifier = Modifier
                .size(size)
                .background(backgroundColor, CircleShape)
                .border(2.5.dp, InkBlack, CircleShape)
                .clip(CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(size)
                )
            } else {
                // Emoji or initial
                val initial = if (displayName.isNotEmpty()) {
                    if (displayName.first().isSurrogate() || displayName.length >= 2 && Character.isSurrogatePair(displayName[0], displayName[1])) {
                        displayName.take(2)
                    } else {
                        displayName.take(1).uppercase()
                    }
                } else "🌸"

                Text(
                    text = initial,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.42f).sp,
                    color = InkBlack
                )
            }
        }

        // Online status dot
        if (isOnline == true) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .align(Alignment.BottomEnd)
                    .background(AccentEmerald, CircleShape)
                    .border(2.dp, InkBlack, CircleShape)
            )
        }

        // Optional badge like "Kamu" or "Alex"
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 6.dp)
                    .background(SurfaceCrisp, CircleShape)
                    .border(1.5.dp, InkBlack, CircleShape)
                    .offset(x = 0.5.dp, y = 0.5.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkBlack
                )
            }
        }
    }
}
