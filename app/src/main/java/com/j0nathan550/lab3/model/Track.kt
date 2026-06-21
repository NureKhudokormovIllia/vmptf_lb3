package com.j0nathan550.lab3.model

data class Track(
    val id: Int,
    val title: String,
    val artist: String,
    val album: String = "",
    val genre: String,
    val duration: Int,
    val file: String = "",
    val cover: String = ""
) {
    fun durationFormatted(): String {
        val m = duration / 60
        val s = duration % 60
        return "$m:${s.toString().padStart(2, '0')}"
    }

    fun matchesQuery(query: String): Boolean {
        val q = query.lowercase()
        return title.lowercase().contains(q) ||
            artist.lowercase().contains(q) ||
            album.lowercase().contains(q)
    }
}
