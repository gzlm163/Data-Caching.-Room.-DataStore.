package com.example.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tasks.ui.screens.TaskDetailsScreen
import com.example.tasks.ui.screens.TaskEditScreen
import com.example.tasks.ui.screens.TasksListScreen
import com.example.tasks.ui.theme.TasksTheme
import com.example.tasks.ui.viewmodel.TasksViewModel
import com.example.tasks.ui.viewmodel.TasksViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TasksApplication).container

        setContent {
            TasksTheme {
                val tasksViewModel: TasksViewModel = viewModel(
                    factory = TasksViewModelFactory(
                        container.tasksRepository,
                        container.tasksPreferencesRepository
                    )
                )

                var currentScreen by remember {
                    mutableStateOf("list")
                }

                var selectedTaskId by remember {
                    mutableStateOf<Int?>(null)
                }

                BackHandler(
                    enabled = currentScreen != "list"
                ) {
                    currentScreen = when (currentScreen) {
                        "edit" -> {
                            if (selectedTaskId == null) {
                                "list"
                            } else {
                                "details"
                            }
                        }

                        else -> "list"
                    }

                    if (currentScreen == "list") {
                        selectedTaskId = null
                    }
                }

                when (currentScreen) {
                    "list" -> {
                        TasksListScreen(
                            viewModel = tasksViewModel,
                            onAddTask = {
                                selectedTaskId = null
                                currentScreen = "edit"
                            },
                            onTaskClick = { taskId ->
                                selectedTaskId = taskId
                                currentScreen = "details"
                            }
                        )
                    }

                    "details" -> {
                        selectedTaskId?.let { taskId ->
                            TaskDetailsScreen(
                                viewModel = tasksViewModel,
                                taskId = taskId,
                                onEdit = {
                                    currentScreen = "edit"
                                },
                                onBack = {
                                    currentScreen = "list"
                                    selectedTaskId = null
                                }
                            )
                        }
                    }

                    "edit" -> {
                        TaskEditScreen(
                            viewModel = tasksViewModel,
                            taskId = selectedTaskId,
                            onSave = {
                                currentScreen = "list"
                                selectedTaskId = null
                            },
                            onCancel = {
                                currentScreen = if (selectedTaskId == null) {
                                    "list"
                                } else {
                                    "details"
                                }

                                if (currentScreen == "list") {
                                    selectedTaskId = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}