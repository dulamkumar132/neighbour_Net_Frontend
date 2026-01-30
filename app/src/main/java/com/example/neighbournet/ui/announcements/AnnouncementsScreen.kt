package com.example.neighbournet.ui.announcements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.ui.common.DashboardBottomBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnnouncementsScreen(
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onChatClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Announcements", fontWeight = FontWeight.Bold) },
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
            DashboardBottomBar(
                onHomeClick = onHomeClick,
                onChatClick = onChatClick,
                onAlertsClick = { /* Already here */ },
                onProfileClick = onProfileClick,
                selectedItem = "Alerts"
            )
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
            items(announcementList) { announcement ->
                AnnouncementCard(announcement)
            }
        }
    }
}

@Composable
fun AnnouncementCard(announcement: AnnouncementUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .height(IntrinsicSize.Min)
                .fillMaxWidth()
        ) {
            // Left accent border
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(6.dp)
                    .background(announcement.accentColor)
            )

            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .weight(1f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = announcement.accentColor.copy(alpha = 0.8f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = announcement.icon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = announcement.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = announcement.description,
                    color = Color.Gray,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = announcement.sender,
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = announcement.time,
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

data class AnnouncementUiModel(
    val title: String,
    val description: String,
    val sender: String,
    val time: String,
    val icon: ImageVector,
    val accentColor: Color
)

val announcementList = listOf(
    AnnouncementUiModel(
        title = "Society Meeting - Tomorrow 6 PM",
        description = "Agenda: Security upgrades, parking allocation, and festival celebrations planning.",
        sender = "RWA Admin",
        time = "2 hours ago",
        icon = Icons.Default.EventAvailable,
        accentColor = Color(0xFFA18CFF)
    ),
    AnnouncementUiModel(
        title = "Water Supply Maintenance",
        description = "Water supply will be interrupted on Sunday, 8 AM - 12 PM for tank cleaning.",
        sender = "Maintenance Team",
        time = "1 day ago",
        icon = Icons.Default.Campaign,
        accentColor = Color(0xFFFF8A65)
    ),
    AnnouncementUiModel(
        title = "Diwali Celebration Planning",
        description = "Join us for Diwali celebration planning meeting. All residents welcome!",
        sender = "Cultural Committee",
        time = "2 days ago",
        icon = Icons.Default.Groups,
        accentColor = Color(0xFFEC407A)
    )
)
