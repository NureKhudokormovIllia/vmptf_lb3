package com.j0nathan550.lab3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.Review

class ReviewAdapter(
    private var reviews: List<Review>,
    private val currentUserId: Long,
    private val onDelete: (Review) -> Unit
) : RecyclerView.Adapter<ReviewAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val username: TextView = view.findViewById(R.id.review_username)
        val rating: TextView = view.findViewById(R.id.review_rating)
        val date: TextView = view.findViewById(R.id.review_date)
        val comment: TextView = view.findViewById(R.id.review_comment)
        val delete: ImageButton = view.findViewById(R.id.btn_delete_review)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_review, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val review = reviews[position]
        holder.username.text = review.username
        holder.rating.text = "★".repeat(review.rating)
        holder.date.text = review.dateFormatted()
        holder.comment.text = review.comment

        if (review.userId == currentUserId) {
            holder.delete.visibility = View.VISIBLE
            holder.delete.setOnClickListener { onDelete(review) }
        } else {
            holder.delete.visibility = View.GONE
        }
    }

    override fun getItemCount() = reviews.size

    fun update(newReviews: List<Review>) {
        reviews = newReviews
        notifyDataSetChanged()
    }
}
