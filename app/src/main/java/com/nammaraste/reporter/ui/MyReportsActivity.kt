package com.nammaraste.reporter.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammaraste.reporter.databinding.ActivityMyReportsBinding
import com.nammaraste.reporter.ui.adapter.ReportsAdapter
import com.nammaraste.reporter.viewmodel.ReportViewModel

/**
 * Screen displaying all submitted reports in a RecyclerView.
 * Includes status filtering via chips.
 */
class MyReportsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyReportsBinding
    private lateinit var viewModel: ReportViewModel
    private lateinit var adapter: ReportsAdapter
    private var currentFilter: String = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyReportsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ReportViewModel::class.java]

        binding.toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        setupFilters()
        observeReports()
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadAllReports()
    }

    private fun setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isEmpty()) {
                binding.chipAll.isChecked = true
                return@setOnCheckedStateChangeListener
            }
            
            val checkedId = checkedIds.first()
            currentFilter = when (checkedId) {
                binding.chipPending.id -> "Pending"
                binding.chipInProgress.id -> "In Progress"
                binding.chipResolved.id -> "Resolved"
                else -> "All"
            }
            
            // Re-apply filter on current data
            viewModel.allReports.value?.let { applyFilter(it) }
        }
    }

    private fun setupRecyclerView() {
        adapter = ReportsAdapter(emptyList()) { report ->
            val intent = Intent(this, ReportDetailActivity::class.java).apply {
                putExtra("TICKET_ID", report.ticketId)
            }
            startActivity(intent)
        }
        binding.rvReports.layoutManager = LinearLayoutManager(this)
        binding.rvReports.adapter = adapter
    }

    private fun observeReports() {
        viewModel.allReports.observe(this) { reports ->
            if (reports != null) {
                applyFilter(reports)
            }
        }
    }
    
    private fun applyFilter(allReports: List<com.nammaraste.reporter.data.model.Report>) {
        val filteredList = if (currentFilter == "All") {
            allReports
        } else {
            allReports.filter { it.status == currentFilter }
        }
        
        if (filteredList.isEmpty()) {
            binding.emptyStateView.visibility = View.VISIBLE
            binding.rvReports.visibility = View.GONE
        } else {
            binding.emptyStateView.visibility = View.GONE
            binding.rvReports.visibility = View.VISIBLE
            adapter.updateReports(filteredList)
        }
    }
}
