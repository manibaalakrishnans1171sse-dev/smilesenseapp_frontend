package com.simats.ssai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ssai.data.models.ReportDto
import com.simats.ssai.databinding.ItemTimelineSessionBinding

class TimelineAdapter(private var reports: List<ReportDto>, private val onReportClick: (ReportDto) -> Unit) :
    RecyclerView.Adapter<TimelineAdapter.TimelineViewHolder>() {

    class TimelineViewHolder(val binding: ItemTimelineSessionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimelineViewHolder {
        val binding = ItemTimelineSessionBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TimelineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TimelineViewHolder, position: Int) {
        val report = reports[position]
        holder.binding.apply {
            tvSessionTitle.text = "Smile Analysis #${report.analysis_id}"
            tvSessionDate.text = report.created_at
            badgeStatus.text = "Complete"
            tvAnalysisNote.text = "Report ID: ${report.id}"
            progressSymmetry.progress = 100 // Default for completed
            tvProgressValue.text = "100%"
            
            root.setOnClickListener { onReportClick(report) }
        }
    }

    fun updateData(newReports: List<ReportDto>) {
        reports = newReports
        notifyDataSetChanged()
    }

    override fun getItemCount() = reports.size
}