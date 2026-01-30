package com.example.neighbournet.ui.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.network.EventDetails
import com.example.neighbournet.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    eventId: Int,
    onBackClick: () -> Unit
) {
    var event by remember { mutableStateOf<EventDetails?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(eventId) {
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.getEventDetails(eventId)
                if (response.isSuccessful && response.body()?.status == "success") {
                    event = response.body()?.event
                } else {
                    errorMessage = "Failed to load event details: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "An error occurred: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event Details", fontWeight = FontWeight.Bold) },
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
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else if (event != null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FA)),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item { EventHeader(event!!) }
                    item { EventInfoCard(event!!) }
                    item { AboutEventCard(event!!) }
                    item { AttendeesCard() }
                    item { ActionButtons() }
                }
            } else {
                Text("Event not found.", modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
fun EventHeader(event: EventDetails) {
    val gradient = Brush.horizontalGradient(colors = listOf(Color(0xFFFFA726), Color(0xFFEC407A)))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(vertical = 32.dp, horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text(event.title, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = Color.White)
            }
        }
    }
}

@Composable
fun EventInfoCard(event: EventDetails) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            DetailRow(icon = Icons.Default.CalendarToday, title = "Date", content = event.eventDate)
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            DetailRow(icon = Icons.Default.Schedule, title = "Time", content = "${event.startTime ?: "N/A"} - ${event.endTime ?: "N/A"}")
            Divider(modifier = Modifier.padding(vertical = 8.dp))
            event.location?.let {
                DetailRow(icon = Icons.Default.LocationOn, title = "Location", content = it)
                Divider(modifier = Modifier.padding(vertical = 8.dp))
            }
            event.organizedBy?.let {
                DetailRow(icon = Icons.Default.Person, title = "Organized by", content = it)
            }
        }
    }
}

@Composable
fun DetailRow(icon: ImageVector, title: String, content: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFF0F0F0)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = Color.Gray)
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontSize = 12.sp, color = Color.Gray)
            Text(content, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}

@Composable
fun AboutEventCard(event: EventDetails) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("About Event", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(event.description ?: "No description available.", color = Color.Gray, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth().background(Color(0xFFF0F8FF), RoundedCornerShape(8.dp)).padding(12.dp)){
                Text("Note: Please bring your own diyas and rangoli materials for the decoration competition.", fontSize = 12.sp, color = Color(0xFF0D47A1))
            }
        }
    }
}

@Composable
fun AttendeesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Attendees (45)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row {
                    listOf("PS", "AK", "NP", "RG").forEach {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.Gray), contentAlignment = Alignment.Center){
                            Text(it, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.LightGray), contentAlignment = Alignment.Center){
                        Text("+41", fontSize = 12.sp)
                    }
                }
            }
            TextButton(onClick = { }) {
                Text("View All")
            }
        }
    }
}

@Composable
fun ActionButtons() {
    Row(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { }, modifier = Modifier.weight(1f)) {
            Text("Maybe")
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(onClick = { }, modifier = Modifier.weight(1f)) {
            Text("RSVP Yes")
        }
    }
}
