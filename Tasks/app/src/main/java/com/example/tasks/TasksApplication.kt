package com.example.tasks

import android.app.Application
import com.example.tasks.data.TasksDatabase
import com.example.tasks.data.TasksRepository
import com.example.tasks.data.tasksDataStore // Импорт DataStore

class TasksApplication : Application() {
    val repository: TasksRepository by lazy {
        TasksRepository(
            taskDao = TasksDatabase.getDatabase(this).taskDao(),
            dataStore = tasksDataStore
        )
    }
}