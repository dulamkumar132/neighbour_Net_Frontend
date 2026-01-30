package com.example.neighbournet.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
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

@Composable
fun DashboardScreen(
    userName: String = "Rahul",
    onProfileClick: () -> Unit,
    onSkillSwapClick: () -> Unit,
    onChatClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAlertsClick: () -> Unit,
    onShareItemsClick: () -> Unit,
    onRequestHelpClick: () -> Unit,
    onEventsClick: () -> Unit,
    onAmenitiesClick: () -> Unit,
    onComplaintsClick: () -> Unit,
    onPollsClick: () -> Unit,
    onSosClick: () -> Unit
) {
    Scaffold(
        bottomBar = {
            DashboardBottomBar(
                onHomeClick = { /* Already on Home */ },
                onChatClick = onChatClick,
                onAlertsClick = onAlertsClick,
                onProfileClick = onProfileClick,
                selectedItem = "Home"
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Header Section
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0xFF1976D2),
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Welcome, $userName",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tower A, Flat 402",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp
                        )
                    }
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.2f),
                        onClick = onSearchClick
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Grid Section
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(dashboardItems) { item ->
                    DashboardCard(
                        item = item,
                        onClick = {
                            when (item.title) {
                                "SkillSwap" -> onSkillSwapClick()
                                "Chats" -> onChatClick()
                                "Announcements" -> onAlertsClick()
                                "Share Items" -> onShareItemsClick()
                                "Request Help" -> onRequestHelpClick()
                                "Events" -> onEventsClick()
                                "Amenities" -> onAmenitiesClick()
                                "Complaints" -> onComplaintsClick()
                                "Polls" -> onPollsClick()
                                "SOS" -> onSosClick()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardCard(
    item: DashboardItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = item.color
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = item.title,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = item.subtitle,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

data class DashboardItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color
)

val dashboardItems = listOf(
    DashboardItem("Chats", "3 new", Icons.AutoMirrored.Filled.Chat, Color(0xFF4285F4)),
    DashboardItem("Complaints", "2 active", Icons.Default.Report, Color(0xFFFF8A65)),
    DashboardItem("Announcements", "1 new", Icons.Default.Campaign, Color(0xFF9C27B0)),
    DashboardItem("Polls", "Active", Icons.Default.Poll, Color(0xFF4CAF50)),
    DashboardItem("SOS", "Emergency", Icons.Default.Warning, Color(0xFFE53935)),
    DashboardItem("SkillSwap", "12 skills", Icons.Default.Build, Color(0xFF7B61FF)),
    DashboardItem("Share Items", "8 items", Icons.Default.Share, Color(0xFF00BFA5)),
    // FIXED: Changed AutoMirrored.Filled.Help to Icons.Default.Help
    DashboardItem("Request Help", "3 requests", Icons.Default.Help, Color(0xFFF06292)),
    DashboardItem("Events", "4 upcoming", Icons.Default.Event, Color(0xFF7986CB)),
    DashboardItem("Amenities", "Book now", Icons.Default.Pool, Color(0xFFFF8A65))
)
