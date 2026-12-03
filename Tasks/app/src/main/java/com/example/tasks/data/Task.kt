package com.example.tasks.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SortOrder(val label: String) {
    DATE_ASC("По дате (сначала ранние)"),
    DATE_DESC("По дате (сначала поздние)"),
    TITLE("По алфавиту")
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val date: String = "",
    val time: String = ""
)
