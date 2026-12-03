package com.example.tasks.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

val Context.tasksDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasks_settings")

class TasksRepository(
    private val taskDao: TaskDao,
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val SELECTED_DATE = longPreferencesKey("selected_date")
        val SORT_ORDER = stringPreferencesKey("sort_order")
        val DATE = stringPreferencesKey("date")
    }

    val selectedDate: Flow<String> = dataStore.data
        .map { it[Keys.DATE] ?: LocalDate.now().toString() }

    val sortOrder: Flow<SortOrder> = dataStore.data
        .map {
            runCatching { SortOrder.valueOf(it[Keys.SORT_ORDER] ?: "") }
                .getOrDefault(SortOrder.DATE_ASC)
        }

    suspend fun saveSelectedDate(date: String) {
        dataStore.edit { it[Keys.DATE] = date }
    }

    suspend fun saveSortOrder(order: SortOrder) {
        dataStore.edit { it[Keys.SORT_ORDER] = order.name }
    }

    fun getAllTasks(): Flow<List<Task>> = taskDao.getAll()
    suspend fun insert(task: Task) = taskDao.insert(task)
    suspend fun update(task: Task) = taskDao.update(task)
    suspend fun delete(task: Task) = taskDao.delete(task)
}
