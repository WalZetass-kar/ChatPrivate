package com.duochat.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duochat.app.ui.theme.CardCornerShape
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.SurfaceCrisp

@Composable
fun NeubrutalistCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceCrisp,
    borderColor: Color = InkBlack,
    borderWidth: Dp = 2.5.dp,
    shadowOffset: Dp = 4.dp,
    shape: Shape = CardCornerShape,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    NeubrutalistBox(
        modifier = modifier,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        shadowOffset = shadowOffset,
        shape = shape,
        onClick = onClick
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}
