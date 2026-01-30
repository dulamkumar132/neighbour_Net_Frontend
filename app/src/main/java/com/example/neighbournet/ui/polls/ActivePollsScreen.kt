package com.example.neighbournet.ui.polls

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.HowToVote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivePollsScreen(
    onBackClick: () -> Unit,
    onCreatePollClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community Polls", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreatePollClick) {
                Icon(Icons.Default.Add, contentDescription = "Create Poll")
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { PollsHeader() }
            items(dummyPolls) { poll ->
                PollCard(poll = poll)
            }
        }
    }
}

@Composable
fun PollsHeader() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF4CAF50), Color(0xFF81C784))
                    )
                )
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.HowToVote, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Community Voice", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                    Text("Make your opinion count!", fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
                }
            }
        }
    }
}

@Composable
fun PollCard(poll: Poll) {
    var selectedOption by remember { mutableStateOf<PollOption?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(poll.question, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                StatusBadge(status = poll.status)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("Created by ${poll.createdBy} • ${poll.timeLeft}", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(16.dp))

            poll.options.forEach {
                PollOptionRow(option = it, selected = selectedOption == it, onSelect = { selectedOption = it })
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { /* TODO: Submit Vote */ },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedOption != null && poll.status == PollStatus.ACTIVE
            ) {
                Text("Submit Vote")
            }
        }
    }
}

@Composable
fun PollOptionRow(option: PollOption, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .selectable(selected = selected, onClick = onSelect)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onSelect
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(option.text)
    }
}

@Composable
fun StatusBadge(status: PollStatus) {
    val (text, color) = when (status) {
        PollStatus.ACTIVE -> "Active" to Color(0xFF00C853)
        PollStatus.CLOSED -> "Closed" to Color.Gray
    }
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontWeight = FontWeight.Medium
        )
    }
}

enum class PollStatus { ACTIVE, CLOSED }
data class PollOption(val id: Int, val text: String)
data class Poll(
    val id: Int,
    val question: String,
    val options: List<PollOption>,
    val createdBy: String,
    val timeLeft: String,
    val status: PollStatus
)

val dummyPolls = listOf(
    Poll(1, "What should be the new color for the clubhouse exterior?", listOf(PollOption(1, "Modern Grey"), PollOption(2, "Classic Cream"), PollOption(3, "Earthy Brown")), "Rahul Gupta", "2 days left", PollStatus.ACTIVE),
    Poll(2, "Should we organize a community potluck next month?", listOf(PollOption(1, "Yes, definitely!"), PollOption(2, "No, maybe later.")), "Priya Sharma", "Closed", PollStatus.CLOSED)
)
