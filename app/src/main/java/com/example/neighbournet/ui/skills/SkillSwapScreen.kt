package com.example.neighbournet.ui.skills

import android.widget.Toast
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
import com.example.neighbournet.network.AddSkillRequest
import com.example.neighbournet.network.RetrofitClient
import com.example.neighbournet.network.Skill
import kotlinx.coroutines.launch

// Helper function to get an icon and color based on the skill name
fun getSkillVisuals(skillName: String): Pair<ImageVector, Color> {
    return when {
        skillName.contains("guitar", ignoreCase = true) || skillName.contains("music", ignoreCase = true) -> Icons.Default.MusicNote to Color(0xFFA18CFF)
        skillName.contains("repair", ignoreCase = true) || skillName.contains("build", ignoreCase = true) -> Icons.Default.Build to Color(0xFFFF8A65)
        skillName.contains("tutor", ignoreCase = true) || skillName.contains("math", ignoreCase = true) -> Icons.Default.School to Color(0xFF4F8EF7)
        skillName.contains("cook", ignoreCase = true) -> Icons.Default.Restaurant to Color(0xFF43A047)
        skillName.contains("coach", ignoreCase = true) || skillName.contains("cricket", ignoreCase = true) -> Icons.Default.SportsCricket to Color(0xFF4CAF50)
        skillName.contains("driv", ignoreCase = true) -> Icons.Default.DirectionsCar to Color(0xFF5C6BC0)
        skillName.contains("plumb", ignoreCase = true) -> Icons.Default.Plumbing to Color(0xFF00BCD4)
        else -> Icons.Default.Star to Color.LightGray
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillSwapScreen(
    userId: String,
    shouldRefresh: Boolean,
    onBackClick: () -> Unit,
    onRequestClick: () -> Unit,
    onMessageClick: (Int) -> Unit,
    onRefreshed: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var skills by remember { mutableStateOf<List<Skill>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    fun fetchSkills() {
        isLoading = true
        errorMessage = null
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.getSkills()
                if (response.isSuccessful) {
                    skills = response.body()?.skills ?: emptyList()
                } else {
                    errorMessage = "Failed to load skills: ${response.code()}"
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
            fetchSkills()
            onRefreshed()
        }
    }

    LaunchedEffect(Unit) {
        fetchSkills()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SkillSwap", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF4285F4),
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Skill")
            }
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
                HeaderCard()
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(selected = true, label = "All", onClick = {})
                    FilterChip(selected = false, label = "Teaching", onClick = {})
                    FilterChip(selected = false, label = "Services", onClick = {})
                    FilterChip(selected = false, label = "Hobbies", onClick = {})
                }
            }

            if (isLoading) {
                item { CircularProgressIndicator(modifier = Modifier.wrapContentSize(Alignment.Center)) }
            } else if (errorMessage != null) {
                item { Text(errorMessage!!, color = Color.Red) }
            } else if (skills.isEmpty()) {
                item { Text("No skills have been added yet.") }
            } else {
                items(skills) { skill ->
                    SkillCard(
                        skill = skill,
                        onRequestClick = onRequestClick,
                        onMessageClick = { onMessageClick(skill.ownerId) }
                    )
                }
            }
        }

        if (showAddDialog) {
            AddSkillDialog(
                userId = userId.toInt(), // Correctly convert String to Int
                onDismiss = {
                    showAddDialog = false
                    fetchSkills()
                }
            )
        }
    }
}

@Composable
fun FilterChip(selected: Boolean, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) Color(0xFF4285F4) else Color.White,
        border = if (selected) null else ButtonDefaults.outlinedButtonBorder,
        modifier = Modifier.height(32.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = label,
                color = if (selected) Color.White else Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun HeaderCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF7B61FF), Color(0xFFA18CFF))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Share Your Skills",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Help neighbors and learn from each other",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun SkillCard(
    skill: Skill,
    onRequestClick: () -> Unit,
    onMessageClick: () -> Unit
) {
    val (icon, iconBgColor) = getSkillVisuals(skill.skillName)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                        text = skill.skillName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = skill.userName,
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onRequestClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp)
                ) {
                    Text("Request", fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Button(
                    onClick = onMessageClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4))
                ) {
                    Text("Message", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun AddSkillDialog(
    userId: Int, // Changed to Int
    onDismiss: () -> Unit
) {
    var skillName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    fun addSkill() {
        if (skillName.isBlank()) {
            Toast.makeText(context, "Skill name cannot be empty", Toast.LENGTH_SHORT).show()
            return
        }

        isLoading = true
        coroutineScope.launch {
            try {
                val response = RetrofitClient.instance.addSkill(AddSkillRequest(userId, skillName, description))
                if (response.isSuccessful && response.body()?.status == "success") {
                    Toast.makeText(context, "Skill added successfully", Toast.LENGTH_SHORT).show()
                    onDismiss()
                } else {
                    val error = response.body()?.message ?: "Failed to add skill"
                    Toast.makeText(context, "Error: $error", Toast.LENGTH_LONG).show()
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
        title = { Text("Add Skill") },
        text = {
            Column {
                OutlinedTextField(
                    value = skillName,
                    onValueChange = { skillName = it },
                    label = { Text("Skill Name") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { addSkill() },
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    Text("Add")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
