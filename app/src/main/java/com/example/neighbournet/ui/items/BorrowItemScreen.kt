package com.example.neighbournet.ui.items

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.neighbournet.network.BorrowRequest
import com.example.neighbournet.network.ItemDetails
import com.example.neighbournet.network.RetrofitClient
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BorrowItemScreen(
    itemId: Int,
    borrowerId: Int,
    onBackClick: () -> Unit
) {
    var itemDetails by remember { mutableStateOf<ItemDetails?>(null) }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) } // To show loading for both fetch and submit
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Fetch item details from the backend
    LaunchedEffect(itemId) {
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.getItemDetails(itemId)
                if (response.isSuccessful && response.body()?.status == "success") {
                    itemDetails = response.body()?.item
                } else {
                    errorMessage = "Failed to load item details: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "An error occurred: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun submitBorrowRequest() {
        if (message.isBlank()) {
            Toast.makeText(context, "Please enter a message", Toast.LENGTH_SHORT).show()
            return
        }

        isLoading = true
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.requestToBorrow(
                    BorrowRequest(itemId, borrowerId, message)
                )
                if (response.isSuccessful) {
                    val borrowResponse = response.body()
                    if (borrowResponse?.status == "success") {
                        Toast.makeText(context, "Request sent successfully", Toast.LENGTH_LONG).show()
                        onBackClick()
                    } else {
                        val error = borrowResponse?.message ?: "An unknown error occurred"
                        Toast.makeText(context, "Request failed: $error", Toast.LENGTH_LONG).show()
                    }
                } else {
                    val errorBody = response.errorBody()?.string() ?: "No response from server"
                    val error = "Request failed: ${response.code()}\n$errorBody"
                    Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                    Log.e("BorrowItemError", error)
                }
            } catch (e: Exception) {
                val error = "An error occurred: ${e.message}"
                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                Log.e("BorrowItemError", "Exception", e)
            } finally {
                isLoading = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Borrow Item", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (isLoading && itemDetails == null) { // Show loading indicator only on initial load
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = Color.Red,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else if (itemDetails != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F9FA))
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(120.dp),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFFFBC02D)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.FlashOn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = itemDetails!!.name,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E)
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "Offered by ", color = Color.Gray)
                        Text(text = itemDetails!!.ownerName, fontWeight = FontWeight.SemiBold, color = Color(0xFF4285F4))
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = "Send a message to borrow",
                        modifier = Modifier.align(Alignment.Start),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        placeholder = { Text("Hi ${itemDetails!!.ownerName}, I'd like to borrow this...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        enabled = !isLoading
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { submitBorrowRequest() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                        } else {
                            Text(text = "Request to Borrow", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            } else {
                Text("Item not found.", modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}
