package com.j0nathan550.lab3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.Track

class TrackAdapter(
    private var tracks: List<Track>,
    private val onTrackClick: (Track) -> Unit
) : RecyclerView.Adapter<TrackAdapter.VH>() {

    private var selectedId: Int = -1

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.track_title)
        val artist: TextView = view.findViewById(R.id.track_artist)
        val genre: TextView = view.findViewById(R.id.track_genre)
        val duration: TextView = view.findViewById(R.id.track_duration)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_track, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val track = tracks[position]
        holder.title.text = track.title
        holder.artist.text = "${track.artist} · ${track.album}"
        holder.genre.text = track.genre
        holder.duration.text = track.durationFormatted()
        holder.itemView.alpha = if (track.id == selectedId) 1f else 0.85f
        holder.itemView.setOnClickListener {
            selectedId = track.id
            notifyDataSetChanged()
            onTrackClick(track)
        }
    }

    override fun getItemCount() = tracks.size

    fun update(newTracks: List<Track>) {
        tracks = newTracks
        notifyDataSetChanged()
    }

    fun setSelected(trackId: Int) {
        selectedId = trackId
        notifyDataSetChanged()
    }
}
