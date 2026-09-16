package com.duochat.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.SurfaceContainerHigh
import com.duochat.app.ui.theme.SurfaceCrisp

@Composable
fun NeubrutalistSkeletonBox(
    modifier: Modifier = Modifier,
    height: Dp = 24.dp,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp)
) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier
            .height(height)
            .background(SurfaceContainerHigh.copy(alpha = alpha), shape)
            .border(2.dp, InkBlack.copy(alpha = 0.5f), shape)
    )
}

@Composable
fun NeubrutalistChatSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        NeubrutalistSkeletonBox(
            modifier = Modifier.size(width = 180.dp, height = 48.dp),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        NeubrutalistSkeletonBox(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(56.dp),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        NeubrutalistSkeletonBox(
            modifier = Modifier.size(width = 220.dp, height = 40.dp),
            shape = RoundedCornerShape(14.dp)
        )
    }
}
