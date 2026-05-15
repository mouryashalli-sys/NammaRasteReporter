package com.nammaraste.reporter.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.nammaraste.reporter.R
import com.nammaraste.reporter.databinding.ActivityTrackStatusBinding
import com.nammaraste.reporter.viewmodel.ReportViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen for tracking the status of a submitted report using its Ticket ID.
 * Displays report details with a colored status badge and View on Map option.
 */
class TrackStatusActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrackStatusBinding
    private lateinit var viewModel: ReportViewModel

    // Store current report data for map navigation
    private var currentLat: Double = 0.0
    private var currentLng: Double = 0.0
    private var currentTicketId: String = ""
    private var currentIssueType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrackStatusBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ReportViewModel::class.java]

        setupToolbar()
        setupClickListeners()
        observeResults()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupClickListeners() {
        binding.btnSearch.setOnClickListener {
            val ticketId = binding.etTicketId.text.toString().trim().uppercase(Locale.getDefault())
            if (ticketId.isEmpty()) {
                Toast.makeText(this, getString(R.string.enter_ticket_first), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            binding.tvError.visibility = View.GONE
            binding.cardResult.visibility = View.GONE
            viewModel.searchReport(ticketId)
        }

        // View on Map button — launches MapActivity with coordinates
        binding.btnViewOnMap.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java).apply {
                putExtra("LATITUDE", currentLat)
                putExtra("LONGITUDE", currentLng)
                putExtra("TICKET_ID", currentTicketId)
                putExtra("ISSUE_TYPE", currentIssueType)
            }
            startActivity(intent)
        }
    }

    private fun observeResults() {
        viewModel.searchResult.observe(this) { report ->
            if (report != null) {
                binding.cardResult.visibility = View.VISIBLE
                binding.tvError.visibility = View.GONE

                // Store data for map
                currentLat = report.latitude
                currentLng = report.longitude
                currentTicketId = report.ticketId
                currentIssueType = report.issueType

                binding.tvResultTicketId.text = "Ticket: ${report.ticketId}"
                binding.tvResultIssueType.text = "Issue: ${report.issueType}"
                binding.tvResultLocation.text = String.format(
                    Locale.US,
                    "📍 Location: %.6f, %.6f",
                    report.latitude,
                    report.longitude
                )

                val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                binding.tvResultTimestamp.text = "📅 ${dateFormat.format(Date(report.timestamp))}"

                // Apply colored status badge
                applyStatusBadge(report.status)

                // Load image preview with Glide (memory-safe)
                val imageFile = File(report.imagePath)
                if (imageFile.exists()) {
                    Glide.with(this)
                        .load(imageFile)
                        .centerCrop()
                        .placeholder(R.drawable.bg_image_placeholder)
                        .into(binding.imgPreview)
                }

            } else {
                binding.cardResult.visibility = View.GONE
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = getString(R.string.ticket_not_found)
            }
        }
    }

    /**
     * Apply colored background and text to the status badge based on status value.
     */
    private fun applyStatusBadge(status: String) {
        binding.tvResultStatus.text = status
        when (status) {
            "Pending" -> {
                binding.tvResultStatus.setTextColor(ContextCompat.getColor(this, R.color.status_pending))
                binding.tvResultStatus.setBackgroundResource(R.drawable.bg_status_pending)
            }
            "In Progress" -> {
                binding.tvResultStatus.setTextColor(ContextCompat.getColor(this, R.color.status_in_progress))
                binding.tvResultStatus.setBackgroundResource(R.drawable.bg_status_in_progress)
            }
            "Resolved" -> {
                binding.tvResultStatus.setTextColor(ContextCompat.getColor(this, R.color.status_resolved))
                binding.tvResultStatus.setBackgroundResource(R.drawable.bg_status_resolved)
            }
            else -> {
                binding.tvResultStatus.setTextColor(ContextCompat.getColor(this, R.color.status_pending))
                binding.tvResultStatus.setBackgroundResource(R.drawable.bg_status_pending)
            }
        }
    }
}
