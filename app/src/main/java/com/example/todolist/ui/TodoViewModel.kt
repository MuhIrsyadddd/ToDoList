package com.example.todolist.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.Project
import com.example.todolist.data.TodoDatabase
import com.example.todolist.data.TodoItem
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val todoDao = TodoDatabase.getDatabase(application).todoDao()

    val allProjects: StateFlow<List<Project>> = todoDao.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedProjectId = MutableStateFlow<Int?>(null)
    val selectedProjectId: StateFlow<Int?> = _selectedProjectId.asStateFlow()

    val allItems: StateFlow<List<TodoItem>> = combine(todoDao.getAllItems(), _selectedProjectId) { items, selectedId ->
        if (selectedId == null) items else items.filter { it.projectId == selectedId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Create default project if none exist
        viewModelScope.launch {
            todoDao.getAllProjects().first().let { projects ->
                if (projects.isEmpty()) {
                    todoDao.insertProject(Project(name = "Mobile Dev", description = "Fokus pengembangan aplikasi mobile"))
                }
            }
        }
    }

    fun selectProject(projectId: Int?) {
        _selectedProjectId.value = projectId
    }

    fun addProject(name: String, description: String) {
        viewModelScope.launch {
            todoDao.insertProject(Project(name = name, description = description))
        }
    }

    fun addItem(title: String, description: String, projectId: Int? = _selectedProjectId.value, category: String = "General") {
        viewModelScope.launch {
            todoDao.insertItem(TodoItem(title = title, description = description, projectId = projectId, category = category))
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

    fun deleteProject(project: Project) {
        viewModelScope.launch {
            if (_selectedProjectId.value == project.id) {
                _selectedProjectId.value = null
            }
            todoDao.deleteProject(project)
        }
    }

    fun clearCompletedTasks(projectId: Int?) {
        viewModelScope.launch {
            if (projectId != null) {
                todoDao.clearCompletedItemsByProject(projectId)
            } else {
                todoDao.clearAllCompletedItems()
            }
        }
    }
}
