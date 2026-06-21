package com.j0nathan550.lab3.model

data class User(
    val id: Long,
    val username: String,
    val email: String,
    val passwordHash: String = "",
    val bio: String = "",
    val isAdmin: Boolean = false
)
