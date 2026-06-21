package com.j0nathan550.lab3.model

data class AnalyticsEvent(
    val id: Long = 0,
    val type: String,
    val trackId: Int,
    val trackTitle: String,
    val userId: Long,
    val username: String,
    val timestamp: String = ""
)

data class AnalyticsSummary(
    val trackId: Int,
    val trackTitle: String,
    val plays: Int,
    val downloads: Int
)
