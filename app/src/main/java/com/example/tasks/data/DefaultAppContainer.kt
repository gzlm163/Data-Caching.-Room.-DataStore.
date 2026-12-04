package com.example.tasks.data

import android.content.Context
import com.example.tasks.data.local.TasksDatabase

class DefaultAppContainer(
    private val context: Context
) : AppContainer {

    override val tasksRepository: TasksRepository by lazy {
        OfflineTasksRepository(
            TasksDatabase.getDatabase(context).taskDao()
        )
    }

    override val tasksPreferencesRepository: TasksPreferencesRepository by lazy {
        TasksPreferencesRepository(context.dataStore)
    }
}
