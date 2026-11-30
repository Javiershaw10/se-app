package com.example.software_engineering.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.software_engineering.model.Friend
import com.example.software_engineering.model.Session
import com.example.software_engineering.model.Task
import com.example.software_engineering.navigation.Routes
import com.example.software_engineering.ui.task.TaskBottomSheet
import com.example.software_engineering.ui.task.components.TaskItem
import com.example.software_engineering.viewmodel.ProfileViewModel
import com.example.software_engineering.viewmodel.TaskViewModel

// ── Fake session data ──────────────────────────────────────────────────────────

private val sampleFriends = listOf(
    Friend("1", "Alex",  "AL", 0xFF8B5CF6, "Online",  120),
    Friend("2", "Mia",   "MI", 0xFFEC4899, "Online",   85),
    Friend("3", "Rafi",  "RA", 0xFFF59E0B, "Online",   40),
    Friend("4", "Sana",  "SA", 0xFF10B981, "Away",     30)
)

private val sampleSessions = listOf(
    Session("1", "Morning Study", "Mathematics", sampleFriends.take(3), 90, true),
    Session("2", "Project Work",  "Engineering", sampleFriends.take(2), 60),
    Session("3", "Book Club",     "Literature",  sampleFriends.takeLast(2), 45)
)

// ── Screen ─────────────────────────────────────────────────────────────────────

@Composable
fun HomeScreen(
    onNavigate: (String) -> Unit = {},
    taskVm: TaskViewModel = viewModel(),
    profileVm: ProfileViewModel = viewModel()
) {
    val tasks by taskVm.tasks.collectAsState()
    val profileState by profileVm.state.collectAsState()
    val pendingTasks = tasks.filter { !it.isCompleted }

    var searchQuery  by remember { mutableStateOf("") }
    var showSheet    by remember { mutableStateOf(false) }
    var editingTask  by remember { mutableStateOf<Task?>(null) }

    val filteredSessions = remember(searchQuery) {
        if (searchQuery.isBlank()) sampleSessions
        else sampleSessions.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
            it.subject.contains(searchQuery, ignoreCase = true)
        }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {

        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)
        ) {
            // ── Greeting ──────────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(48.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Good morning! 👋",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (profileState.name.isNotBlank()) "Hey, ${profileState.name}!" else "Let's focus today",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color(profileState.avatarColor))
                    ) {
                        Text(
                            text = profileState.initials.ifEmpty { "?" },
                            color = androidx.compose.ui.graphics.Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // ── Search bar ────────────────────────────────────────────────────
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(7.dp))
                        .padding(horizontal = 14.dp)
                ) {
                    Icon(Icons.Outlined.Search, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) {
                                Text("Search sessions…", style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            inner()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }

            // ── Sessions ──────────────────────────────────────────────────────
            item {
                Text("Active Sessions", style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(12.dp))
            }
            items(filteredSessions) { session ->
                SessionCard(session = session, onClick = {})
                Spacer(Modifier.height(14.dp))
            }

            // ── Tasks section ─────────────────────────────────────────────────
            item {
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text("My Tasks", style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
                        if (pendingTasks.isNotEmpty()) {
                            Text("${pendingTasks.size} pending",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    TextButton(onClick = { onNavigate(Routes.TASK) }) {
                        Text("See all", color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelMedium)
                        Icon(Icons.AutoMirrored.Outlined.ArrowForwardIos, contentDescription = null,
                            modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (pendingTasks.isEmpty()) {
                item {
                    Text("No pending tasks. Tap + to add one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 8.dp))
                }
            } else {
                items(pendingTasks.take(5), key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onToggle = { taskVm.toggleComplete(task) },
                        onEdit = { editingTask = task; showSheet = true }
                    )
                    Spacer(Modifier.height(4.dp))
                }
                if (pendingTasks.size > 5) {
                    item {
                        TextButton(
                            onClick = { onNavigate(Routes.TASK) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("+${pendingTasks.size - 5} more tasks",
                                color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // FAB to add task
        FloatingActionButton(
            onClick = { editingTask = null; showSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add task",
                tint = MaterialTheme.colorScheme.onPrimary)
        }
    }

    if (showSheet) {
        TaskBottomSheet(
            task = editingTask,
            onDismiss = { showSheet = false; editingTask = null },
            onSave = { title, desc, subject, prio ->
                val t = editingTask
                if (t != null) taskVm.updateTask(t.copy(title = title, description = desc, subject = subject, priority = prio))
                else taskVm.addTask(title, desc, subject, prio)
                showSheet = false; editingTask = null
            },
            onDelete = {
                editingTask?.let { taskVm.deleteTask(it) }
                showSheet = false; editingTask = null
            }
        )
    }
}

// ── Session card ───────────────────────────────────────────────────────────────

@Composable
private fun SessionCard(session: Session, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .border(2.dp, Color(0xFF343434), RoundedCornerShape(7.dp))
            .clip(RoundedCornerShape(7.dp))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.primary)
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                Column {
                    Text(session.title, style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold, color = Color.White)
                    Text(session.subject, style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.75f))
                }
                Row(verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                    session.participants.take(3).forEach { friend ->
                        AvatarCircle(initials = friend.initials, color = Color(friend.avatarColor))
                    }
                    if (session.participants.size > 3) {
                        Spacer(Modifier.width(4.dp))
                        Text("+${session.participants.size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.width(64.dp).fillMaxSize().background(MaterialTheme.colorScheme.background)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("${session.durationMinutes}", fontSize = 18.sp,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("min", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ── Avatar circle ──────────────────────────────────────────────────────────────

@Composable
fun AvatarCircle(
    initials: String,
    color: Color,
    modifier: Modifier = Modifier,
    size: Int = 32
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color)
            .border(2.dp, Color.White, CircleShape)
    ) {
        Text(initials.take(2), fontSize = (size / 3).sp,
            fontWeight = FontWeight.Bold, color = Color.White)
    }
}
