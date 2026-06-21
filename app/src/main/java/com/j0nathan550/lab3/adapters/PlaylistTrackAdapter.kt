package com.j0nathan550.lab3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.Track

class PlaylistTrackAdapter(
    private var tracks: List<Track>,
    private val onRemove: (Track) -> Unit,
    private val onPlay: (Track) -> Unit
) : RecyclerView.Adapter<PlaylistTrackAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.pl_track_title)
        val artist: TextView = view.findViewById(R.id.pl_track_artist)
        val remove: ImageButton = view.findViewById(R.id.btn_remove_from_playlist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_playlist_track, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val track = tracks[position]
        holder.title.text = track.title
        holder.artist.text = "${track.artist} · ${track.durationFormatted()}"
        holder.remove.setOnClickListener { onRemove(track) }
        holder.itemView.setOnClickListener { onPlay(track) }
    }

    override fun getItemCount() = tracks.size

    fun update(newTracks: List<Track>) {
        tracks = newTracks
        notifyDataSetChanged()
    }
}
