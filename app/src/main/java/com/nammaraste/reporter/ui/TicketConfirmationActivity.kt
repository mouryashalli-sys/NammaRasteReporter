package com.nammaraste.reporter.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.nammaraste.reporter.R
import com.nammaraste.reporter.databinding.ActivityTicketConfirmationBinding

/**
 * Displays the confirmation screen after a report is submitted.
 * Shows ticket ID and provides quick actions to return home or copy ID.
 */
class TicketConfirmationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTicketConfirmationBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketConfirmationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val ticketId = intent.getStringExtra("TICKET_ID") ?: "NR-000000"
        val issueType = intent.getStringExtra("ISSUE_TYPE") ?: "Unknown"

        // Set ticket info
        binding.tvTicketId.text = ticketId
        binding.tvIssueType.text = issueType

        // Copy ticket ID to clipboard
        binding.btnCopyTicket.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Ticket ID", ticketId)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(this, getString(R.string.ticket_copied), Toast.LENGTH_SHORT).show()
        }

        // Go Home button
        binding.btnGoHome.setOnClickListener {
            navigateHome()
        }

        // Handle back press
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateHome()
            }
        })
    }

    private fun navigateHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}
