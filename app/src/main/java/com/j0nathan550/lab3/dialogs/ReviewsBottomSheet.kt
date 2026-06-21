package com.j0nathan550.lab3.dialogs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.NumberPicker
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.adapters.ReviewAdapter
import com.j0nathan550.lab3.model.Track
import kotlinx.coroutines.launch

class ReviewsBottomSheet : BottomSheetDialogFragment() {

    private lateinit var track: Track
    private lateinit var adapter: ReviewAdapter

    companion object {
        fun newInstance(track: Track): ReviewsBottomSheet {
            return ReviewsBottomSheet().apply {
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
        inflater.inflate(R.layout.dialog_reviews, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val user = DataManager.getCurrentUser()
        val titleText = view.findViewById<TextView>(R.id.reviews_track_title)
        val avgText = view.findViewById<TextView>(R.id.reviews_avg)
        val recycler = view.findViewById<RecyclerView>(R.id.reviews_recycler)
        val noReviews = view.findViewById<TextView>(R.id.no_reviews_text)
        val reviewForm = view.findViewById<View>(R.id.review_form)
        val commentInput = view.findViewById<EditText>(R.id.review_comment_input)
        val ratingPicker = view.findViewById<NumberPicker>(R.id.rating_picker)
        val btnSubmit = view.findViewById<MaterialButton>(R.id.btn_submit_review)

        titleText.text = "${track.title} — ${track.artist}"

        ratingPicker.minValue = 1
        ratingPicker.maxValue = 5
        ratingPicker.value = 5

        if (user == null) reviewForm.visibility = View.GONE

        adapter = ReviewAdapter(
            emptyList(),
            currentUserId = user?.id ?: -1L,
            onDelete = { review ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        DataManager.deleteReview(review.id)
                        loadReviews(avgText, noReviews)
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Помилка видалення", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        btnSubmit.setOnClickListener {
            val comment = commentInput.text.toString().trim()
            if (comment.isEmpty()) {
                Toast.makeText(requireContext(), "Введіть текст відгуку", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    DataManager.addReview(track.id, user!!.id, user.username, ratingPicker.value, comment)
                    commentInput.setText("")
                    loadReviews(avgText, noReviews)
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Помилка збереження відгуку", Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch { loadReviews(avgText, noReviews) }
    }

    private suspend fun loadReviews(avgText: TextView, noReviews: TextView) {
        try {
            val reviews = DataManager.fetchReviews(track.id)
            adapter.update(reviews)
            noReviews.visibility = if (reviews.isEmpty()) View.VISIBLE else View.GONE
            val avg = if (reviews.isEmpty()) "—" else String.format("%.1f", reviews.map { it.rating }.average())
            avgText.text = "★ $avg (${reviews.size})"
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Не вдалося завантажити відгуки", Toast.LENGTH_SHORT).show()
        }
    }
}
