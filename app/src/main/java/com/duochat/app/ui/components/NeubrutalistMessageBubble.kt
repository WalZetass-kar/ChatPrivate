package com.duochat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.duochat.app.domain.model.MessageDeliveryStatus
import com.duochat.app.domain.model.MessageType
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.IncomingBubbleShape
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.OutgoingBubbleShape
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun NeubrutalistMessageBubble(
    text: String,
    isOutgoing: Boolean,
    timestamp: String,
    status: MessageDeliveryStatus = MessageDeliveryStatus.SENT,
    messageType: MessageType = MessageType.TEXT,
    attachmentUrl: String? = null,
    audioDuration: String? = null,
    replySnippet: String? = null,
    isEdited: Boolean = false,
    isExpiring: Boolean = false,
    senderName: String = "Pasangan",
    isPlaying: Boolean = false,
    onLongClick: () -> Unit = {},
    onClick: () -> Unit = {},
    onAudioPlayToggle: () -> Unit = {}
) {
    val bubbleColor = if (isOutgoing) PrimaryPink else SurfaceCrisp
    val bubbleShape = if (isOutgoing) OutgoingBubbleShape else IncomingBubbleShape
    val horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 3.dp),
        horizontalAlignment = horizontalAlignment
    ) {
        // Sender label & time above bubble if incoming
        if (!isOutgoing) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(bottom = 2.dp, start = 4.dp)
            ) {
                Text(
                    text = senderName,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Box(modifier = Modifier.size(3.dp).background(TextSecondary, CircleShape))
                Text(
                    text = timestamp,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
        }

        val bubbleWidthModifier = if (messageType == MessageType.IMAGE || messageType == MessageType.AUDIO) {
            Modifier.widthIn(min = 200.dp, max = 290.dp)
        } else {
            Modifier.widthIn(min = 48.dp, max = 285.dp)
        }

        Box(
            modifier = bubbleWidthModifier
        ) {
            // Drop shadow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 2.5.dp, y = 2.5.dp)
                    .background(InkBlack, bubbleShape)
            )

            // Main Bubble surface
            Column(
                modifier = Modifier
                    .background(bubbleColor, bubbleShape)
                    .border(2.5.dp, InkBlack, bubbleShape)
                    .combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick
                    )
                    .padding(12.dp)
            ) {
                // Reply quote if present
                if (!replySnippet.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .background(InkBlack.copy(alpha = 0.08f), RoundedCornerShape(6.dp))
                            .border(1.dp, InkBlack, RoundedCornerShape(6.dp))
                            .padding(6.dp)
                    ) {
                        Text(
                            text = replySnippet,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            maxLines = 2
                        )
                    }
                }

                // Image attachment preview
                if (messageType == MessageType.IMAGE && !attachmentUrl.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                    ) {
                        AsyncImage(
                            model = attachmentUrl,
                            contentDescription = "Attachment",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Voice audio note layout
                if (messageType == MessageType.AUDIO) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NeubrutalistIconButton(
                            onClick = onAudioPlayToggle,
                            size = 36.dp,
                            backgroundColor = AccentYellow,
                            borderWidth = 1.5.dp,
                            shadowOffset = 1.5.dp
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                modifier = Modifier.size(20.dp),
                                tint = InkBlack
                            )
                        }

                        // Simulated audio waveform
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val heights = listOf(8, 14, 20, 12, 22, 16, 10, 18, 14, 22, 12, 16, 6, 10, 6)
                            heights.forEach { h ->
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(h.dp)
                                        .background(InkBlack, CircleShape)
                                )
                            }
                        }

                        Text(
                            text = audioDuration ?: "0:24",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkBlack
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                }

                // Text body
                if (text.isNotBlank()) {
                    Text(
                        text = text,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 21.sp,
                        color = TextPrimary
                    )
                }

                // Bottom meta: Expiring indicator, Edited flag, time & status
                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isExpiring) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Expiring",
                            modifier = Modifier.size(11.dp),
                            tint = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "24j",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    if (isEdited) {
                        Text(
                            text = "Diedit • ",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }

                    if (isOutgoing) {
                        Text(
                            text = timestamp,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))

                        // Sent / Delivered / Read / Pending indicator
                        when (status) {
                            MessageDeliveryStatus.PENDING -> {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = "Pending",
                                    modifier = Modifier.size(13.dp),
                                    tint = TextSecondary
                                )
                            }
                            MessageDeliveryStatus.SENT -> {
                                Icon(
                                    imageVector = Icons.Default.Done,
                                    contentDescription = "Sent",
                                    modifier = Modifier.size(14.dp),
                                    tint = InkBlack
                                )
                            }
                            MessageDeliveryStatus.DELIVERED -> {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Delivered",
                                    modifier = Modifier.size(14.dp),
                                    tint = InkBlack
                                )
                            }
                            MessageDeliveryStatus.READ -> {
                                Icon(
                                    imageVector = Icons.Default.DoneAll,
                                    contentDescription = "Read",
                                    modifier = Modifier.size(14.dp),
                                    tint = AccentCoral
                                )
                            }
                            MessageDeliveryStatus.FAILED -> {
                                Text(
                                    text = "⚠️ Gagal",
                                    fontSize = 10.sp,
                                    color = Color(0xFFBA1A1A),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
