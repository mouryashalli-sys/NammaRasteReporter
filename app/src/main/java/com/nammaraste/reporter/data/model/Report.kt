package com.nammaraste.reporter.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a reported infrastructure issue.
 * Stores core report data including location, status, and image reference.
 */
@Entity(tableName = "reports")
data class Report(
    @PrimaryKey
    val ticketId: String,
    val issueType: String,
    val imagePath: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val status: String = "Pending",
    val severity: String = "Moderate",
    val userId: String = ""
)
