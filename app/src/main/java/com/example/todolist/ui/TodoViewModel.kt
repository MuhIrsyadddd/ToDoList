package com.example.todolist.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.TodoDatabase
import com.example.todolist.data.TodoItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val todoDao = TodoDatabase.getDatabase(application).todoDao()

    val allItems: StateFlow<List<TodoItem>> = todoDao.getAllItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addItem(title: String, description: String) {
        viewModelScope.launch {
            todoDao.insertItem(TodoItem(title = title, description = description))
        }
    }

    fun updateCompletion(item: TodoItem, isCompleted: Boolean) {
        viewModelScope.launch {
            todoDao.updateCompletionStatus(item.id, isCompleted)
        }
    }

    fun deleteItem(item: TodoItem) {
        viewModelScope.launch {
            todoDao.deleteItem(item)
        }
    }
}
