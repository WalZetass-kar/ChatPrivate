package com.duochat.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

// Specific Neubrutalist Shapes
val ButtonCornerShape = RoundedCornerShape(14.dp)
val CardCornerShape = RoundedCornerShape(18.dp)
val ChipCornerShape = RoundedCornerShape(9999.dp)
val PinBoxShape = RoundedCornerShape(12.dp)

// Asymmetric message bubble shapes
val IncomingBubbleShape = RoundedCornerShape(
    topStart = 4.dp,
    topEnd = 18.dp,
    bottomEnd = 18.dp,
    bottomStart = 18.dp
)

val OutgoingBubbleShape = RoundedCornerShape(
    topStart = 18.dp,
    topEnd = 4.dp,
    bottomEnd = 18.dp,
    bottomStart = 18.dp
)
