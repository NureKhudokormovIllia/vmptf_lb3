package com.j0nathan550.lab3.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.model.AnalyticsSummary

class AnalyticsSummaryAdapter(
    private var items: List<AnalyticsSummary>
) : RecyclerView.Adapter<AnalyticsSummaryAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.analytics_track_title)
        val plays: TextView = view.findViewById(R.id.analytics_plays)
        val downloads: TextView = view.findViewById(R.id.analytics_downloads)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_analytics_summary, parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.title.text = item.trackTitle
        holder.plays.text = "▶ ${item.plays}"
        holder.downloads.text = "⬇ ${item.downloads}"
    }

    override fun getItemCount() = items.size

    fun update(newItems: List<AnalyticsSummary>) {
        items = newItems
        notifyDataSetChanged()
    }
}
