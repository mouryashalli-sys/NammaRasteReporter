package com.nammaraste.reporter.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.nammaraste.reporter.databinding.ActivityHomeBinding
import com.nammaraste.reporter.viewmodel.ReportViewModel

/**
 * Home screen with quick stats and navigation to all app features.
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var viewModel: ReportViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ReportViewModel::class.java]

        setupClickListeners()
        observeStatistics()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadStatistics()
    }

    private fun setupClickListeners() {
        val navigateToReport = {
            startActivity(Intent(this, ReportIssueActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        binding.btnReportIssue.setOnClickListener { navigateToReport() }
        binding.fabReport.setOnClickListener { navigateToReport() }

        binding.btnTrackStatus.setOnClickListener {
            startActivity(Intent(this, TrackStatusActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        binding.btnMyReports.setOnClickListener {
            startActivity(Intent(this, MyReportsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }

        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }

    private fun observeStatistics() {
        viewModel.totalCount.observe(this) { count ->
            binding.tvStatTotal.text = count.toString()
        }

        viewModel.pendingCount.observe(this) { count ->
            binding.tvStatPending.text = count.toString()
        }

        viewModel.resolvedCount.observe(this) { count ->
            binding.tvStatResolved.text = count.toString()
        }
    }
}
