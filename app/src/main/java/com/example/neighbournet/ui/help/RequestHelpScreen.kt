package com.example.neighbournet.ui.help

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.network.CreateHelpRequest
import com.example.neighbournet.network.HelpRequest
import com.example.neighbournet.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestHelpScreen(
    userId: Int,
    onBackClick: () -> Unit,
    onDetailsClick: (Int) -> Unit,
    shouldRefresh: Boolean,
    onRefreshed: () -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var requests by remember { mutableStateOf<List<HelpRequest>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    fun fetchRequests() {
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.getHelpRequests()
                if (response.isSuccessful) {
                    requests = response.body()?.requests ?: emptyList()
                } else {
                    errorMessage = "Failed to load requests: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "An error occurred: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(shouldRefresh) {
        if (shouldRefresh) {
            fetchRequests()
            onRefreshed()
        }
    }

    LaunchedEffect(Unit) {
        fetchRequests()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help Requests", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Create Help Request")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                Text(errorMessage!!, color = Color.Red, modifier = Modifier.align(Alignment.Center))
            } else if (requests.isEmpty()) {
                Text("No open help requests.", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA)),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(requests) { request ->
                        HelpRequestCard(request = request, onDetailsClick = { onDetailsClick(request.id) })
                    }
                }
            }
        }

        if (showCreateDialog) {
            CreateHelpRequestDialog(
                userId = userId,
                onDismiss = {
                    showCreateDialog = false
                    fetchRequests() // Refresh list after creating
                }
            )
        }
    }
}

@Composable
fun HelpRequestCard(request: HelpRequest, onDetailsClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UrgencyIndicator(urgency = request.urgency)
                Spacer(modifier = Modifier.width(12.dp))
                Text(request.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Posted by ${request.userName}", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))
            Text(request.description, fontSize = 14.sp, maxLines = 3)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onDetailsClick, modifier = Modifier.fillMaxWidth()) {
                Text("View Details & Help")
            }
        }
    }
}

@Composable
fun UrgencyIndicator(urgency: String) {
    val (color, icon) = when (urgency.lowercase()) {
        "high" -> Color.Red to Icons.Default.Error
        "medium" -> Color(0xFFFFB300) to Icons.Default.Warning
        else -> Color.Gray to Icons.Default.Info
    }
    Box(modifier = Modifier.size(40.dp).background(color.copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = urgency, tint = color)
    }
}

@Composable
fun CreateHelpRequestDialog(userId: Int, onDismiss: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("medium") }
    var expanded by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    fun createRequest() {
        isLoading = true
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.createHelpRequest(
                    CreateHelpRequest(userId, title, description, urgency)
                )
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(context, "Request created!", Toast.LENGTH_SHORT).show()
                    onDismiss()
                } else {
                    Toast.makeText(context, response.body()?.message ?: "Failed to create request", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "An error occurred: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isLoading = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Help Request") },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    OutlinedTextField(
                        value = urgency.replaceFirstChar { it.uppercase() },
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("Urgency") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) }
                    )
                    Box(Modifier.matchParentSize().clickable { expanded = true })
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        listOf("low", "medium", "high").forEach {
                            DropdownMenuItem(text = { Text(it.replaceFirstChar { c -> c.uppercase() }) }, onClick = { 
                                urgency = it
                                expanded = false
                            })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { createRequest() }, enabled = !isLoading) {
                if (isLoading) CircularProgressIndicator(Modifier.size(24.dp)) else Text("Submit")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
