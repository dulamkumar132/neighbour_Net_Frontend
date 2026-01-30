package com.example.neighbournet.ui.items

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.network.RetrofitClient
import com.example.neighbournet.network.ShareItemRequest
import com.example.neighbournet.network.SharedItem
import kotlinx.coroutines.launch

// Helper function to get an icon and color based on the item name
fun getItemVisuals(itemName: String): Pair<ImageVector, Color> {
    return when {
        itemName.contains("drill", ignoreCase = true) -> Icons.Default.FlashOn to Color(0xFFFBC02D)
        itemName.contains("bat", ignoreCase = true) || itemName.contains("cricket", ignoreCase = true) -> Icons.Default.SportsCricket to Color(0xFF4CAF50)
        itemName.contains("book", ignoreCase = true) -> Icons.Default.Book to Color(0xFFE91E63)
        itemName.contains("bike", ignoreCase = true) || itemName.contains("bicycle", ignoreCase = true) -> Icons.Default.DirectionsBike to Color(0xFF4285F4)
        itemName.contains("tool", ignoreCase = true) -> Icons.Default.Build to Color(0xFF43A047)
        itemName.contains("ladder", ignoreCase = true) -> Icons.Default.Stairs to Color(0xFF795548)
        else -> Icons.Default.Category to Color.LightGray
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareItemsScreen(
    userId: Int,
    onBackClick: () -> Unit,
    onItemClick: (Int) -> Unit
) {
    var showShareDialog by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<SharedItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    fun fetchItems() {
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.getItems()
                if (response.isSuccessful) {
                    items = response.body()?.items ?: emptyList()
                } else {
                    errorMessage = "Failed to load items: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "An error occurred: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        fetchItems()
    }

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
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showShareDialog = true },
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Share an item")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else if (items.isEmpty()) {
                Text(
                    text = "No items have been shared yet. Be the first!",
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
                        LibraryHeaderCard()
                    }
                    items(items) { item ->
                        SharedItemCard(
                            item = item,
                            onItemClick = { onItemClick(item.id) }
                        )
                    }
                }
            }
        }

        if (showShareDialog) {
            ShareItemDialog(
                userId = userId,
                onDismiss = {
                    showShareDialog = false
                    fetchItems()
                }
            )
        }
    }
}

@Composable
fun SharedItemCard(
    item: SharedItem,
    onItemClick: () -> Unit
) {
    val (icon, iconBgColor) = getItemVisuals(item.name)

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onItemClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(12.dp),
                color = iconBgColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusBadge(item.isAvailable)
            }
        }
    }
}

@Composable
fun ShareItemDialog(
    userId: Int,
    onDismiss: () -> Unit
) {
    var itemName by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun shareItem() {
        if (itemName.isBlank()) {
            Toast.makeText(context, "Item name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }
        isLoading = true
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.shareItem(ShareItemRequest(userId, itemName))
                if (response.isSuccessful && response.body()?.status == "shared") {
                    Toast.makeText(context, "Item shared successfully", Toast.LENGTH_SHORT).show()
                    onDismiss()
                } else {
                    Toast.makeText(context, "Failed to share item", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "An error occurred: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Share an Item") },
        text = {
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Item Name") },
                placeholder = { Text("e.g., Ladder, Power Drill") },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            )
        },
        confirmButton = {
            Button(
                onClick = { shareItem() },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Share")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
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
                Text(text = "Community Library", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Borrow and share items with neighbors", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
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
