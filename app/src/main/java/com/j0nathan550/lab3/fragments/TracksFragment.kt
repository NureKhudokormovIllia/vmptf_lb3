package com.j0nathan550.lab3.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.j0nathan550.lab3.ApiClient
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.adapters.TrackAdapter
import com.j0nathan550.lab3.dialogs.PlayerBottomSheet
import kotlinx.coroutines.launch

class TracksFragment : Fragment() {

    private lateinit var adapter: TrackAdapter
    private lateinit var noTracksText: TextView
    private lateinit var chipGroup: ChipGroup
    private var selectedGenre = ""
    private var searchQuery = ""

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_tracks, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recycler = view.findViewById<RecyclerView>(R.id.tracks_recycler)
        noTracksText = view.findViewById(R.id.no_tracks_text)
        val searchInput = view.findViewById<EditText>(R.id.search_input)
        chipGroup = view.findViewById(R.id.genre_chips)

        adapter = TrackAdapter(emptyList()) { track ->
            PlayerBottomSheet.newInstance(track).show(parentFragmentManager, "player")
        }
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString() ?: ""
                refreshTracks()
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                Toast.makeText(requireContext(), "Підключення до ${ApiClient.BASE_URL}...", Toast.LENGTH_SHORT).show()
                DataManager.fetchTracks()
                setupGenreChips()
                refreshTracks()
            } catch (e: Exception) {
                val detail = e.message ?: e.javaClass.simpleName
                Toast.makeText(requireContext(), "Помилка: $detail\n${ApiClient.BASE_URL}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun setupGenreChips() {
        chipGroup.removeAllViews()

        val allChip = Chip(requireContext()).apply {
            text = getString(R.string.genre_all)
            isCheckable = true
            isChecked = true
        }
        chipGroup.addView(allChip)

        DataManager.genres.forEach { genre ->
            chipGroup.addView(Chip(requireContext()).apply {
                text = genre
                isCheckable = true
            })
        }

        chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            selectedGenre = if (checkedIds.isEmpty()) ""
            else {
                val chip = group.findViewById<Chip>(checkedIds[0])
                if (chip?.text == getString(R.string.genre_all)) "" else chip?.text?.toString() ?: ""
            }
            refreshTracks()
        }
    }

    private fun refreshTracks() {
        val tracks = DataManager.filterTracks(searchQuery, selectedGenre)
        adapter.update(tracks)
        noTracksText.visibility = if (tracks.isEmpty()) View.VISIBLE else View.GONE
    }
}
