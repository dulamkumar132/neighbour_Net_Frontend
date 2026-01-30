package com.example.neighbournet.ui.amenities

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pool
import androidx.compose.material.icons.filled.Villa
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
fun BookAmenitiesScreen(
    onBackClick: () -> Unit,
    onBookClick: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Amenities", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(amenitiesList) { amenity ->
                AmenityCard(amenity = amenity, onBookClick = { onBookClick(amenity.name) })
            }
        }
    }
}

@Composable
fun AmenityCard(amenity: Amenity, onBookClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)) {
                Icon(
                    imageVector = amenity.icon,
                    contentDescription = amenity.name,
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    tint = amenity.color
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = amenity.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = amenity.timing, color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Capacity: ${amenity.capacity}", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onBookClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                    Spacer(modifier = Modifier.width(ButtonDefaults.IconSpacing))
                    Text("Book Now")
                }
            }
        }
    }
}

data class Amenity(
    val name: String,
    val timing: String,
    val capacity: Int,
    val icon: ImageVector,
    val color: Color
)

// Corrected the amenity names to match the likely DB enum values
val amenitiesList = listOf(
    Amenity("Clubhouse", "9:00 AM - 10:00 PM", 100, Icons.Default.Villa, Color(0xFF7B61FF)),
    Amenity("Pool", "6:00 AM - 8:00 PM", 50, Icons.Default.Pool, Color(0xFF4285F4)),
    Amenity("Gym", "5:00 AM - 11:00 PM", 25, Icons.Default.FitnessCenter, Color(0xFF00C853))
)
