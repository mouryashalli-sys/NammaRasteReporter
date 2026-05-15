package com.nammaraste.reporter.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.nammaraste.reporter.R
import com.nammaraste.reporter.data.model.Report
import com.nammaraste.reporter.databinding.ItemReportBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView adapter for displaying a list of reports.
 * Each item shows a thumbnail, ticket ID, issue type, date, and status badge.
 */
class ReportsAdapter(
    private var reports: List<Report>,
    private val onItemClick: (Report) -> Unit
) : RecyclerView.Adapter<ReportsAdapter.ReportViewHolder>() {

    inner class ReportViewHolder(val binding: ItemReportBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = ItemReportBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReportViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]
        val context = holder.itemView.context

        holder.binding.tvTicketId.text = report.ticketId
        holder.binding.tvIssueType.text = report.issueType

        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        holder.binding.tvDate.text = dateFormat.format(Date(report.timestamp))

        // Load image thumbnail using Glide for memory-safe loading
        val imageFile = File(report.imagePath)
        if (imageFile.exists()) {
            Glide.with(context)
                .load(imageFile)
                .transform(CenterCrop(), RoundedCorners(24))
                .placeholder(R.drawable.bg_image_placeholder)
                .into(holder.binding.imgReportThumb)
        }

        // Apply colored status badge
        holder.binding.tvStatus.text = report.status
        when (report.status) {
            "Pending" -> {
                holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending))
                holder.binding.tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
            }
            "In Progress" -> {
                holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_in_progress))
                holder.binding.tvStatus.setBackgroundResource(R.drawable.bg_status_in_progress)
            }
            "Resolved" -> {
                holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_resolved))
                holder.binding.tvStatus.setBackgroundResource(R.drawable.bg_status_resolved)
            }
            else -> {
                holder.binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_pending))
                holder.binding.tvStatus.setBackgroundResource(R.drawable.bg_status_pending)
            }
        }

        holder.itemView.setOnClickListener { onItemClick(report) }
    }

    override fun getItemCount(): Int = reports.size

    fun updateReports(newReports: List<Report>) {
        reports = newReports
        notifyDataSetChanged()
    }
}
