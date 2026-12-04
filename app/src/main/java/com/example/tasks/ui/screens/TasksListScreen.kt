package com.example.tasks.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tasks.data.local.Task
import com.example.tasks.ui.viewmodel.TasksViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksListScreen(
    viewModel: TasksViewModel,
    onAddTask: () -> Unit,
    onTaskClick: (Int) -> Unit
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    val sortOrder by viewModel.sortOrder.collectAsState()
    val preferencesLoaded by viewModel.preferencesLoaded.collectAsState()

    var showDatePicker by remember { mutableStateOf(false) }

    val currentDate = selectedDate.ifEmpty {
        LocalDate.now().toString()
    }

    val visibleTasks = tasks.filter { it.date == currentDate }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Мои задачи")
                }
            )
        },
        floatingActionButton = {
            if (preferencesLoaded) {
                Button(onClick = onAddTask) {
                    Text("＋ Добавить задачу")
                }
            }
        }
    ) { paddingValues ->
        if (!preferencesLoaded) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Загрузка настроек...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.selectDate(
                                    LocalDate.parse(currentDate).minusDays(1).toString()
                                )
                            }
                        ) {
                            Text("← Назад")
                        }

                        Text(
                            text = currentDate,
                            modifier = Modifier.padding(top = 12.dp),
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedButton(
                            onClick = {
                                viewModel.selectDate(
                                    LocalDate.parse(currentDate).plusDays(1).toString()
                                )
                            }
                        ) {
                            Text("Вперёд →")
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TextButton(
                            onClick = {
                                showDatePicker = true
                            }
                        ) {
                            Text("Выбрать дату")
                        }

                        TextButton(
                            onClick = {
                                viewModel.selectDate(LocalDate.now().toString())
                            }
                        ) {
                            Text("Сегодня")
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Сортировка",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SortButton(
                            text = "По возрастанию",
                            selected = sortOrder == "DATE_ASC",
                            onClick = {
                                viewModel.changeSortOrder("DATE_ASC")
                            },
                            modifier = Modifier.weight(1f)
                        )

                        SortButton(
                            text = "По убыванию",
                            selected = sortOrder == "DATE_DESC",
                            onClick = {
                                viewModel.changeSortOrder("DATE_DESC")
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    SortButton(
                        text = "По названию",
                        selected = sortOrder == "TITLE_ASC",
                        onClick = {
                            viewModel.changeSortOrder("TITLE_ASC")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(
                    text = "Задачи",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )

                if (visibleTasks.isEmpty()) {
                    Text(
                        text = "На эту дату задач пока нет",
                        modifier = Modifier.padding(top = 8.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(visibleTasks) { task ->
                            TaskItem(
                                task = task,
                                onClick = {
                                    onTaskClick(task.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker && preferencesLoaded) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(currentDate)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        )

        DatePickerDialog(
            onDismissRequest = {
                showDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val date = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()

                            viewModel.selectDate(date.toString())
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Выбрать")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                    }
                ) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun SortButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (selected) {
        Button(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(text)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(text)
        }
    }
}

@Composable
private fun TaskItem(
    task: Task,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = task.time,
                color = MaterialTheme.colorScheme.primary
            )

            Text(text = task.description)
        }
    }
}
