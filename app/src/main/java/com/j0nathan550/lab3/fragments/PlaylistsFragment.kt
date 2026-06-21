package com.j0nathan550.lab3.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.adapters.PlaylistAdapter
import com.j0nathan550.lab3.dialogs.PlayerBottomSheet
import kotlinx.coroutines.launch

class PlaylistsFragment : Fragment() {

    private lateinit var adapter: PlaylistAdapter
    private lateinit var noPlaylistsText: TextView

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_playlists, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.playlists_recycler)
        noPlaylistsText = view.findViewById(R.id.no_playlists_text)
        val nameInput = view.findViewById<EditText>(R.id.playlist_name_input)
        val btnCreate = view.findViewById<MaterialButton>(R.id.btn_create_playlist)

        adapter = PlaylistAdapter(
            playlists = emptyList(),
            onDelete = { pl ->
                AlertDialog.Builder(requireContext())
                    .setTitle(getString(R.string.playlist_delete_confirm))
                    .setMessage(pl.name)
                    .setPositiveButton("Так") { _, _ ->
                        viewLifecycleOwner.lifecycleScope.launch {
                            try {
                                DataManager.deletePlaylist(pl.id)
                                refreshPlaylists()
                            } catch (e: Exception) {
                                Toast.makeText(requireContext(), "Помилка видалення", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    .setNegativeButton("Ні", null)
                    .show()
            },
            onPlayTrack = { track ->
                PlayerBottomSheet.newInstance(track).show(parentFragmentManager, "player")
            },
            onRemoveTrack = { playlistId, trackId ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        DataManager.removeTrackFromPlaylist(playlistId, trackId)
                        refreshPlaylists()
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Помилка видалення треку", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        btnCreate.setOnClickListener {
            val name = nameInput.text.toString().trim()
            if (name.isEmpty()) {
                Toast.makeText(requireContext(), "Введіть назву плейлиста", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    DataManager.createPlaylist(name)
                    nameInput.setText("")
                    refreshPlaylists()
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Помилка створення плейлиста", Toast.LENGTH_SHORT).show()
                }
            }
        }

        nameInput.setOnEditorActionListener { _, _, _ ->
            btnCreate.performClick()
            true
        }

        refreshPlaylists()
    }

    private fun refreshPlaylists() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val playlists = DataManager.fetchPlaylists()
                adapter.update(playlists)
                noPlaylistsText.visibility = if (playlists.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Не вдалося завантажити плейлисти", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
