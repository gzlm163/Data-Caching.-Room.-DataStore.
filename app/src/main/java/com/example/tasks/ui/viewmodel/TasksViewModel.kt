package com.example.tasks.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.TasksPreferencesRepository
import com.example.tasks.data.TasksRepository
import com.example.tasks.data.local.Task
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TasksViewModel(
    private val tasksRepository: TasksRepository,
    private val preferencesRepository: TasksPreferencesRepository
) : ViewModel() {

    val selectedDate: StateFlow<String> =
        preferencesRepository.selectedDate.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ""
        )

    val sortOrder: StateFlow<String> =
        preferencesRepository.sortOrder.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "DATE_ASC"
        )

    val preferencesLoaded: StateFlow<Boolean> =
        combine(
            preferencesRepository.selectedDate,
            preferencesRepository.sortOrder
        ) { _, _ ->
            true
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val tasks: StateFlow<List<Task>> =
        combine(
            tasksRepository.getAllTasks(),
            sortOrder
        ) { taskList, order ->
            when (order) {
                "DATE_DESC" -> taskList.sortedWith(
                    compareByDescending<Task> { it.date }
                        .thenByDescending { it.time }
                )

                "TITLE_ASC" -> taskList.sortedBy { it.title.lowercase() }

                else -> taskList.sortedWith(
                    compareBy<Task> { it.date }
                        .thenBy { it.time }
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectDate(date: String) {
        viewModelScope.launch {
            preferencesRepository.saveSelectedDate(date)
        }
    }

    fun changeSortOrder(order: String) {
        viewModelScope.launch {
            preferencesRepository.saveSortOrder(order)
        }
    }

    fun addTask(task: Task) {
        viewModelScope.launch {
            tasksRepository.insertTask(task)
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            tasksRepository.updateTask(task)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            tasksRepository.deleteTask(task)
        }
    }
}
