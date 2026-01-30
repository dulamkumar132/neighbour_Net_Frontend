package com.example.neighbournet.ui.events

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.network.Event
import com.example.neighbournet.network.RetrofitClient
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

// Helper function to get a color for the event card's side bar
fun getEventColor(eventTitle: String): Color {
    return when {
        eventTitle.contains("meeting", ignoreCase = true) -> Color(0xFF4285F4) // Blue
        eventTitle.contains("celebration", ignoreCase = true) || eventTitle.contains("diwali", ignoreCase = true) -> Color(0xFFF4B400) // Orange
        eventTitle.contains("yoga", ignoreCase = true) || eventTitle.contains("health", ignoreCase = true) -> Color(0xFF0F9D58) // Green
        eventTitle.contains("play", ignoreCase = true) || eventTitle.contains("kids", ignoreCase = true) -> Color(0xFFDB4437) // Red
        else -> Color.Gray
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsScreen(
    shouldRefresh: Boolean,
    onBackClick: () -> Unit,
    onCreateClick: () -> Unit,
    onEventClick: (Int) -> Unit,
    onRefreshed: () -> Unit
) {
    var events by remember { mutableStateOf<List<Event>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    fun fetchEvents() {
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.getEvents()
                if (response.isSuccessful) {
                    events = response.body()?.events ?: emptyList()
                } else {
                    errorMessage = "Failed to load events: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "An error occurred: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            fetchEvents()
            onRefreshed()
        }
    }

    LaunchedEffect(Unit) {
        fetchEvents()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Community Events", fontWeight = FontWeight.Bold) },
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
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateClick,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Event")
            }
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
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FA)),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        UpcomingEventsHeader()
                    }
                    if (events.isEmpty()) {
                        item {
                            Text(
                                text = "No upcoming events.",
                                modifier = Modifier.padding(top = 32.dp).fillMaxWidth(),
                            )
                        }
                    }
                    items(events) { event ->
                        EventCard(event = event, onClick = { onEventClick(event.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun UpcomingEventsHeader() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF8E44AD), Color(0xFFE91E63))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text("Upcoming Events", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Stay connected with your community", fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}

@Composable
fun EventCard(event: Event, onClick: () -> Unit) {
    val cardColor = getEventColor(event.title)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Side Color Bar
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(8.dp)
                    .background(cardColor)
            )
            
            Column(modifier = Modifier.padding(16.dp)) {
                Text(event.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                // Using placeholder for time and attendees for now
                EventInfoRow(icon = Icons.Default.CalendarToday, text = "${event.eventDate}  •  6:00 PM")
                Spacer(modifier = Modifier.height(8.dp))
                event.location?.let {
                    EventInfoRow(icon = Icons.Default.LocationOn, text = it)
                    Spacer(modifier = Modifier.height(8.dp))
                }
                EventInfoRow(icon = Icons.Default.Groups, text = "45 attending")
            }
        }
    }
}

@Composable
fun EventInfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 12.sp, color = Color.DarkGray)
    }
}
