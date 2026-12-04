package com.example.tasks.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TaskDaoTest {

    private lateinit var database: TasksDatabase
    private lateinit var taskDao: TaskDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context,
            TasksDatabase::class.java
        ).allowMainThreadQueries().build()

        taskDao = database.taskDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertTaskAndGetTaskById() = runBlocking {
        val task = Task(
            title = "Тестовая задача",
            date = "2026-12-04",
            time = "10:30",
            description = "Описание тестовой задачи"
        )

        taskDao.insertTask(task)

        val savedTasks = taskDao.getAllTasks().first()

        assertEquals(1, savedTasks.size)
        assertEquals("Тестовая задача", savedTasks[0].title)
        assertEquals("2026-12-04", savedTasks[0].date)
        assertEquals("10:30", savedTasks[0].time)
    }

    @Test
    fun getTasksByDateReturnsOnlyTasksForSelectedDate() = runBlocking {
        val firstTask = Task(
            title = "Первая задача",
            date = "2026-12-04",
            time = "10:00",
            description = "Описание первой задачи"
        )

        val secondTask = Task(
            title = "Вторая задача",
            date = "2026-12-05",
            time = "11:00",
            description = "Описание второй задачи"
        )

        taskDao.insertTask(firstTask)
        taskDao.insertTask(secondTask)

        val tasks = taskDao.getTasksByDate("2026-12-04").first()

        assertEquals(1, tasks.size)
        assertEquals("Первая задача", tasks[0].title)
    }

    @Test
    fun updateTaskChangesSavedTask() = runBlocking {
        val task = Task(
            title = "Старая задача",
            date = "2026-12-04",
            time = "10:00",
            description = "Старое описание"
        )

        taskDao.insertTask(task)

        val savedTask = taskDao.getAllTasks().first().first()

        val updatedTask = savedTask.copy(
            title = "Обновлённая задача",
            description = "Новое описание"
        )

        taskDao.updateTask(updatedTask)

        val result = taskDao.getTaskById(savedTask.id).first()

        assertEquals("Обновлённая задача", result?.title)
        assertEquals("Новое описание", result?.description)
    }

    @Test
    fun deleteTaskRemovesTaskFromDatabase() = runBlocking {
        val task = Task(
            title = "Задача для удаления",
            date = "2026-12-04",
            time = "12:00",
            description = "Эта задача будет удалена"
        )

        taskDao.insertTask(task)

        val savedTask = taskDao.getAllTasks().first().first()

        taskDao.deleteTask(savedTask)

        val result = taskDao.getAllTasks().first()

        assertEquals(0, result.size)
    }
}