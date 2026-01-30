package com.example.neighbournet.ui.payments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment History", fontWeight = FontWeight.Bold) },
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
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF8F9FA)),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                AllPaymentsHeaderCard()
            }
            items(paymentHistoryList) { payment ->
                PaymentHistoryCard(payment)
            }
        }
    }
}

@Composable
fun AllPaymentsHeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF00C853), Color(0xFF64DD17))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "All Payments",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your complete transaction history",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun PaymentHistoryCard(payment: PaymentHistoryUiModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = Color(0xFFE8F5E9)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF43A047), modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = payment.monthYear, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = payment.date, color = Color.Gray, fontSize = 14.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = payment.amount, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = "Paid", color = Color(0xFF43A047), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
            Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFF1F3F4))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Receipt: ${payment.receiptNo}", color = Color.Gray, fontSize = 12.sp)
                TextButton(
                    onClick = { },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF4285F4))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Download", color = Color(0xFF4285F4), fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

data class PaymentHistoryUiModel(
    val monthYear: String,
    val date: String,
    val amount: String,
    val receiptNo: String
)

val paymentHistoryList = listOf(
    PaymentHistoryUiModel("October 2024", "Oct 8, 2024", "₹5,500", "RCP-2024-10"),
    PaymentHistoryUiModel("September 2024", "Sep 5, 2024", "₹5,500", "RCP-2024-09"),
    PaymentHistoryUiModel("August 2024", "Aug 7, 2024", "₹5,500", "RCP-2024-08"),
    PaymentHistoryUiModel("July 2024", "Jul 9, 2024", "₹5,500", "RCP-2024-07")
)
