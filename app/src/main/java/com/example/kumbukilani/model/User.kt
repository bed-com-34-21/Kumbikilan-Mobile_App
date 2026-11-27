package com.example.kumbukilani.model

data class User(
    val name: String = "Charles Msiska",
    val email: String = "charles@gmail.com",
    val studentNumber: String = "REG(08)-BEd-COM-34-21",
    val role: String = "Student",
    val isAdmin: Boolean = false,
    val password: String = "1234",
    val photoUriString: String? = null
)
