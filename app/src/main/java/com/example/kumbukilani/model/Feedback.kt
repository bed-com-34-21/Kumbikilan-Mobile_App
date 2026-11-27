package com.example.kumbukilani.model

data class Feedback(
    val id: Int,
    val studentName: String,
    val studentEmail: String,
    val subject: String,
    val message: String,
    val timestamp: String,
    val adminReply: String? = null,
    val replyTimestamp: String? = null,
    val isReplied: Boolean = false
)
