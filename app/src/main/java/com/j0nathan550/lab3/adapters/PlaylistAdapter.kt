package com.j0nathan550.lab3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.Playlist
import com.j0nathan550.lab3.model.Track

class PlaylistAdapter(
    private var playlists: List<Playlist>,
    private val onDelete: (Playlist) -> Unit,
    private val onPlayTrack: (Track) -> Unit,
    private val onRemoveTrack: (playlistId: Long, trackId: Int) -> Unit
) : RecyclerView.Adapter<PlaylistAdapter.VH>() {

    private val expandedIds = mutableSetOf<Long>()

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.playlist_name)
        val count: TextView = view.findViewById(R.id.playlist_track_count)
        val expand: ImageButton = view.findViewById(R.id.btn_expand)
        val delete: ImageButton = view.findViewById(R.id.btn_delete_playlist)
        val tracksRecycler: RecyclerView = view.findViewById(R.id.playlist_tracks_recycler)
        val emptyText: TextView = view.findViewById(R.id.playlist_empty_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_playlist, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val pl = playlists[position]
        holder.name.text = pl.name
        holder.count.text = "${pl.trackIds.size} треків"

        val isExpanded = expandedIds.contains(pl.id)
        holder.tracksRecycler.visibility = if (isExpanded) View.VISIBLE else View.GONE
        holder.emptyText.visibility = View.GONE

        holder.expand.setOnClickListener {
            if (expandedIds.contains(pl.id)) expandedIds.remove(pl.id)
            else expandedIds.add(pl.id)
            notifyItemChanged(position)
        }

        holder.delete.setOnClickListener { onDelete(pl) }

        if (isExpanded) {
            val tracks = DataManager.getTracksForPlaylist(pl)
            if (tracks.isEmpty()) {
                holder.tracksRecycler.visibility = View.GONE
                holder.emptyText.visibility = View.VISIBLE
            } else {
                holder.emptyText.visibility = View.GONE
                holder.tracksRecycler.visibility = View.VISIBLE
                holder.tracksRecycler.layoutManager = LinearLayoutManager(holder.itemView.context)
                holder.tracksRecycler.adapter = PlaylistTrackAdapter(
                    tracks,
                    onRemove = { track -> onRemoveTrack(pl.id, track.id) },
                    onPlay = { track -> onPlayTrack(track) }
                )
            }
        }
    }

    override fun getItemCount() = playlists.size

    fun update(newPlaylists: List<Playlist>) {
        playlists = newPlaylists
        notifyDataSetChanged()
    }
}
