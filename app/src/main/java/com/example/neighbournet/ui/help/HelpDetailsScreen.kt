package com.example.neighbournet.ui.help

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.network.AcceptHelpRequest
import com.example.neighbournet.network.HelpRequest
import com.example.neighbournet.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpDetailsScreen(
    requestId: Int,
    userId: Int,
    onBackClick: () -> Unit
) {
    // In a real app, you'd fetch the specific request details here.
    // For now, we'll use dummy data as a placeholder.
    val request = HelpRequest(requestId, "Urgent: Need help with grocery shopping", "I am unable to leave my house and need someone to pick up some essential groceries.", "high", "Priya Sharma")

    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun acceptHelpRequest() {
        isLoading = true
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.acceptHelpRequest(AcceptHelpRequest(requestId, userId))
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(context, "Help request accepted!", Toast.LENGTH_LONG).show()
                    onBackClick() // Go back to the list
                } else {
                    Toast.makeText(context, response.body()?.message ?: "Failed to accept request", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "An error occurred: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Help Request Details") },
                navigationIcon = { IconButton(onClick = onBackClick) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                UrgencyIndicator(urgency = request.urgency)
                Spacer(modifier = Modifier.width(12.dp))
                Text(request.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Posted by ${request.userName}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            Divider(modifier = Modifier.padding(vertical = 16.dp))
            Text("Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(request.description, style = MaterialTheme.typography.bodyLarge, lineHeight = 24.sp)
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { acceptHelpRequest() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                enabled = !isLoading
            ) {
                if(isLoading) CircularProgressIndicator(color = Color.White) else Text("Accept Request", fontSize = 16.sp)
            }
        }
    }
}
