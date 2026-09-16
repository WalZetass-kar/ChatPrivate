package com.duochat.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duochat.app.ui.theme.InkBlack

/**
 * A Neubrutalist Box container that renders a hard zero-blur offset shadow
 * and animates tactile press translation.
 */
@Composable
fun NeubrutalistBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    borderColor: Color = InkBlack,
    borderWidth: Dp = 2.5.dp,
    shadowColor: Color = InkBlack,
    shadowOffset: Dp = 4.dp,
    shape: Shape = RoundedCornerShape(16.dp),
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val currentShadowOffset = if (isPressed && onClick != null && enabled) (shadowOffset - 2.dp).coerceAtLeast(0.dp) else shadowOffset
    val contentOffset = if (isPressed && onClick != null && enabled) 2.dp else 0.dp

    Box(modifier = modifier) {
        // Shadow layer
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .background(shadowColor, shape)
            )
        }

        // Foreground interactive surface layer
        val clickableModifier = if (onClick != null) {
            Modifier.clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
        } else {
            Modifier
        }

        Box(
            modifier = Modifier
                .offset(x = contentOffset, y = contentOffset)
                .background(backgroundColor, shape)
                .border(borderWidth, borderColor, shape)
                .then(clickableModifier)
        ) {
            content()
        }
    }
}
