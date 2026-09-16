package com.duochat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp

@Composable
fun DuoChatLogo(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp
) {
    val scale = size / 120.dp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Drop shadow for whole badge
        Box(
            modifier = Modifier
                .size(108.dp * scale)
                .offset(x = 5.dp * scale, y = 5.dp * scale)
                .background(InkBlack, RoundedCornerShape(26.dp * scale))
        )

        // Outer container
        Box(
            modifier = Modifier
                .size(108.dp * scale)
                .background(PrimaryPink, RoundedCornerShape(26.dp * scale))
                .border(3.dp * scale, InkBlack, RoundedCornerShape(26.dp * scale)),
            contentAlignment = Alignment.Center
        ) {
            // Bubble 1 (Cream/White)
            Box(
                modifier = Modifier
                    .offset(x = (-16).dp * scale, y = (-12).dp * scale)
                    .size(width = 52.dp * scale, height = 44.dp * scale)
                    .background(SurfaceCrisp, RoundedCornerShape(14.dp * scale))
                    .border(2.5.dp * scale, InkBlack, RoundedCornerShape(14.dp * scale)),
                contentAlignment = Alignment.Center
            ) {
                // Eyes & Smile
                Text(
                    text = "• ‿ •",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (13f * scale).sp,
                    color = InkBlack
                )
            }

            // Bubble 2 (Pastel Yellow)
            Box(
                modifier = Modifier
                    .offset(x = 16.dp * scale, y = 14.dp * scale)
                    .size(width = 50.dp * scale, height = 44.dp * scale)
                    .background(AccentYellow, RoundedCornerShape(14.dp * scale))
                    .border(2.5.dp * scale, InkBlack, RoundedCornerShape(14.dp * scale)),
                contentAlignment = Alignment.Center
            ) {
                // Eyes & Smile
                Text(
                    text = "◡̈",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (16f * scale).sp,
                    color = InkBlack
                )
            }

            // Heart Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-4).dp * scale, y = 6.dp * scale)
                    .size(24.dp * scale)
                    .background(AccentCoral, CircleShape)
                    .border(2.dp * scale, InkBlack, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = InkBlack,
                    modifier = Modifier.size(13.dp * scale)
                )
            }
        }
    }
}
