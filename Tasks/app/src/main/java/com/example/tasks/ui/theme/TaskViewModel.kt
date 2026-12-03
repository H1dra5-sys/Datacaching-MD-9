package com.example.tasks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tasks.TasksApplication
import com.example.tasks.data.SortOrder
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class TasksViewModel(private val repository: TasksRepository) : ViewModel() {

    data class UiState(
        val selectedDate: LocalDate = LocalDate.now(),
        val sortOrder: SortOrder = SortOrder.DATE_ASC,
        val tasks: List<Task> = emptyList()
    )

    val uiState: StateFlow<UiState> = combine(
        repository.getAllTasks(),
        repository.selectedDate,
        repository.sortOrder
    ) { tasks, date, order ->
        val dayTasks = tasks.filter { it.date == date }
        UiState(
            selectedDate = LocalDate.parse(date),
            sortOrder = order,
            tasks = when (order) {
                SortOrder.DATE_ASC -> dayTasks.sortedBy { it.date + it.time }
                SortOrder.DATE_DESC -> dayTasks.sortedByDescending { it.date + it.time }
                SortOrder.TITLE -> dayTasks.sortedBy { it.title.lowercase() }
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState()
    )

    fun saveTask(task: Task) = viewModelScope.launch {
        if (task.id == 0) repository.insert(task) else repository.update(task)
    }

    fun deleteTask(task: Task) = viewModelScope.launch {
        repository.delete(task)
    }

    fun nextDay() = setSelectedDate(uiState.value.selectedDate.plusDays(1))
    fun prevDay() = setSelectedDate(uiState.value.selectedDate.minusDays(1))

    fun setSelectedDate(date: LocalDate) = viewModelScope.launch {
        repository.saveSelectedDate(date.toString())
    }

    fun setSortOrder(order: SortOrder) = viewModelScope.launch {
        repository.saveSortOrder(order)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                TasksViewModel((this[APPLICATION_KEY] as TasksApplication).repository)
            }
        }
    }
}
