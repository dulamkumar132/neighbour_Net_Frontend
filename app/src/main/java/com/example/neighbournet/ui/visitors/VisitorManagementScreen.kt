package com.example.neighbournet.ui.visitors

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.ui.skills.FilterChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitorManagementScreen(
    onBackClick: () -> Unit,
    onVisitorClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Visitor Management", fontWeight = FontWeight.Bold) },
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
                onClick = { },
                containerColor = Color(0xFF4285F4),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Visitor")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
        ) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    PreApproveHeaderCard()
                }
                item {
                    VisitorFilterRow()
                }
                items(visitorList) { visitor ->
                    VisitorCard(
                        visitor = visitor,
                        onClick = onVisitorClick
                    )
                }
            }
        }
    }
}

@Composable
fun PreApproveHeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF7B61FF), Color(0xFFA18CFF))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Pre-Approve Visitors",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Seamless entry for your guests",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun VisitorFilterRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterChip(selected = true, label = "All", onClick = {})
        FilterChip(selected = false, label = "Pending", onClick = {})
        FilterChip(selected = false, label = "Approved", onClick = {})
        FilterChip(selected = false, label = "Completed", onClick = {})
    }
}

@Composable
fun VisitorCard(
    visitor: VisitorUiModel,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = Color(0xFF4285F4)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = Color.White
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
                            text = visitor.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        VisitorStatusBadge(visitor.status)
                    }
                    Text(
                        text = visitor.type,
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = visitor.time,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Text(
                    text = visitor.flatNo,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun VisitorStatusBadge(status: String) {
    val (bgColor, textColor, icon) = when (status.lowercase()) {
        "approved" -> Triple(Color(0xFFE8F5E9), Color(0xFF43A047), Icons.Default.CheckCircle)
        "pending" -> Triple(Color(0xFFFFF3E0), Color(0xFFF57C00), Icons.Default.Schedule)
        else -> Triple(Color(0xFFF5F5F5), Color(0xFF757575), Icons.Default.CheckCircleOutline)
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = status,
                color = textColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

data class VisitorUiModel(
    val name: String,
    val type: String,
    val status: String,
    val time: String,
    val flatNo: String
)

val visitorList = listOf(
    VisitorUiModel("Rajesh Verma", "Delivery", "Approved", "2:30 PM Today", "A-402"),
    VisitorUiModel("Amit Singh", "Guest Visit", "Pending", "5:00 PM Today", "A-402"),
    VisitorUiModel("Cleaning Service", "Maintenance", "Completed", "Yesterday", "A-402")
)
