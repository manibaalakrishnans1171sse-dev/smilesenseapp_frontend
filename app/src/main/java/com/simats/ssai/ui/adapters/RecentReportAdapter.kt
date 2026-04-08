package com.simats.ssai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ssai.data.models.Report
import com.simats.ssai.databinding.ItemRecentReportBinding

class RecentReportAdapter(
    private val reports: List<Report>,
    private val onReportClick: (Report) -> Unit
) : RecyclerView.Adapter<RecentReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(val binding: ItemRecentReportBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemRecentReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]
        holder.binding.apply {
            tvReportTitle.text = report.title
            tvReportDate.text = report.date
            root.setOnClickListener { onReportClick(report) }
        }
    }

    override fun getItemCount() = reports.size
}