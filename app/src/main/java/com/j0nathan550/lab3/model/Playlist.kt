package com.j0nathan550.lab3.model

import com.google.gson.annotations.SerializedName

data class Playlist(
    val id: Long,
    val name: String,
    @SerializedName("tracks")
    val trackIds: MutableList<Int> = mutableListOf()
)
