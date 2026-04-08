package com.simats.ssai.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.simats.ssai.data.models.Patient
import com.simats.ssai.databinding.ItemPatientBinding

class PatientAdapter(
    private var patients: List<Patient>,
    private val onPatientClick: (Patient) -> Unit
) : RecyclerView.Adapter<PatientAdapter.PatientViewHolder>() {

    private var fullPatientsList: List<Patient> = patients

    class PatientViewHolder(val binding: ItemPatientBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientViewHolder {
        val binding = ItemPatientBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PatientViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PatientViewHolder, position: Int) {
        val patient = patients[position]
        holder.binding.apply {
            tvPatientName.text = patient.name
            tvPatientId.text = "ID: ${patient.id ?: "N/A"}"
            tvLastVisit.text = "Last visit: ${patient.lastVisited ?: patient.createdAt ?: "Today"}"
            badgeStatus.text = patient.status ?: "Active"
            
            root.setOnClickListener { onPatientClick(patient) }
        }
    }

    fun updateData(newPatients: List<Patient>) {
        fullPatientsList = newPatients
        patients = newPatients
        notifyDataSetChanged()
    }

    fun filter(query: String): Int {
        patients = if (query.isEmpty()) {
            fullPatientsList
        } else {
            fullPatientsList.filter { 
                it.name?.contains(query, ignoreCase = true) == true || 
                it.id?.toString()?.contains(query) == true 
            }
        }
        notifyDataSetChanged()
        return patients.size
    }

    override fun getItemCount() = patients.size
}