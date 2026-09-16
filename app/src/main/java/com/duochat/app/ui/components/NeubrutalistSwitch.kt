package com.duochat.app.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.SurfaceContainerHigh
import com.duochat.app.ui.theme.SurfaceCrisp

@Composable
fun NeubrutalistSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = AccentEmerald,
    inactiveColor: Color = SurfaceContainerHigh
) {
    val trackWidth = 56.dp
    val trackHeight = 32.dp
    val knobSize = 24.dp
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 2.dp,
        label = "knobOffset"
    )

    Box(modifier = modifier) {
        // Drop shadow for track
        Box(
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .offset(x = 2.dp, y = 2.dp)
                .background(InkBlack, CircleShape)
        )

        // Track
        Box(
            modifier = Modifier
                .size(width = trackWidth, height = trackHeight)
                .background(if (checked) activeColor else inactiveColor, CircleShape)
                .border(2.5.dp, InkBlack, CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onCheckedChange(!checked) },
            contentAlignment = Alignment.CenterStart
        ) {
            // Knob shadow + Knob
            Box(
                modifier = Modifier
                    .offset(x = knobOffset)
                    .size(knobSize)
                    .background(SurfaceCrisp, CircleShape)
                    .border(2.dp, InkBlack, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = InkBlack
                    )
                }
            }
        }
    }
}
