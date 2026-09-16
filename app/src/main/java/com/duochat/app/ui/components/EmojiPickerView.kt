package com.duochat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duochat.app.ui.theme.AccentCoral
import com.duochat.app.ui.theme.AccentYellow
import com.duochat.app.ui.theme.BgCanvas
import com.duochat.app.ui.theme.InkBlack
import com.duochat.app.ui.theme.PrimaryPink
import com.duochat.app.ui.theme.SurfaceCrisp
import com.duochat.app.ui.theme.TextPrimary
import com.duochat.app.ui.theme.TextSecondary

data class EmojiCategory(
    val title: String,
    val icon: String,
    val emojis: List<String>
)

@Composable
fun EmojiPickerView(
    onEmojiSelected: (String) -> Unit,
    onBackspace: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = remember {
        listOf(
            EmojiCategory(
                title = "Senyum",
                icon = "😀",
                emojis = listOf(
                    "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "🙃",
                    "😉", "😊", "😇", "🥰", "😍", "🤩", "😘", "😗", "😚", "😋",
                    "😛", "😜", "🤪", "😝", "🤑", "🤗", "🤭", "🤫", "🤔", "🤐",
                    "🤨", "😐", "😑", "😶", "😏", "😒", "🙄", "😬", "🤥", "😌",
                    "😔", "😪", "🤤", "😴", "😷", "🤒", "🤕", "🤢", "🤮", "🤧",
                    "🥵", "🥶", "🥴", "😵", "🤯", "🤠", "🥳", "🥺", "😭", "😤",
                    "😠", "😡", "🤬", "😱", "😨", "😰", "😥", "😓", "😳", "🥱"
                )
            ),
            EmojiCategory(
                title = "Cinta",
                icon = "❤️",
                emojis = listOf(
                    "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔",
                    "❣️", "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟", "💌",
                    "💋", "💍", "💎", "💐", "🌹", "🥀", "🌺", "🌸", "🌷", "✨",
                    "🔥", "⭐", "🌟", "💫", "💥", "💯", "😻", "😽", "🫂", "🕊️"
                )
            ),
            EmojiCategory(
                title = "Gestur",
                icon = "👍",
                emojis = listOf(
                    "👍", "👎", "👏", "🙌", "👐", "🤲", "🤝", "👊", "✊", "🤛",
                    "🤜", "🤞", "✌️", "🤟", "🤘", "👌", "🤌", "🤏", "👈", "👉",
                    "👆", "👇", "☝️", "✋", "🤚", "🖐️", "🖖", "👋", "🤙", "💪",
                    "🙏", "✍️", "💅", "🤳", "💃", "🕺", "🧑‍🤝‍🧑", "💑", "💏", "🎉"
                )
            ),
            EmojiCategory(
                title = "Hewan & Makan",
                icon = "🐱",
                emojis = listOf(
                    "🐱", "🐶", "🐰", "🐻", "🐼", "🐨", "🐯", "🦁", "🐮", "🐷",
                    "🐸", "🐵", "🐧", "🐥", "🦆", "🦄", "🐝", "🦋", "🌸", "🍀",
                    "🍕", "🍔", "🍟", "🌭", "🍿", "🧇", "🥞", "🍣", "🍦", "🍩",
                    "🍪", "🎂", "🍰", "🍫", "🍬", "🍭", "☕", "🧋", "🥤", "🍓"
                )
            )
        )
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val currentCategory = categories[selectedTabIndex]

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(SurfaceCrisp)
            .border(2.dp, InkBlack)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Category Bar with close and backspace
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BgCanvas)
                    .border(width = 1.dp, color = InkBlack)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category Tabs
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEachIndexed { index, cat ->
                        val isSelected = selectedTabIndex == index
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) PrimaryPink else SurfaceCrisp,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                                .clickable { selectedTabIndex = index }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${cat.icon} ${cat.title}",
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                                color = InkBlack
                            )
                        }
                    }
                }

                // Action keys (DEL & Close)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(AccentCoral, RoundedCornerShape(8.dp))
                            .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                            .clickable { onBackspace() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Backspace,
                            contentDescription = "Hapus",
                            tint = InkBlack,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(SurfaceCrisp, RoundedCornerShape(8.dp))
                            .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Emoji Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 42.dp),
                contentPadding = PaddingValues(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(currentCategory.emojis) { emoji ->
                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .size(40.dp)
                            .background(Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { onEmojiSelected(emoji) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emoji,
                            fontSize = 24.sp
                        )
                    }
                }
            }
        }
    }
}
