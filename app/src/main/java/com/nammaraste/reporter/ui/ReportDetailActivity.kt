package com.nammaraste.reporter.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.nammaraste.reporter.R
import com.nammaraste.reporter.databinding.ActivityReportDetailBinding
import com.nammaraste.reporter.viewmodel.ReportViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full detail screen for a specific report.
 * Shows image, all report data, and map navigation.
 */
class ReportDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportDetailBinding
    private lateinit var viewModel: ReportViewModel

    private var reportLat: Double = 0.0
    private var reportLng: Double = 0.0
    private var reportTicketId: String = ""
    private var reportIssueType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ReportViewModel::class.java]

        binding.toolbar.setNavigationOnClickListener { finish() }

        val ticketId = intent.getStringExtra("TICKET_ID") ?: ""
        loadReport(ticketId)

        binding.btnViewOnMap.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java).apply {
                putExtra("LATITUDE", reportLat)
                putExtra("LONGITUDE", reportLng)
                putExtra("TICKET_ID", reportTicketId)
                putExtra("ISSUE_TYPE", reportIssueType)
            }
            startActivity(intent)
        }
    }

    private fun loadReport(ticketId: String) {
        viewModel.searchReport(ticketId)
        viewModel.searchResult.observe(this) { report ->
            if (report == null) return@observe

            reportLat = report.latitude
            reportLng = report.longitude
            reportTicketId = report.ticketId
            reportIssueType = report.issueType

            binding.tvTicketId.text = report.ticketId
            binding.tvIssueType.text = report.issueType

            binding.tvLocation.text = String.format(
                Locale.US, "%.6f, %.6f",
                report.latitude, report.longitude
            )

            val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            binding.tvTimestamp.text = dateFormat.format(Date(report.timestamp))

            // Status badge
            binding.tvStatus.text = report.status
            when (report.status) {
                "Pending" -> {
                    binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_pending))
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
                }
                "In Progress" -> {
                    binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress))
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_in_progress)
                }
                "Resolved" -> {
                    binding.tvStatus.setTextColor(ContextCompat.getColor(this, R.color.status_resolved))
                    binding.tvStatus.setBackgroundResource(R.drawable.bg_status_resolved)
                }
            }

            // Load image with Glide
            val imageFile = File(report.imagePath)
            if (imageFile.exists()) {
                Glide.with(this)
                    .load(imageFile)
                    .centerCrop()
                    .placeholder(R.drawable.bg_image_placeholder)
                    .into(binding.imgReport)
            }
        }
    }
}
