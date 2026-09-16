package com.duochat.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.duochat.app.ui.theme.ButtonCornerShape
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp

enum class NeubrutalistButtonVariant {
    Primary,   // Bubblegum pink background
    Secondary, // Surface white or pale yellow background
    Destructive, // Coral alert background
    Light
}

@Composable
fun NeubrutalistButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: NeubrutalistButtonVariant = NeubrutalistButtonVariant.Primary,
    backgroundColor: Color? = null,
    textColor: Color = InkBlack,
    enabled: Boolean = true,
    shape: Shape = ButtonCornerShape,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 3.5.dp,
    content: @Composable RowScope.() -> Unit
) {
    val bg = backgroundColor ?: when (variant) {
        NeubrutalistButtonVariant.Primary -> PrimaryPink
        NeubrutalistButtonVariant.Secondary -> SurfaceCrisp
        NeubrutalistButtonVariant.Destructive -> Color(0xFFFF7F8A)
        NeubrutalistButtonVariant.Light -> Color(0xFFFFE59A)
    }

    NeubrutalistBox(
        modifier = modifier,
        backgroundColor = if (enabled) bg else bg.copy(alpha = 0.5f),
        borderColor = InkBlack,
        borderWidth = borderWidth,
        shadowOffset = if (enabled) shadowOffset else 1.dp,
        shape = shape,
        onClick = if (enabled) onClick else null,
        enabled = enabled
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
