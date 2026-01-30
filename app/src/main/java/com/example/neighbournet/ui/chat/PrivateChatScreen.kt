package com.example.neighbournet.ui.chat

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.network.GetChatHistoryRequest
import com.example.neighbournet.network.RetrofitClient
import com.example.neighbournet.network.SendMessageRequest
import kotlinx.coroutines.launch
import java.util.UUID

// Holds the UI state for a message
data class UiMessage(
    val id: String = UUID.randomUUID().toString(), // Unique ID for each message
    val senderId: Int,
    val text: String,
    val timestamp: String,
    var isSent: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateChatScreen(
    senderId: Int,
    receiverId: Int,
    userName: String = "Neha Patel",
    onBackClick: () -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf<List<UiMessage>>(emptyList()) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    // Fetch chat history
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.getChatHistory(
                    GetChatHistoryRequest(senderId, receiverId)
                )
                if (response.isSuccessful) {
                    messages = response.body()?.messages?.map {
                        UiMessage(senderId = it.senderId, text = it.message, timestamp = it.createdAt, isSent = true)
                    } ?: emptyList()
                    
                    if (messages.isNotEmpty()) {
                        listState.scrollToItem(messages.size - 1)
                    }
                } else {
                    Toast.makeText(context, "Failed to load chat history", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "An error occurred: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun sendMessage() {
        if (messageText.isBlank()) return

        val sentMessage = messageText
        val newMessage = UiMessage(
            senderId = senderId,
            text = sentMessage,
            timestamp = "Sending...",
            isSent = false
        )
        messages = messages + newMessage
        messageText = ""

        coroutineScope.launch {
            listState.animateScrollToItem(messages.size - 1)
            try {
                val response = RetrofitClient.instance.sendMessage(
                    SendMessageRequest(senderId, receiverId, sentMessage)
                )

                if (response.isSuccessful && response.body()?.status == "sent") {
                    // Find the message by its unique ID and update its status
                    val messageIndex = messages.indexOfFirst { it.id == newMessage.id }
                    if (messageIndex != -1) {
                        val updatedMessages = messages.toMutableList()
                        updatedMessages[messageIndex] = updatedMessages[messageIndex].copy(isSent = true, timestamp = "Just now") // You can format the time properly
                        messages = updatedMessages
                    }
                } else {
                     val messageIndex = messages.indexOfFirst { it.id == newMessage.id }
                    if (messageIndex != -1) {
                        val updatedMessages = messages.toMutableList()
                        updatedMessages[messageIndex] = updatedMessages[messageIndex].copy(timestamp = "Failed")
                        messages = updatedMessages
                    }
                    Toast.makeText(context, "Failed to send message", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                val messageIndex = messages.indexOfFirst { it.id == newMessage.id }
                if (messageIndex != -1) {
                    val updatedMessages = messages.toMutableList()
                    updatedMessages[messageIndex] = updatedMessages[messageIndex].copy(timestamp = "Failed")
                    messages = updatedMessages
                }
                Toast.makeText(context, "An error occurred: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(userName, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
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
            PrivateChatInputBar(
                messageText = messageText,
                onMessageChange = { messageText = it },
                onSendClick = { sendMessage() }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(messages) { message ->
                PrivateChatBubble(message, myId = senderId)
            }
        }
    }
}

@Composable
fun PrivateChatBubble(message: UiMessage, myId: Int) {
    val isMe = message.senderId == myId
    val alignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart
    val bgColor = if (isMe) Color(0xFF4285F4) else Color.White
    val textColor = if (isMe) Color.White else Color.Black
    val timeColor = if (isMe) Color.White.copy(alpha = 0.7f) else Color.Gray
    val shape = if (isMe) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 4.dp, bottomEnd = 16.dp)
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Card(
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = bgColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp)) {
                Text(text = message.text, color = textColor, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = message.timestamp,
                        color = timeColor,
                        fontSize = 10.sp
                    )
                    if (isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (message.isSent) Icons.Default.Check else Icons.Default.Schedule,
                            contentDescription = if (message.isSent) "Sent" else "Sending",
                            tint = timeColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivateChatInputBar(
    messageText: String,
    onMessageChange: (String) -> Unit,
    onSendClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .imePadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = messageText,
            onValueChange = onMessageChange,
            placeholder = { Text("Type a message...", color = Color.Gray) },
            modifier = Modifier
                .weight(1f)
                .height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Black,
                unfocusedContainerColor = Color.Black,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onSendClick,
            modifier = Modifier
                .size(50.dp)
                .background(Color(0xFF4285F4), CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
        }
    }
}
