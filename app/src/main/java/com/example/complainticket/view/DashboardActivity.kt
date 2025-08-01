package com.example.complainticket.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.complainticket.ui.theme.ComplaintTicketTheme
import kotlinx.coroutines.delay

class DashboardActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ComplaintTicketTheme {
                DashboardScreen()
            }
        }
    }
}

// Data Classes
data class ComplaintItem(
    val id: String,
    val title: String,
    val description: String,
    val status: ComplaintStatus,
    val priority: Priority,
    val date: String,
    val department: String
)

enum class ComplaintStatus(val displayName: String, val color: Color) {
    OPEN("Open", Color(0xFF2196F3)),
    IN_PROGRESS("In Progress", Color(0xFFFF9800)),
    RESOLVED("Resolved", Color(0xFF4CAF50)),
    CLOSED("Closed", Color(0xFF9E9E9E))
}

enum class Priority(val displayName: String, val color: Color) {
    LOW("Low", Color(0xFF4CAF50)),
    MEDIUM("Medium", Color(0xFFFF9800)),
    HIGH("High", Color(0xFFFF5722)),
    URGENT("Urgent", Color(0xFFE91E63))
}

data class DashboardStats(
    val totalComplaints: Int,
    val openComplaints: Int,
    val resolvedComplaints: Int,
    val avgResolutionTime: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    var showAnimatedContent by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    // Animation trigger
    LaunchedEffect(Unit) {
        delay(200)
        showAnimatedContent = true
    }

    // Sample data
    val stats = DashboardStats(
        totalComplaints = 127,
        openComplaints = 23,
        resolvedComplaints = 89,
        avgResolutionTime = "3.2 days"
    )

    val recentComplaints = listOf(
        ComplaintItem("CT001", "Internet Connection Issues", "Frequent disconnections in office", ComplaintStatus.OPEN, Priority.HIGH, "Today, 2:30 PM", "IT"),
        ComplaintItem("CT002", "Air Conditioning Problems", "AC not working in conference room", ComplaintStatus.IN_PROGRESS, Priority.MEDIUM, "Yesterday, 9:15 AM", "Facilities"),
        ComplaintItem("CT003", "Parking Space Allocation", "Need additional parking spots", ComplaintStatus.RESOLVED, Priority.LOW, "2 days ago", "Admin"),
        ComplaintItem("CT004", "Software License Renewal", "MS Office license expired", ComplaintStatus.OPEN, Priority.URGENT, "3 days ago", "IT")
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showAnimatedContent,
                enter = scaleIn(tween(500, 300))
            ) {
                FloatingActionButton(
                    onClick = {
                        // Navigate to AddProductActivity for adding complaints
                        val intent = Intent(context, AddProductActivity::class.java)
                        context.startActivity(intent)
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Complaint",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            Color(0xFFF8FAFF),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
                .padding(paddingValues)
        ) {
            AnimatedVisibility(
                visible = showAnimatedContent,
                enter = fadeIn(tween(800)) + slideInVertically(
                    initialOffsetY = { it / 4 },
                    animationSpec = tween(800)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Section
                    DashboardHeader()

                    // Stats Cards
                    StatsSection(stats)

                    // Quick Actions
                    QuickActionsSection()

                    // Recent Complaints
                    RecentComplaintsSection(recentComplaints)

                    // Bottom spacing for FAB
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Welcome back,",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White.copy(alpha = 0.9f)
                    )
                )
                Text(
                    text = "John Doe",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ready to resolve issues today? 💪",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.8f)
                    )
                )
            }

            Row {
                IconButton(
                    onClick = { /* Open search */ }
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Box {
                    IconButton(
                        onClick = { /* Open notifications */ }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    // Notification badge
                    Badge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-8).dp, y = 8.dp),
                        containerColor = MaterialTheme.colorScheme.secondary
                    ) {
                        Text("3", color = Color.White, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsSection(stats: DashboardStats) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Overview",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            TextButton(onClick = { /* View detailed analytics */ }) {
                Text("View All")
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            item {
                StatsCard(
                    title = "Total",
                    value = stats.totalComplaints.toString(),
                    icon = Icons.Default.Assignment,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                StatsCard(
                    title = "Open",
                    value = stats.openComplaints.toString(),
                    icon = Icons.Default.PendingActions,
                    color = Color(0xFFFF9800)
                )
            }
            item {
                StatsCard(
                    title = "Resolved",
                    value = stats.resolvedComplaints.toString(),
                    icon = Icons.Default.CheckCircle,
                    color = Color(0xFF4CAF50)
                )
            }
            item {
                StatsCard(
                    title = "Avg Time",
                    value = stats.avgResolutionTime,
                    icon = Icons.Default.Schedule,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun StatsCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color
) {
    ElevatedCard(
        modifier = Modifier
            .width(140.dp)
            .height(120.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Composable
private fun QuickActionsSection() {
    val context = LocalContext.current

    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            QuickActionButton(
                title = "Add Complaint",
                icon = Icons.Default.AddCircleOutline,
                color = MaterialTheme.colorScheme.primary,
                onClick = {
                    // Navigate to AddProductActivity
                    val intent = Intent(context, AddProductActivity::class.java)
                    context.startActivity(intent)
                }
            )

            QuickActionButton(
                title = "View All",
                icon = Icons.Default.ViewList,
                color = Color(0xFFFF9800),
                onClick = {
                    // Could navigate to a full complaints list activity
                    // For now, scroll to recent complaints section
                }
            )

            QuickActionButton(
                title = "Reports",
                icon = Icons.Default.Analytics,
                color = Color(0xFF4CAF50),
                onClick = { /* Navigate to reports */ }
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    color = color
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentComplaintsSection(complaints: List<ComplaintItem>) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Complaints",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            TextButton(onClick = { /* View all complaints */ }) {
                Text("View All")
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        complaints.forEach { complaint ->
            ComplaintCard(complaint)
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ComplaintCard(complaint: ComplaintItem) {
    val context = LocalContext.current

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                // Navigate to ViewProductActivity when card is clicked
                val intent = Intent(context, ViewProductActivity::class.java).apply {
                    putExtra("product_id", complaint.id)
                }
                context.startActivity(intent)
            },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = complaint.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = complaint.description,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Status Chip
                    AssistChip(
                        onClick = { },
                        label = {
                            Text(
                                text = complaint.status.displayName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = complaint.status.color.copy(alpha = 0.1f),
                            labelColor = complaint.status.color
                        )
                    )

                    // Edit Button
                    IconButton(
                        onClick = {
                            // Navigate to EditProductActivity
                            val intent = Intent(context, EditProductActivity::class.java).apply {
                                putExtra("product_id", complaint.id)
                            }
                            context.startActivity(intent)
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Complaint",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = complaint.department,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    Spacer(modifier = Modifier.width(16.dp))

                    AssistChip(
                        onClick = { },
                        label = {
                            Text(
                                text = complaint.priority.displayName,
                                fontSize = 10.sp
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = complaint.priority.color.copy(alpha = 0.1f),
                            labelColor = complaint.priority.color
                        ),
                        modifier = Modifier.height(24.dp)
                    )
                }

                Text(
                    text = complaint.date,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    ComplaintTicketTheme {
        DashboardScreen()
    }
}
