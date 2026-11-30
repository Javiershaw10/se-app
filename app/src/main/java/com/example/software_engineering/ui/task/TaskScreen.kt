package com.example.software_engineering.ui.task

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.software_engineering.model.Priority
import com.example.software_engineering.model.Task
import com.example.software_engineering.ui.task.components.TaskItem
import com.example.software_engineering.viewmodel.TaskViewModel

@Composable
fun TaskScreen(vm: TaskViewModel = viewModel()) {
    val tasks by vm.tasks.collectAsState()
    var showSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    val pending   = tasks.filter { !it.isCompleted }
    val completed = tasks.filter { it.isCompleted }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {

        LazyColumn(
            contentPadding = PaddingValues(bottom = 96.dp),
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(Modifier.height(48.dp))
                Text(
                    text = "My Tasks",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${pending.size} pending · ${completed.size} completed",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }

            if (pending.isNotEmpty()) {
                item {
                    SectionLabel("Pending")
                    Spacer(Modifier.height(8.dp))
                }
                items(pending, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onToggle = { vm.toggleComplete(task) },
                        onEdit = { editingTask = task; showSheet = true }
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }

            if (completed.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(16.dp))
                    SectionLabel("Completed")
                    Spacer(Modifier.height(8.dp))
                }
                items(completed, key = { it.id }) { task ->
                    TaskItem(
                        task = task,
                        onToggle = { vm.toggleComplete(task) },
                        onEdit = { editingTask = task; showSheet = true }
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }

            if (tasks.isEmpty()) {
                item { EmptyState() }
            }
        }

        FloatingActionButton(
            onClick = { editingTask = null; showSheet = true },
            containerColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add task", tint = MaterialTheme.colorScheme.onPrimary)
        }
    }

    if (showSheet) {
        TaskBottomSheet(
            task = editingTask,
            onDismiss = { showSheet = false; editingTask = null },
            onSave = { title, desc, subject, prio ->
                val t = editingTask
                if (t != null) vm.updateTask(t.copy(title = title, description = desc, subject = subject, priority = prio))
                else vm.addTask(title, desc, subject, prio)
                showSheet = false; editingTask = null
            },
            onDelete = {
                editingTask?.let { vm.deleteTask(it) }
                showSheet = false; editingTask = null
            }
        )
    }
}

@Composable
private fun SectionLabel(label: String) {
    Text(
        text = label.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = androidx.compose.ui.unit.TextUnit(1.2f, androidx.compose.ui.unit.TextUnitType.Sp)
    )
}

@Composable
private fun EmptyState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth().padding(top = 80.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surface)
        ) {
            Text("📝", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = "No tasks yet",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tap + to add your first task",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
