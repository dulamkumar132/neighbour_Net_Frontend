package com.example.neighbournet.ui.common

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        color = Color.Gray,
        fontSize = 14.sp,
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun CustomBadge(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            color = contentColor,
            fontSize = 12.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun DashboardBottomBar(
    onHomeClick: () -> Unit,
    onChatClick: () -> Unit,
    onAlertsClick: () -> Unit,
    onProfileClick: () -> Unit,
    selectedItem: String = "Home"
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = selectedItem == "Home",
            onClick = onHomeClick,
            icon = { Icon(if (selectedItem == "Home") Icons.Filled.Home else Icons.Outlined.Home, null) },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4285F4),
                selectedTextColor = Color(0xFF4285F4),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = selectedItem == "Chats",
            onClick = onChatClick,
            icon = { Icon(if (selectedItem == "Chats") Icons.AutoMirrored.Filled.Chat else Icons.AutoMirrored.Outlined.Chat, null) },
            label = { Text("Chats") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4285F4),
                selectedTextColor = Color(0xFF4285F4),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = selectedItem == "Alerts",
            onClick = onAlertsClick,
            icon = { Icon(if (selectedItem == "Alerts") Icons.Default.Notifications else Icons.Outlined.Notifications, null) },
            label = { Text("Alerts") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4285F4),
                selectedTextColor = Color(0xFF4285F4),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )

        NavigationBarItem(
            selected = selectedItem == "Profile",
            onClick = onProfileClick,
            icon = { Icon(if (selectedItem == "Profile") Icons.Default.Person else Icons.Outlined.Person, null) },
            label = { Text("Profile") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF4285F4),
                selectedTextColor = Color(0xFF4285F4),
                unselectedIconColor = Color.Gray,
                unselectedTextColor = Color.Gray,
                indicatorColor = Color.Transparent
            )
        )
    }
}
