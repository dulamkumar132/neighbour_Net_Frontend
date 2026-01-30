package com.example.neighbournet.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.ui.common.DashboardBottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onAlertsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tower A Residents", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                }
            )
        },
        bottomBar = {
            Column {
                GroupChatInputBar(
                    messageText = messageText,
                    onMessageChange = { messageText = it },
                    onSendClick = { messageText = "" }
                )
                DashboardBottomBar(
                    onProfileClick = onProfileClick,
                    onChatClick = {}, // Already on Chat
                    onHomeClick = onHomeClick,
                    onAlertsClick = onAlertsClick,
                    selectedItem = "Chats"
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(groupMessages) { message ->
                GroupChatBubble(message)
            }
            item {
                Text(
                    text = "Priya is typing...",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 64.dp)
                )
            }
        }
    }
}

@Composable
fun GroupChatBubble(message: GroupChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!message.isMe) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = message.avatarColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = message.initials, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(horizontalAlignment = if (message.isMe) Alignment.End else Alignment.Start) {
            if (!message.isMe) {
                Text(
                    text = message.senderName,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                )
            }

            Card(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (message.isMe) 16.dp else 4.dp,
                    bottomEnd = if (message.isMe) 4.dp else 16.dp
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (message.isMe) Color(0xFF4285F4) else Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.widthIn(max = 260.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = message.text,
                        color = if (message.isMe) Color.White else Color.Black,
                        fontSize = 14.sp
                    )
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Text(
                    text = message.time,
                    color = Color.Gray,
                    fontSize = 10.sp
                )
                if (!message.reactions.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    message.reactions.forEach { reaction ->
                        Text(text = reaction, fontSize = 12.sp)
                    }
                }
            }
        }

        if (message.isMe) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = Color(0xFF4285F4)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "RG", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GroupChatInputBar(
    messageText: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { }) {
                Icon(Icons.Outlined.EmojiEmotions, contentDescription = "Emoji", tint = Color.Gray)
            }
            IconButton(onClick = { }) {
                Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = Color.Gray)
            }
            
            TextField(
                value = messageText,
                onValueChange = onMessageChange,
                placeholder = { Text("Type a message...", color = Color.Gray, fontSize = 14.sp) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFF1F3F4),
                    unfocusedContainerColor = Color(0xFFF1F3F4),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                )
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            IconButton(
                onClick = onSendClick,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF4285F4), CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

data class GroupChatMessage(
    val senderName: String,
    val initials: String,
    val text: String,
    val time: String,
    val isMe: Boolean,
    val avatarColor: Color,
    val reactions: List<String> = emptyList()
)

val groupMessages = listOf(
    GroupChatMessage(
        senderName = "Priya Sharma",
        initials = "PS",
        text = "Good morning everyone! Reminder about the society meeting tomorrow at 6 PM.",
        time = "10:30 AM",
        isMe = false,
        avatarColor = Color(0xFFA18CFF),
        reactions = listOf("👍", "✅")
    ),
    GroupChatMessage(
        senderName = "Amit Kumar",
        initials = "AK",
        text = "Thanks for the reminder!",
        time = "10:35 AM",
        isMe = false,
        avatarColor = Color(0xFFAB47BC)
    ),
    GroupChatMessage(
        senderName = "Rahul Gupta",
        initials = "RG",
        text = "Will be there. What's the agenda?",
        time = "10:40 AM",
        isMe = true,
        avatarColor = Color(0xFF4285F4)
    ),
    GroupChatMessage(
        senderName = "Priya Sharma",
        initials = "PS",
        text = "Security upgrades and parking allocation.",
        time = "10:42 AM",
        isMe = false,
        avatarColor = Color(0xFFA18CFF)
    )
)
