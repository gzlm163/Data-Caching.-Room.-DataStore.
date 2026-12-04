package com.example.tasks.data

import com.example.tasks.data.local.Task
import com.example.tasks.data.local.TaskDao
import kotlinx.coroutines.flow.Flow

class OfflineTasksRepository(
    private val taskDao: TaskDao
) : TasksRepository {

    override fun getAllTasks(): Flow<List<Task>> =
        taskDao.getAllTasks()

    override fun getTasksByDate(date: String): Flow<List<Task>> =
        taskDao.getTasksByDate(date)

    override fun getTaskById(id: Int): Flow<Task?> =
        taskDao.getTaskById(id)

    override suspend fun insertTask(task: Task) =
        taskDao.insertTask(task)

    override suspend fun updateTask(task: Task) =
        taskDao.updateTask(task)

    override suspend fun deleteTask(task: Task) =
        taskDao.deleteTask(task)
}
