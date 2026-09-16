package com.duochat.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.SurfaceCrisp

@Composable
fun NeubrutalistIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceCrisp,
    borderColor: Color = InkBlack,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 2.5.dp,
    shape: Shape = RoundedCornerShape(12.dp),
    size: Dp = 42.dp,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    NeubrutalistBox(
        modifier = modifier.size(size),
        backgroundColor = if (enabled) backgroundColor else backgroundColor.copy(alpha = 0.5f),
        borderColor = borderColor,
        borderWidth = borderWidth,
        shadowOffset = if (enabled) shadowOffset else 1.dp,
        shape = shape,
        onClick = if (enabled) onClick else null,
        enabled = enabled
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}
