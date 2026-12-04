package com.example.tasks.data

interface AppContainer {
    val tasksRepository: TasksRepository
    val tasksPreferencesRepository: TasksPreferencesRepository
}
