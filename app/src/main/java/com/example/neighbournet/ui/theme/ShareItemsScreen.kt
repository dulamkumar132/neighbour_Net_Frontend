package com.example.neighbournet.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareItemsScreen(
    onBackClick: () -> Unit,
    onMessageClick: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Share Items", fontWeight = FontWeight.Bold) },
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
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                LibraryHeaderCard()
            }
            items(sharedItemsList) { item ->
                SharedItemCard(
                    item = item,
                    onMessageClick = { onMessageClick(item.ownerName) }
                )
            }
        }
    }
}

@Composable
fun LibraryHeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF00BFA5), Color(0xFF00E5FF))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Community Library",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Borrow and share items with neighbors",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun SharedItemCard(
    item: SharedItemUiModel,
    onMessageClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = item.iconBgColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        StatusBadge(item.isAvailable)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.ownerName,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "  •  ",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = item.location,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                if (item.isAvailable) {
                    Button(
                        onClick = { },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4))
                    ) {
                        Text("Borrow", fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    OutlinedButton(
                        onClick = { },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                    ) {
                        Text("Unavailable", fontWeight = FontWeight.SemiBold, color = Color(0xFF4285F4))
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                OutlinedButton(
                    onClick = onMessageClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                ) {
                    Text("Message", fontWeight = FontWeight.SemiBold, color = Color(0xFF4285F4))
                }
            }
        }
    }
}

@Composable
fun StatusBadge(isAvailable: Boolean) {
    Surface(
        color = if (isAvailable) Color(0xFFE8F5E9) else Color(0xFFF5F5F5),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = if (isAvailable) "Available" else "In Use",
            color = if (isAvailable) Color(0xFF43A047) else Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontWeight = FontWeight.Medium
        )
    }
}

data class SharedItemUiModel(
    val name: String,
    val ownerName: String,
    val location: String,
    val isAvailable: Boolean,
    val icon: ImageVector,
    val iconBgColor: Color
)

val sharedItemsList = listOf(
    SharedItemUiModel(
        name = "Power Drill Set",
        ownerName = "Amit Kumar",
        location = "B-105",
        isAvailable = true,
        icon = Icons.Default.FlashOn,
        iconBgColor = Color(0xFFFBC02D)
    ),
    SharedItemUiModel(
        name = "Children's Books",
        ownerName = "Priya Sharma",
        location = "A-401",
        isAvailable = true,
        icon = Icons.Default.Book,
        iconBgColor = Color(0xFFE91E63)
    ),
    SharedItemUiModel(
        name = "Bicycle Pump",
        ownerName = "Rahul Gupta",
        location = "A-402",
        isAvailable = false,
        icon = Icons.Default.DirectionsBike,
        iconBgColor = Color(0xFF4285F4)
    ),
    SharedItemUiModel(
        name = "Garden Tools",
        ownerName = "Neha Patel",
        location = "A-302",
        isAvailable = true,
        icon = Icons.Default.Build,
        iconBgColor = Color(0xFF43A047)
    )
)
