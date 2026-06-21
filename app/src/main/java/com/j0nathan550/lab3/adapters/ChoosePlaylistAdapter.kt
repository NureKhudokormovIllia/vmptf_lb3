package com.j0nathan550.lab3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.Playlist

class ChoosePlaylistAdapter(
    private val playlists: List<Playlist>,
    private val onChoose: (Playlist) -> Unit
) : RecyclerView.Adapter<ChoosePlaylistAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.choose_playlist_name)
        val count: TextView = view.findViewById(R.id.choose_playlist_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_playlist_choose, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val pl = playlists[position]
        holder.name.text = pl.name
        holder.count.text = "${pl.trackIds.size} треків"
        holder.itemView.setOnClickListener { onChoose(pl) }
    }

    override fun getItemCount() = playlists.size
}
