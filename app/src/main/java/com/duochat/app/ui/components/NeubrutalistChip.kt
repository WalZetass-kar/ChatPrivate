package com.duochat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.ChipCornerShape
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.TextPrimary

@Composable
fun NeubrutalistChip(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = AccentYellow,
    textColor: Color = TextPrimary,
    borderColor: Color = InkBlack,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 2.dp,
    shape: Shape = ChipCornerShape,
    icon: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    Box(modifier = modifier) {
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .background(borderColor, shape)
            )
        }

        val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

        Row(
            modifier = Modifier
                .background(backgroundColor, shape)
                .border(borderWidth, borderColor, shape)
                .then(clickModifier)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                icon()
                Box(modifier = Modifier.padding(end = 4.dp))
            }
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                letterSpacing = 0.02.sp
            )
        }
    }
}
