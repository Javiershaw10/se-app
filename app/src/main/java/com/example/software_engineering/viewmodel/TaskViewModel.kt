package com.example.software_engineering.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.software_engineering.data.TaskRepository
import com.example.software_engineering.model.Priority
import com.example.software_engineering.model.Task
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TaskRepository()
    private val auth = FirebaseAuth.getInstance()

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    init {
        auth.currentUser?.uid?.let { uid ->
            viewModelScope.launch {
                repository.getTasksByUser(uid).collect { _tasks.value = it }
            }
        }
    }

    fun addTask(
        title: String,
        description: String = "",
        subject: String = "",
        priority: Priority = Priority.MEDIUM
    ) {
        if (title.isBlank()) return
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.insertTask(
                Task(title = title, description = description, subject = subject, userId = uid, priority = priority)
            )
        }
    }

    fun toggleComplete(task: Task) {
        viewModelScope.launch { repository.updateTask(task.copy(isCompleted = !task.isCompleted)) }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { repository.deleteTask(task) }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch { repository.updateTask(task) }
    }
}
