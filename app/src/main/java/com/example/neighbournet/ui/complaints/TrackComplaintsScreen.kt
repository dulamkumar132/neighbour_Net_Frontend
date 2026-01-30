package com.example.neighbournet.ui.complaints

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackComplaintsScreen(
    onBackClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onComplaintClick: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Track Complaints", fontWeight = FontWeight.Bold) },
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
                onClick = onRegisterClick,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Register Complaint")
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
            items(dummyComplaints) { complaint ->
                ComplaintCard(complaint, onClick = { onComplaintClick(complaint.id) })
            }
        }
    }
}

@Composable
fun ComplaintCard(complaint: Complaint, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "#${complaint.id}", color = Color.Gray, fontSize = 12.sp)
                StatusBadge(status = complaint.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = complaint.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(text = complaint.category, color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(12.dp))
            ComplaintTimeline(status = complaint.status)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Raised", fontSize = 10.sp, color = Color.Gray)
                Text("In Progress", fontSize = 10.sp, color = Color.Gray)
                Text("Resolved", fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun StatusBadge(status: ComplaintStatus) {
    val (text, color) = when (status) {
        ComplaintStatus.RAISED -> "Raised" to Color(0xFFFFB300)
        ComplaintStatus.IN_PROGRESS -> "In Progress" to Color(0xFF4285F4)
        ComplaintStatus.RESOLVED -> "Resolved" to Color(0xFF00C853)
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

@Composable
fun ComplaintTimeline(status: ComplaintStatus) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        TimelineNode(isActive = true, isFirst = true, icon = Icons.Default.Error)
        TimelineConnector(isActive = status != ComplaintStatus.RAISED)
        TimelineNode(isActive = status != ComplaintStatus.RAISED, icon = Icons.Default.Schedule)
        TimelineConnector(isActive = status == ComplaintStatus.RESOLVED)
        TimelineNode(isActive = status == ComplaintStatus.RESOLVED, isLast = true, icon = Icons.Default.CheckCircle)
    }
}

@Composable
fun RowScope.TimelineNode(isActive: Boolean, isFirst: Boolean = false, isLast: Boolean = false, icon: ImageVector) {
    val color = if (isActive) Color(0xFF4285F4) else Color.LightGray
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = color,
        modifier = Modifier
            .size(20.dp)
            .weight(0.1f)
    )
}

@Composable
fun RowScope.TimelineConnector(isActive: Boolean) {
    val color = if (isActive) Color(0xFF4285F4) else Color.LightGray
    Box(modifier = Modifier
        .weight(0.4f)
        .height(2.dp)
        .background(color)
    )
}

enum class ComplaintStatus { RAISED, IN_PROGRESS, RESOLVED }

data class Complaint(
    val id: String,
    val title: String,
    val category: String,
    val time: String,
    val status: ComplaintStatus
)

val dummyComplaints = listOf(
    Complaint("C2401", "Water leakage in corridor", "Plumbing", "2 days ago", ComplaintStatus.RESOLVED),
    Complaint("C2402", "Broken lift in Tower B", "Maintenance", "1 day ago", ComplaintStatus.IN_PROGRESS),
    Complaint("C2403", "Parking slot occupied", "Parking", "3 hours ago", ComplaintStatus.RAISED)
)
