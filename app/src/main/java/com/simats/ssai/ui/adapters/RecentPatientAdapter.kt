package com.simats.ssai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ssai.data.models.Patient
import com.simats.ssai.databinding.ItemRecentPatientBinding

class RecentPatientAdapter(
    private var patients: List<Patient>,
    private val onPatientClick: (Patient) -> Unit
) : RecyclerView.Adapter<RecentPatientAdapter.RecentPatientViewHolder>() {

    class RecentPatientViewHolder(val binding: ItemRecentPatientBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecentPatientViewHolder {
        val binding = ItemRecentPatientBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecentPatientViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecentPatientViewHolder, position: Int) {
        val patient = patients[position]
        holder.binding.apply {
            tvPatientName.text = patient.name
            tvLastAnalysis.text = "Last visited: ${patient.lastVisited ?: "Recently"}"
            
            root.setOnClickListener { onPatientClick(patient) }
        }
    }

    fun updateData(newPatients: List<Patient>) {
        patients = newPatients
        notifyDataSetChanged()
    }

    override fun getItemCount() = patients.size
}