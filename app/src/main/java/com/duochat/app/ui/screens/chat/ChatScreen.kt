package com.duochat.app.ui.screens.chat

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.Settings
import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.core.content.ContextCompat
import com.duochat.app.media.VoicePlayerHelper
import com.duochat.app.media.VoiceRecorderHelper
import java.io.File
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.domain.model.Message
import com.duochat.app.domain.model.MessageType
import com.duochat.app.domain.model.User
import com.duochat.app.domain.repository.ChatRepository
import com.duochat.app.ui.components.EmojiPickerView
import com.duochat.app.ui.components.NeubrutalistAvatar
import com.duochat.app.ui.components.NeubrutalistDialog
import com.duochat.app.ui.components.NeubrutalistIconButton
import com.duochat.app.ui.components.NeubrutalistMessageBubble
import com.duochat.app.ui.components.NeubrutalistTextField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentEmerald
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceContainerHigh
import com.duochat.app.ui.theme.SurfaceContainerLow
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    currentUser: User,
    partnerUser: User,
    chatRepository: ChatRepository,
    onNavigateToProfile: () -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val conversationId = com.duochat.app.util.UuidHelper.toValidUuid(currentUser.conversationId ?: "conv_duo_main")
    val messages by chatRepository.getMessages(conversationId).collectAsState(initial = emptyList())
    val isPartnerTyping by chatRepository.getTypingStatus(conversationId).collectAsState(initial = false)

    var textInput by remember { mutableStateOf("") }
    var replyingToMessage by remember { mutableStateOf<Message?>(null) }
    var selectedMessageForAction by remember { mutableStateOf<Message?>(null) }
    var showActionMenu by remember { mutableStateOf(false) }
    var showAttachmentTray by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var editTextValue by remember { mutableStateOf("") }
    var showInfoDialog by remember { mutableStateOf(false) }
    var isRecordingAudio by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var showEmojiPicker by remember { mutableStateOf(false) }
    var currentlyPlayingAudioId by remember { mutableStateOf<String?>(null) }

    val voiceRecorder = remember { VoiceRecorderHelper(context) }
    val voicePlayer = remember { VoicePlayerHelper() }

    DisposableEffect(Unit) {
        onDispose {
            voiceRecorder.cancelRecording()
            voicePlayer.stop()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val res = voiceRecorder.startRecording()
            if (res.isSuccess) {
                isRecordingAudio = true
                showEmojiPicker = false
            } else {
                Toast.makeText(context, "Gagal memulai perekam audio", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Izin mikrofon diperlukan untuk merekam voice note", Toast.LENGTH_SHORT).show()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            scope.launch {
                chatRepository.sendMessage(
                    conversationId = conversationId,
                    senderId = currentUser.userId,
                    plaintext = "Foto 📷",
                    messageType = MessageType.IMAGE,
                    attachmentUrl = it.toString()
                )
                Toast.makeText(context, "Foto berhasil dikirim!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val fileName = it.lastPathSegment ?: "berkas"
            scope.launch {
                chatRepository.sendMessage(
                    conversationId = conversationId,
                    senderId = currentUser.userId,
                    plaintext = "Dokumen: $fileName 📄",
                    messageType = MessageType.DOCUMENT,
                    attachmentUrl = it.toString()
                )
                Toast.makeText(context, "Berkas berhasil dikirim!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Live Voice Recording Timer
    LaunchedEffect(isRecordingAudio) {
        if (isRecordingAudio) {
            recordingSeconds = 0
            while (isRecordingAudio) {
                delay(1000)
                recordingSeconds++
            }
        }
    }

    // Scroll to latest message on new messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgCanvas)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Neubrutalist Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgCanvas)
                    .statusBarsPadding()
                    .border(width = 2.dp, color = InkBlack)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (onBackClick != null) {
                            NeubrutalistIconButton(
                                onClick = onBackClick,
                                size = 38.dp,
                                borderWidth = 2.dp,
                                shadowOffset = 2.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = InkBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        // Partner Avatar
                        NeubrutalistAvatar(
                            imageUrl = partnerUser.avatarUrl,
                            displayName = partnerUser.displayName,
                            size = 40.dp,
                            backgroundColor = AccentYellow,
                            isOnline = true
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = partnerUser.displayName,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(SurfaceContainerHigh, CircleShape)
                                        .border(1.dp, InkBlack, CircleShape)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "Berdua",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(AccentEmerald, CircleShape)
                                        .border(1.dp, InkBlack, CircleShape)
                                )
                                Text(
                                    text = if (isPartnerTyping) "Sedang mengetik... ✍️" else partnerUser.status,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isPartnerTyping) AccentCoral else TextSecondary
                                )
                            }
                        }
                    }

                    // Profile / Ruang Berdua shortcut button
                    NeubrutalistIconButton(
                        onClick = onNavigateToProfile,
                        size = 38.dp,
                        backgroundColor = PrimaryPink,
                        borderWidth = 2.dp,
                        shadowOffset = 2.dp
                    ) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = "Profil Ruang Berdua",
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Chat Messages Stream
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (messages.isEmpty()) {
                    // Empty state
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(AccentYellow, CircleShape)
                                .border(2.5.dp, InkBlack, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "💌", fontSize = 32.sp)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Belum Ada Pesan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kirim pesan pertamamu ke ${partnerUser.displayName}. Ruang ini hanya milik kalian berdua.",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Date stamp header
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(SurfaceContainerHigh, CircleShape)
                                        .border(1.5.dp, InkBlack, CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = AccentCoral,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Hari Ini, Bersama di DuoChat",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        items(messages, key = { it.messageId }) { message ->
                            val isOutgoing = message.senderId != partnerUser.userId
                            val formattedTime = remember(message.createdAt) {
                                SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.createdAt))
                            }
                            val isAudioPlaying = currentlyPlayingAudioId == message.messageId

                            NeubrutalistMessageBubble(
                                text = message.plaintext,
                                isOutgoing = isOutgoing,
                                timestamp = formattedTime,
                                status = message.status,
                                messageType = message.messageType,
                                attachmentUrl = message.attachmentUrl,
                                audioDuration = message.audioDuration,
                                replySnippet = message.replySnippet,
                                isEdited = message.editedAt != null,
                                isExpiring = message.isExpiring,
                                senderName = partnerUser.displayName,
                                isPlaying = isAudioPlaying,
                                onLongClick = {
                                    selectedMessageForAction = message
                                    showActionMenu = true
                                },
                                onClick = {
                                    if (message.messageType == MessageType.AUDIO) {
                                        val audioPath = message.attachmentUrl
                                        if (!audioPath.isNullOrBlank() && File(audioPath).exists()) {
                                            if (voicePlayer.isPlaying(audioPath)) {
                                                voicePlayer.stop()
                                                currentlyPlayingAudioId = null
                                            } else {
                                                currentlyPlayingAudioId = message.messageId
                                                voicePlayer.play(audioPath) {
                                                    currentlyPlayingAudioId = null
                                                }
                                            }
                                        } else {
                                            currentlyPlayingAudioId = if (isAudioPlaying) null else message.messageId
                                        }
                                    }
                                },
                                onAudioPlayToggle = {
                                    val audioPath = message.attachmentUrl
                                    if (!audioPath.isNullOrBlank() && File(audioPath).exists()) {
                                        if (voicePlayer.isPlaying(audioPath)) {
                                            voicePlayer.stop()
                                            currentlyPlayingAudioId = null
                                        } else {
                                            currentlyPlayingAudioId = message.messageId
                                            voicePlayer.play(audioPath) {
                                                currentlyPlayingAudioId = null
                                            }
                                        }
                                    } else {
                                        currentlyPlayingAudioId = if (isAudioPlaying) null else message.messageId
                                    }
                                }
                            )
                        }

                        // Live typing indicator if active
                        if (isPartnerTyping) {
                            item {
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .background(BgCanvas, CircleShape)
                                            .border(2.dp, InkBlack, CircleShape)
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        TypingBouncingDots()
                                        Text(
                                            text = "${partnerUser.displayName} sedang mengetik...",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = InkBlack
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reply Preview Banner
            AnimatedVisibility(visible = replyingToMessage != null) {
                replyingToMessage?.let { reply ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceContainerHigh)
                            .border(width = 1.dp, color = InkBlack)
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Membalas pesan:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextSecondary
                            )
                            Text(
                                text = reply.plaintext,
                                fontSize = 12.sp,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel reply",
                            tint = InkBlack,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable { replyingToMessage = null }
                        )
                    }
                }
            }

            // Floating Bottom Input Dock matching design
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgCanvas)
                    .border(width = 2.dp, color = InkBlack)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    if (isRecordingAudio) {
                        // Interactive Voice Recording Bar
                        val minutes = recordingSeconds / 60
                        val seconds = recordingSeconds % 60
                        val durationFormatted = String.format("%02d:%02d", minutes, seconds)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Cancel / Trash Recording
                            NeubrutalistIconButton(
                                onClick = {
                                    voiceRecorder.cancelRecording()
                                    isRecordingAudio = false
                                    recordingSeconds = 0
                                },
                                size = 42.dp,
                                backgroundColor = AccentCoral,
                                borderWidth = 2.dp,
                                shadowOffset = 2.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Batal Rekam",
                                    tint = InkBlack,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Pulsing Indicator & Waveform
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(AccentCoral, CircleShape)
                                        .border(1.dp, InkBlack, CircleShape)
                                )
                                Text(
                                    text = "Merekam: $durationFormatted",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                                ) {
                                    val waveHeights = listOf(8, 14, 20, 12, 18, 22, 16, 10, 14)
                                    waveHeights.forEach { h ->
                                        Box(
                                            modifier = Modifier
                                                .width(2.5.dp)
                                                .height(h.dp)
                                                .background(InkBlack, CircleShape)
                                        )
                                    }
                                }
                            }

                            // Send Voice Note Button
                            NeubrutalistIconButton(
                                onClick = {
                                    val dur = durationFormatted
                                    isRecordingAudio = false
                                    recordingSeconds = 0
                                    val audioFile = voiceRecorder.stopRecording()

                                    scope.launch {
                                        chatRepository.sendMessage(
                                            conversationId = conversationId,
                                            senderId = currentUser.userId,
                                            plaintext = "Voice Note ($dur) 🎙️",
                                            messageType = MessageType.AUDIO,
                                            attachmentUrl = audioFile?.absolutePath,
                                            audioDuration = dur
                                        )
                                        Toast.makeText(context, "Voice note terkirim!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                size = 42.dp,
                                backgroundColor = AccentEmerald,
                                borderWidth = 2.dp,
                                shadowOffset = 2.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Kirim Voice Note",
                                    tint = InkBlack,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    } else {
                        // Standard Input Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Attachment (+) Button
                            NeubrutalistIconButton(
                                onClick = {
                                    showAttachmentTray = true
                                    showEmojiPicker = false
                                },
                                size = 42.dp,
                                backgroundColor = AccentYellow,
                                borderWidth = 2.dp,
                                shadowOffset = 2.dp
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Attachment",
                                    tint = InkBlack,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            // Message TextField with Mood / Emoji Icon
                            Box(modifier = Modifier.weight(1f)) {
                                NeubrutalistTextField(
                                    value = textInput,
                                    onValueChange = { textInput = it },
                                    placeholder = "Ketik pesan...",
                                    shadowOffset = 2.dp,
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Mood,
                                            contentDescription = "Emoji keyboard",
                                            tint = if (showEmojiPicker) PrimaryPink else TextSecondary,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clickable {
                                                    showEmojiPicker = !showEmojiPicker
                                                }
                                        )
                                    }
                                )
                            }

                            if (textInput.isBlank()) {
                                // Mic Button (Starts Voice Note Recording)
                                NeubrutalistIconButton(
                                    onClick = {
                                        val hasMicPermission = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasMicPermission) {
                                            val res = voiceRecorder.startRecording()
                                            if (res.isSuccess) {
                                                isRecordingAudio = true
                                                showEmojiPicker = false
                                            } else {
                                                Toast.makeText(context, "Gagal memulai perekam audio", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    size = 42.dp,
                                    backgroundColor = AccentCoral,
                                    borderWidth = 2.dp,
                                    shadowOffset = 2.dp
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = "Rekam Suara",
                                        tint = InkBlack,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            } else {
                                // Send Text Button
                                NeubrutalistIconButton(
                                    onClick = {
                                        val textToSend = textInput.trim()
                                        val replySnippet = replyingToMessage?.plaintext
                                        textInput = ""
                                        replyingToMessage = null
                                        showEmojiPicker = false

                                        scope.launch {
                                            chatRepository.sendMessage(
                                                conversationId = conversationId,
                                                senderId = currentUser.userId,
                                                plaintext = textToSend,
                                                replySnippet = replySnippet
                                            )
                                        }
                                    },
                                    size = 42.dp,
                                    backgroundColor = PrimaryPink,
                                    borderWidth = 2.dp,
                                    shadowOffset = 2.dp
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowUpward,
                                        contentDescription = "Send",
                                        tint = InkBlack,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Emoji Picker View Drawer
                AnimatedVisibility(visible = showEmojiPicker) {
                    EmojiPickerView(
                        onEmojiSelected = { emoji ->
                            textInput += emoji
                        },
                        onBackspace = {
                            if (textInput.isNotEmpty()) {
                                textInput = textInput.dropLast(1)
                            }
                        },
                        onClose = {
                            showEmojiPicker = false
                        }
                    )
                }
            }
        }

        // Long Press Actions Modal / Dialog
        if (showActionMenu && selectedMessageForAction != null) {
            val msg = selectedMessageForAction!!
            val isMyMessage = msg.senderId != partnerUser.userId

            NeubrutalistDialog(
                onDismissRequest = {
                    showActionMenu = false
                    selectedMessageForAction = null
                },
                title = "Aksi Pesan",
                message = "\"${msg.plaintext.take(30)}${if (msg.plaintext.length > 30) "..." else ""}\"",
                confirmButtonText = "Tutup",
                onConfirm = {
                    showActionMenu = false
                    selectedMessageForAction = null
                }
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Balas
                    ActionRowItem(
                        icon = Icons.Default.Reply,
                        label = "Balas",
                        onClick = {
                            replyingToMessage = msg
                            showActionMenu = false
                        }
                    )

                    // Salin
                    ActionRowItem(
                        icon = Icons.Default.ContentCopy,
                        label = "Salin Teks",
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("DuoChat Message", msg.plaintext))
                            Toast.makeText(context, "Pesan disalin! 📋", Toast.LENGTH_SHORT).show()
                            showActionMenu = false
                        }
                    )

                    // Edit (Only available if own message)
                    if (isMyMessage) {
                        ActionRowItem(
                            icon = Icons.Default.Edit,
                            label = "Edit Pesan",
                            onClick = {
                                editTextValue = msg.plaintext
                                showEditDialog = true
                                showActionMenu = false
                            }
                        )
                    }

                    // Hapus
                    ActionRowItem(
                        icon = Icons.Default.Delete,
                        label = "Hapus Pesan",
                        iconTint = AccentCoral,
                        onClick = {
                            scope.launch {
                                chatRepository.deleteMessage(msg.messageId)
                                Toast.makeText(context, "Pesan dihapus", Toast.LENGTH_SHORT).show()
                            }
                            showActionMenu = false
                        }
                    )

                    // Info
                    ActionRowItem(
                        icon = Icons.Default.Info,
                        label = "Info Enkripsi Pesan",
                        onClick = {
                            showInfoDialog = true
                            showActionMenu = false
                        }
                    )
                }
            }
        }

        // Edit Dialog
        if (showEditDialog && selectedMessageForAction != null) {
            val msg = selectedMessageForAction!!
            NeubrutalistDialog(
                onDismissRequest = { showEditDialog = false },
                title = "Edit Pesan",
                message = "Perbarui isi pesan untuk kalian berdua:",
                confirmButtonText = "Simpan",
                dismissButtonText = "Batal",
                onConfirm = {
                    scope.launch {
                        chatRepository.editMessage(msg.messageId, editTextValue)
                        Toast.makeText(context, "Pesan berhasil diedit ✨", Toast.LENGTH_SHORT).show()
                    }
                    showEditDialog = false
                    selectedMessageForAction = null
                }
            ) {
                NeubrutalistTextField(
                    value = editTextValue,
                    onValueChange = { editTextValue = it },
                    placeholder = "Teks pesan...",
                    singleLine = false
                )
            }
        }

        // Info Dialog
        if (showInfoDialog && selectedMessageForAction != null) {
            val msg = selectedMessageForAction!!
            NeubrutalistDialog(
                onDismissRequest = { showInfoDialog = false },
                title = "Info Kriptografi Pesan",
                message = "Enkripsi: AES-256-GCM\nCiphertext: ${msg.ciphertext.take(24)}...\nStatus: ${msg.status.name}\nWaktu: ${java.text.SimpleDateFormat("HH:mm:ss dd/MM/yyyy", java.util.Locale.getDefault()).format(msg.createdAt)}",
                confirmButtonText = "Mengerti",
                onConfirm = { showInfoDialog = false }
            )
        }

        // Attachment Tray Bottom Sheet
        AttachmentTrayBottomSheet(
            visible = showAttachmentTray,
            onDismissRequest = { showAttachmentTray = false },
            onSelectPhoto = {
                photoPickerLauncher.launch("image/*")
            },
            onSelectVoice = {
                val hasMicPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasMicPermission) {
                    val res = voiceRecorder.startRecording()
                    if (res.isSuccess) {
                        isRecordingAudio = true
                        showEmojiPicker = false
                    } else {
                        Toast.makeText(context, "Gagal memulai perekam audio", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            },
            onSelectCanvas = {
                scope.launch {
                    chatRepository.sendMessage(
                        conversationId = conversationId,
                        senderId = currentUser.userId,
                        plaintext = "Coretan Sketsa 🎨",
                        messageType = MessageType.TEXT
                    )
                }
            },
            onSelectVaultFile = {
                docPickerLauncher.launch("*/*")
            },
            onSelectMood = {
                showEmojiPicker = true
            },
            onSelectLocation = {
                scope.launch {
                    chatRepository.sendMessage(
                        conversationId = conversationId,
                        senderId = currentUser.userId,
                        plaintext = "Lokasi terkini 📍",
                        messageType = MessageType.LOCATION
                    )
                }
            }
        )
    }
}

@Composable
private fun ActionRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    iconTint: Color = InkBlack,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceContainerLow, RoundedCornerShape(10.dp))
            .border(1.5.dp, InkBlack, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun TypingBouncingDots() {
    val transition = rememberInfiniteTransition(label = "typing")
    val dot1 by transition.animateFloat(
        initialValue = 0f, targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(400), repeatMode = RepeatMode.Reverse),
        label = "d1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0f, targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(400, delayMillis = 150), repeatMode = RepeatMode.Reverse),
        label = "d2"
    )
    val dot3 by transition.animateFloat(
        initialValue = 0f, targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(400, delayMillis = 300), repeatMode = RepeatMode.Reverse),
        label = "d3"
    )

    Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.offset(y = dot1.dp).size(5.dp).background(InkBlack, CircleShape))
        Box(modifier = Modifier.offset(y = dot2.dp).size(5.dp).background(InkBlack, CircleShape))
        Box(modifier = Modifier.offset(y = dot3.dp).size(5.dp).background(InkBlack, CircleShape))
    }
}
