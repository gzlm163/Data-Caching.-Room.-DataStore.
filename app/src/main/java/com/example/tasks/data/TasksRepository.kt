package com.example.tasks.data

import com.example.tasks.data.local.Task
import kotlinx.coroutines.flow.Flow

interface TasksRepository {

    fun getAllTasks(): Flow<List<Task>>

    fun getTasksByDate(date: String): Flow<List<Task>>

    fun getTaskById(id: Int): Flow<Task?>

    suspend fun insertTask(task: Task)

    suspend fun updateTask(task: Task)

    suspend fun deleteTask(task: Task)
}