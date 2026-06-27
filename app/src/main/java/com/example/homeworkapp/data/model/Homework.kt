package com.example.homeworkapp.data.model

data class Homework(
    val id: Int = 0,
    val title: String,
    val content: String,
    val imageUrl: String? = null,
    val createTime: Long = System.currentTimeMillis()
)
