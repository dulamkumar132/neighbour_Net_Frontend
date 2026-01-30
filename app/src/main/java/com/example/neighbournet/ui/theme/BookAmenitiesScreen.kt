package com.example.neighbournet.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
fun BookAmenitiesScreen(
    onBackClick: () -> Unit,
    onViewMyBookingsClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Amenities", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onViewMyBookingsClick) {
                        Icon(Icons.Default.EventNote, contentDescription = "My Bookings")
                    }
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
                AmenitiesHeaderCard()
            }
            items(amenitiesList) { amenity ->
                AmenityCard(amenity)
            }
            item {
                BookingGuidelinesCard()
            }
        }
    }
}

@Composable
fun AmenitiesHeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF00B8D4), Color(0xFF2979FF))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Community Amenities",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Book facilities for your convenience",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun AmenityCard(amenity: AmenityUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = amenity.iconBgColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = amenity.icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = amenity.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "${amenity.slots} slots today",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Text(
                    text = amenity.price,
                    color = Color(0xFF4285F4),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Button(
                onClick = { },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) {
                Text("Book", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun BookingGuidelinesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Booking Guidelines",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color(0xFF1A1C1E)
            )
            Spacer(modifier = Modifier.height(16.dp))
            val guidelines = listOf(
                "Book up to 7 days in advance",
                "Maximum 2 hours per booking for gym/pool",
                "Cancellation allowed up to 24 hours before",
                "Late cancellations may incur charges"
            )
            guidelines.forEach { guideline ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(text = "•", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = guideline, fontSize = 14.sp, color = Color.DarkGray)
                }
            }
        }
    }
}

data class AmenityUiModel(
    val name: String,
    val slots: Int,
    val price: String,
    val icon: ImageVector,
    val iconBgColor: Color
)

val amenitiesList = listOf(
    AmenityUiModel("Gymnasium", 8, "Free", Icons.Default.FitnessCenter, Color(0xFFFF8A65)),
    AmenityUiModel("Swimming Pool", 5, "Free", Icons.Default.Waves, Color(0xFF4285F4)),
    AmenityUiModel("Clubhouse", 2, "₹500/hour", Icons.Default.Groups, Color(0xFFA18CFF)),
    AmenityUiModel("Party Hall", 1, "₹2000/day", Icons.Default.Celebration, Color(0xFFEC407A))
)
