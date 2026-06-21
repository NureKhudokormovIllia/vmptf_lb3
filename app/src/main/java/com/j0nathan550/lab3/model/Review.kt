package com.j0nathan550.lab3.model

data class Review(
    val id: Long,
    val trackId: Int,
    val userId: Long,
    val username: String,
    val rating: Int,
    val comment: String,
    val createdAt: String = ""
) {
    fun dateFormatted(): String = createdAt.take(10)
}
