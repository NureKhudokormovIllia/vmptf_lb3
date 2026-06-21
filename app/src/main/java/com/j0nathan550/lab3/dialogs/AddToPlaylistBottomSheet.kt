package com.j0nathan550.lab3.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.adapters.ChoosePlaylistAdapter
import com.j0nathan550.lab3.model.Track
import kotlinx.coroutines.launch

class AddToPlaylistBottomSheet : BottomSheetDialogFragment() {

    private lateinit var track: Track

    companion object {
        fun newInstance(track: Track): AddToPlaylistBottomSheet {
            return AddToPlaylistBottomSheet().apply {
                arguments = Bundle().apply {
                    putInt("id", track.id)
                    putString("title", track.title)
                    putString("artist", track.artist)
                    putString("album", track.album)
                    putString("genre", track.genre)
                    putInt("duration", track.duration)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val args = requireArguments()
        track = Track(
            args.getInt("id"),
            args.getString("title")!!,
            args.getString("artist")!!,
            args.getString("album")!!,
            args.getString("genre")!!,
            args.getInt("duration")
        )
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.dialog_add_to_playlist, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.add_to_playlist_recycler)
        val noHint = view.findViewById<TextView>(R.id.no_playlists_hint)

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val playlists = DataManager.fetchPlaylists()
                if (playlists.isEmpty()) {
                    noHint.visibility = View.VISIBLE
                    recycler.visibility = View.GONE
                    return@launch
                }
                recycler.layoutManager = LinearLayoutManager(requireContext())
                recycler.adapter = ChoosePlaylistAdapter(playlists) { playlist ->
                    viewLifecycleOwner.lifecycleScope.launch {
                        val added = DataManager.addTrackToPlaylist(playlist.id, track.id)
                        val msg = if (added) getString(R.string.track_added_to_playlist) else "Трек вже є в плейлисті"
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                        dismiss()
                    }
                }
            } catch (e: Exception) {
                noHint.text = "Не вдалося завантажити плейлисти"
                noHint.visibility = View.VISIBLE
                recycler.visibility = View.GONE
            }
        }
    }
}
