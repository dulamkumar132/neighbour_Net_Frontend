package com.example.neighbournet.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    onBackClick: () -> Unit,
    onChatItemClick: () -> Unit
) {
    var searchText by remember { mutableStateOf("chats") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search", fontWeight = FontWeight.Bold) },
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
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp)
        ) {
            // Search Bar
            item {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        IconButton(onClick = { searchText = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        unfocusedBorderColor = Color.LightGray
                    )
                )
            }

            // Residents Section
            item { SectionHeader("Residents") }
            item {
                SearchItemCard(
                    title = "Priya Sharma",
                    subtitle = "A-401",
                    iconType = "initials",
                    initials = "PS",
                    iconBgColor = Color(0xFF4285F4),
                    onClick = {}
                )
            }
            item {
                SearchItemCard(
                    title = "Amit Kumar",
                    subtitle = "B-105",
                    iconType = "initials",
                    initials = "AK",
                    iconBgColor = Color(0xFF4285F4),
                    onClick = {}
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            // Chats Section
            item { SectionHeader("Chats") }
            item {
                SearchItemCard(
                    title = "Tower A Residents",
                    subtitle = "Meeting tomorrow...",
                    iconType = "icon",
                    icon = Icons.Default.ChatBubble,
                    iconBgColor = Color(0xFFA18CFF),
                    badgeCount = "45",
                    onClick = onChatItemClick
                )
            }
            item {
                SearchItemCard(
                    title = "Maintenance Team",
                    subtitle = "Water supply update",
                    iconType = "icon",
                    icon = Icons.Default.ChatBubble,
                    iconBgColor = Color(0xFFA18CFF),
                    badgeCount = "8",
                    onClick = onChatItemClick
                )
            }

            item { Spacer(modifier = Modifier.height(24.dp)) }

            // Announcements Section
            item { SectionHeader("Announcements") }
            item {
                SearchItemCard(
                    title = "Society Meeting",
                    subtitle = "Tomorrow 6 PM",
                    iconType = "icon",
                    icon = Icons.Default.Campaign,
                    iconBgColor = Color(0xFFFF8A65),
                    onClick = {}
                )
            }
            item {
                SearchItemCard(
                    title = "Diwali Celebration",
                    subtitle = "Next Week",
                    iconType = "icon",
                    icon = Icons.Default.Campaign,
                    iconBgColor = Color(0xFFFF8A65),
                    onClick = {}
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        color = Color.Gray,
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun SearchItemCard(
    title: String,
    subtitle: String,
    iconType: String, // "initials" or "icon"
    initials: String = "",
    icon: ImageVector? = null,
    iconBgColor: Color,
    badgeCount: String = "",
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconBgColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (iconType == "initials") {
                        Text(text = initials, color = Color.White, fontWeight = FontWeight.Bold)
                    } else if (icon != null) {
                        Icon(imageVector = icon, contentDescription = null, tint = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = subtitle, color = Color.Gray, fontSize = 14.sp)
            }

            if (badgeCount.isNotEmpty()) {
                Text(text = badgeCount, color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}
