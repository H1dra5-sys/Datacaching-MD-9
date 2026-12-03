package com.example.tasks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tasks.data.SortOrder
import com.example.tasks.data.Task
import com.example.tasks.ui.TasksViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ruDate = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                TasksApp()
            }
        }
    }
}

@Composable
fun TasksApp(viewModel: TasksViewModel = viewModel(factory = TasksViewModel.Factory)) {
    var detailsTask by remember { mutableStateOf<Task?>(null) }
    var editingTask by remember { mutableStateOf<Task?>(null) }

    when {
        editingTask != null -> EntryScreen(
            task = editingTask!!,
            onBack = { editingTask = null },
            onSave = {
                viewModel.saveTask(it)
                editingTask = null
            }
        )
        detailsTask != null -> DetailsScreen(
            task = detailsTask!!,
            onBack = { detailsTask = null },
            onEdit = {
                detailsTask = null
                editingTask = it
            },
            onDelete = {
                viewModel.deleteTask(it)
                detailsTask = null
            }
        )
        else -> ListScreen(
            viewModel = viewModel,
            onAddClick = { editingTask = Task() },
            onTaskClick = { detailsTask = it }
        )
    }
}

// ---------- Экран списка ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(
    viewModel: TasksViewModel,
    onAddClick: () -> Unit,
    onTaskClick: (Task) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var showPicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Задачи") },
                actions = { SortMenu(uiState.sortOrder, viewModel::setSortOrder) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Filled.Add, contentDescription = "Добавить")
            }
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = viewModel::prevDay) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Назад")
                }
                TextButton(onClick = { showPicker = true }, modifier = Modifier.weight(1f)) {
                    Text(uiState.selectedDate.format(ruDate))
                }
                IconButton(onClick = viewModel::nextDay) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Вперёд")
                }
            }
            if (uiState.tasks.isEmpty()) {
                Text("Нет задач на этот день")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uiState.tasks, key = { it.id }) { task ->
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onTaskClick(task) }
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row {
                                    Text(task.title, style = MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.weight(1f))
                                    Text(task.time)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.selectedDate.toMillisUtc()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        viewModel.setSelectedDate(it.toLocalDateUtc())
                    }
                    showPicker = false
                }) { Text("ОК") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Отмена") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
fun SortMenu(current: SortOrder, onSortSelected: (SortOrder) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    TextButton(onClick = { expanded = true }) { Text("Сортировка") }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        SortOrder.entries.forEach { order ->
            DropdownMenuItem(
                text = { Text(order.label + if (order == current) " ✓" else "") },
                onClick = {
                    onSortSelected(order)
                    expanded = false
                }
            )
        }
    }
}

// ---------- Экран деталей ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    task: Task,
    onBack: () -> Unit,
    onEdit: (Task) -> Unit,
    onDelete: (Task) -> Unit
) {
    var confirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детали") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onEdit(task) }) {
                Icon(Icons.Filled.Edit, contentDescription = "Редактировать")
            }
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(task.title, style = MaterialTheme.typography.headlineMedium)
            Text(LocalDate.parse(task.date).format(ruDate) + ", " + task.time)
            Text(task.description)
            Button(onClick = { confirm = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Удалить")
            }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Удалить задачу?") },
            confirmButton = {
                TextButton(onClick = { onDelete(task); confirm = false }) { Text("Да") }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text("Нет") }
            }
        )
    }
}

// ---------- Экран создания/редактирования ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(task: Task, onBack: () -> Unit, onSave: (Task) -> Unit) {
    var title by remember { mutableStateOf(task.title) }
    var description by remember { mutableStateOf(task.description) }
    var date by remember { mutableStateOf(task.date.ifBlank { LocalDate.now().toString() }) }
    var time by remember { mutableStateOf(task.time) }
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

    val valid = title.isNotBlank() && time.matches(Regex("\\d{1,2}:\\d{2}"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (task.id == 0) "Новая задача" else "Редактирование") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Название") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Описание") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { showDate = true }, modifier = Modifier.weight(1f)) {
                    Text(LocalDate.parse(date).format(ruDate))
                }
                OutlinedButton(onClick = { showTime = true }, modifier = Modifier.weight(1f)) {
                    Text(time.ifBlank { "Время" })
                }
            }
            Button(
                onClick = {
                    onSave(Task(task.id, title, description, date, time))
                    onBack()
                },
                enabled = valid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Сохранить")
            }
        }
    }
    if (showDate) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.parse(date).toMillisUtc()
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { date = it.toIsoDate() }
                    showDate = false
                }) { Text("ОК") }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) { Text("Отмена") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
    if (showTime) {
        val timeState = rememberTimePickerState(
            initialHour = time.substringBefore(":").toIntOrNull() ?: 12,
            initialMinute = time.substringAfter(":").toIntOrNull() ?: 0,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    time = String.format(Locale.getDefault(), "%02d:%02d", timeState.hour, timeState.minute)
                    showTime = false
                }) { Text("ОК") }
            },
            dismissButton = {
                TextButton(onClick = { showTime = false }) { Text("Отмена") }
            },
            text = { TimePicker(state = timeState) }
        )
    }
}

// ---------- Вспомогательные функции ----------

private fun LocalDate.toMillisUtc(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toIsoDate(): String =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate().toString()

private fun Long.toLocalDateUtc(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
