package com.j0nathan550.lab3.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.j0nathan550.lab3.DataManager
import com.j0nathan550.lab3.R
import com.j0nathan550.lab3.adapters.AnalyticsSummaryAdapter
import kotlinx.coroutines.launch

class AdminFragment : Fragment() {

    private lateinit var summaryAdapter: AnalyticsSummaryAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_admin, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val summaryRecycler = view.findViewById<RecyclerView>(R.id.analytics_summary_recycler)
        val eventsContainer = view.findViewById<LinearLayout>(R.id.analytics_events_container)
        val emptyText = view.findViewById<TextView>(R.id.analytics_empty)

        summaryAdapter = AnalyticsSummaryAdapter(emptyList())
        summaryRecycler.layoutManager = LinearLayoutManager(requireContext())
        summaryRecycler.adapter = summaryAdapter
        summaryRecycler.isNestedScrollingEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val summary = DataManager.fetchAnalyticsSummary()
                summaryAdapter.update(summary)

                val events = DataManager.fetchAnalyticsEvents().takeLast(20).reversed()
                eventsContainer.removeAllViews()

                if (events.isEmpty()) {
                    emptyText.visibility = View.VISIBLE
                } else {
                    emptyText.visibility = View.GONE
                    events.forEach { event ->
                        val tv = TextView(requireContext())
                        val icon = if (event.type == "play") "▶" else "⬇"
                        val date = event.timestamp.take(10)
                        tv.text = "$icon ${event.username}: ${event.trackTitle}  ·  $date"
                        tv.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
                        tv.textSize = 13f
                        val pad = (8 * resources.displayMetrics.density).toInt()
                        tv.setPadding(0, pad, 0, pad)
                        eventsContainer.addView(tv)
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Помилка завантаження аналітики: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
