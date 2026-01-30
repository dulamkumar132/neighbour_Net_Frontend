package com.example.neighbournet.ui.complaints

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComplaintDetailsScreen(
    complaintId: String,
    onBackClick: () -> Unit
) {
    // Dummy data for now
    val complaint = dummyComplaints.find { it.id == complaintId } ?: dummyComplaints.first()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Complaint Details", fontWeight = FontWeight.Bold) },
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
    ) {
        LazyColumn(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ComplaintDetailsCard(complaint)
            }
            item {
                UpdatesTimeline()
            }
            item {
                ActionButtons()
            }
        }
    }
}

@Composable
fun ComplaintDetailsCard(complaint: Complaint) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("#${complaint.id}", color = Color.Gray, fontSize = 14.sp)
                StatusBadge(status = complaint.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(complaint.title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))
            InfoRow(icon = Icons.Default.LocationOn, text = "Tower B, 4th Floor")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.CalendarToday, text = "Submitted 1 day ago")
            Spacer(modifier = Modifier.height(8.dp))
            InfoRow(icon = Icons.Default.AccountCircle, text = "Reported by Rahul Gupta (A-402)")
            Spacer(modifier = Modifier.height(16.dp))
            Text("Description", fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The lift in Tower B has been non-functional since yesterday evening. Residents are facing difficulty, especially elderly members. Urgent repair needed.",
                color = Color.Gray,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.LightGray)
                )
            }
        }
    }
}

@Composable
fun InfoRow(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text, fontSize = 14.sp, color = Color.Gray)
    }
}

@Composable
fun UpdatesTimeline() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Updates Timeline", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(modifier = Modifier.height(16.dp))
            TimelineItem(isFirst = true, status = "In Progress", time = "Today, 2:30 PM", description = "Maintenance team assigned. Work will begin tomorrow.", isActive = true)
            TimelineItem(status = "Acknowledged", time = "Yesterday, 10:15 AM", description = "Complaint received and under review.")
            TimelineItem(isLast = true, status = "Raised", time = "2 days ago, 4:20 PM", description = "Complaint submitted by resident.")
        }
    }
}

@Composable
fun TimelineItem(isFirst: Boolean = false, isLast: Boolean = false, status: String, time: String, description: String, isActive: Boolean = false) {
    Row {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier
                .width(1.dp)
                .height(8.dp)
                .background(if (isFirst) Color.Transparent else Color.LightGray))
            Box(modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(if (isActive) Color(0xFF4285F4) else Color.LightGray))
            Box(modifier = Modifier
                .width(1.dp)
                .weight(1f)
                .background(if (isLast) Color.Transparent else Color.LightGray))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(time, fontSize = 12.sp, color = Color.Gray)
            Text(status, fontWeight = FontWeight.Bold, color = if (isActive) Color(0xFF4285F4) else Color.Black)
            Text(description, fontSize = 14.sp, color = Color.Gray)
        }
    }
}

@Composable
fun ActionButtons() {
    Row(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { }, modifier = Modifier.weight(1f)) {
            Text("Contact Admin")
        }
        Spacer(modifier = Modifier.width(16.dp))
        Button(onClick = { }, modifier = Modifier.weight(1f)) {
            Text("Add Update")
        }
    }
}
