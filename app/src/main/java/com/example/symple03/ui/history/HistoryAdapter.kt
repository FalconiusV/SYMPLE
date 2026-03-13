package com.example.symple03.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.symple03.R
import com.example.symple03.data.local.entity.MenstrualCycle
import com.example.symple03.databinding.ItemHistoryBinding
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class HistoryAdapter : ListAdapter<MenstrualCycle, HistoryAdapter.ViewHolder>(DiffCallback()) {

    private val displayFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale("id", "ID"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position), itemCount - position)
    }

    inner class ViewHolder(
        private val binding: ItemHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(cycle: MenstrualCycle, number: Int) {
            val context = binding.root.context
            binding.tvCycleNumber.text = context.getString(R.string.history_cycle_number, number)

            val startFormatted = formatDate(cycle.startDate)
            val endFormatted = cycle.endDate?.let { formatDate(it) }

            binding.tvCycleDates.text = if (endFormatted != null) {
                context.getString(R.string.history_date_range, startFormatted, endFormatted)
            } else {
                startFormatted
            }

            binding.tvCycleDuration.text = cycle.duration?.let {
                context.getString(R.string.history_duration, it)
            } ?: context.getString(R.string.history_ongoing)
        }

        private fun formatDate(dateStr: String): String {
            return try {
                val date = LocalDate.parse(dateStr)
                date.format(displayFormatter)
            } catch (e: Exception) {
                dateStr
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<MenstrualCycle>() {
        override fun areItemsTheSame(old: MenstrualCycle, new: MenstrualCycle) = old.id == new.id
        override fun areContentsTheSame(old: MenstrualCycle, new: MenstrualCycle) = old == new
    }
}
