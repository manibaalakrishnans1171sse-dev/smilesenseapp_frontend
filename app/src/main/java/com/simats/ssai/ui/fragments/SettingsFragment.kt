package com.simats.ssai.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.simats.ssai.R
import com.simats.ssai.databinding.FragmentSettingsBinding
import com.simats.ssai.utils.SessionManager
import com.simats.ssai.data.api.RetrofitClient

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val sessionManager = SessionManager(requireContext())
        
        loadProfilePhoto(sessionManager)

        // Dynamic UI
        binding.apply {
            tvClinicianName.text = sessionManager.getUserName()
            tvClinicianEmail.text = sessionManager.getUserEmail()
            
            tvClinicName.text = sessionManager.getClinicName()

            // Toggles
            switchPushNotifications.isChecked = sessionManager.getPushNotificationsEnabled()
            switchAnalysisReminders.isChecked = sessionManager.getAnalysisRemindersEnabled()

            switchPushNotifications.setOnCheckedChangeListener { _, isChecked ->
                sessionManager.savePushNotificationsEnabled(isChecked)
                // TODO: Handle Push Notifications enable/disable
            }

            switchAnalysisReminders.setOnCheckedChangeListener { _, isChecked ->
                sessionManager.saveAnalysisRemindersEnabled(isChecked)
                if (isChecked) {
                    showDateTimePickerAndScheduleReminder()
                } else {
                    cancelReminder()
                }
            }
            
            // Help & Support
            btnFaq.setOnClickListener {
                findNavController().navigate(com.simats.ssai.R.id.action_settingsFragment_to_fAQFragment)
            }
            
            btnContactSupport.setOnClickListener {
                findNavController().navigate(com.simats.ssai.R.id.action_settingsFragment_to_contactSupportFragment)
            }

            btnLogout.setOnClickListener {
                sessionManager.clearSession()
                RetrofitClient.resetClient()
                findNavController().navigate(R.id.action_settingsFragment_to_loginFragment)
            }

            btnEditProfile.setOnClickListener {
                findNavController().navigate(R.id.action_settingsFragment_to_editProfileFragment)
            }
        }
    }

    private fun showDateTimePickerAndScheduleReminder() {
        val calendar = java.util.Calendar.getInstance()
        
        android.app.DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                calendar.set(java.util.Calendar.YEAR, year)
                calendar.set(java.util.Calendar.MONTH, month)
                calendar.set(java.util.Calendar.DAY_OF_MONTH, dayOfMonth)

                android.app.TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        calendar.set(java.util.Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(java.util.Calendar.MINUTE, minute)
                        calendar.set(java.util.Calendar.SECOND, 0)
                        
                        scheduleAlarm(calendar.timeInMillis)
                        android.widget.Toast.makeText(requireContext(), "Reminder scheduled!", android.widget.Toast.LENGTH_SHORT).show()
                    },
                    calendar.get(java.util.Calendar.HOUR_OF_DAY),
                    calendar.get(java.util.Calendar.MINUTE),
                    false
                ).show()
            },
            calendar.get(java.util.Calendar.YEAR),
            calendar.get(java.util.Calendar.MONTH),
            calendar.get(java.util.Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun scheduleAlarm(timeInMillis: Long) {
        val alarmManager = requireContext().getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
        val intent = android.content.Intent(requireContext(), com.simats.ssai.utils.ReminderReceiver::class.java)
        
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Request permission for Android 13+ Notifications
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    requireContext(),
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != android.content.pm.PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        try {
            alarmManager.setExactAndAllowWhileIdle(
                android.app.AlarmManager.RTC_WAKEUP,
                timeInMillis,
                pendingIntent
            )
        } catch (e: SecurityException) {
            android.widget.Toast.makeText(requireContext(), "Permission denied for exact alarms", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun cancelReminder() {
        val alarmManager = requireContext().getSystemService(android.content.Context.ALARM_SERVICE) as android.app.AlarmManager
        val intent = android.content.Intent(requireContext(), com.simats.ssai.utils.ReminderReceiver::class.java)
        val pendingIntent = android.app.PendingIntent.getBroadcast(
            requireContext(),
            0,
            intent,
            android.app.PendingIntent.FLAG_IMMUTABLE or android.app.PendingIntent.FLAG_UPDATE_CURRENT
        )
        alarmManager.cancel(pendingIntent)
        android.widget.Toast.makeText(requireContext(), "Reminders cancelled", android.widget.Toast.LENGTH_SHORT).show()
    }

    private fun loadProfilePhoto(sessionManager: SessionManager) {
        val photoUrl = sessionManager.getProfilePic()
        if (photoUrl != null) {
            val baseUrl = com.simats.ssai.data.api.RetrofitClient.BASE_URL.removeSuffix("/api/")
            val fullUrl = if (photoUrl.startsWith("http")) photoUrl else "$baseUrl/${photoUrl.removePrefix("/")}"
            
            val token = sessionManager.fetchAuthToken()
            val glideUrl = if (token != null) {
                com.bumptech.glide.load.model.GlideUrl(fullUrl, 
                    com.bumptech.glide.load.model.LazyHeaders.Builder()
                        .addHeader("Authorization", "Bearer $token")
                        .build())
            } else fullUrl

            com.bumptech.glide.Glide.with(this)
                .load(glideUrl)
                .placeholder(R.drawable.ic_profile)
                .error(R.drawable.ic_profile)
                .into(binding.ivDoctorPhoto)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}