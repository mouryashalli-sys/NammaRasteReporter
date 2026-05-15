package com.nammaraste.reporter.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nammaraste.reporter.data.model.Report

@Dao
interface ReportDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: Report)

    @Query("SELECT * FROM reports WHERE ticketId = :ticketId LIMIT 1")
    suspend fun getReportByTicketId(ticketId: String): Report?

    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    suspend fun getAllReports(): List<Report>

    /** LiveData version for observing report list changes */
    @Query("SELECT * FROM reports ORDER BY timestamp DESC")
    fun getAllReportsLive(): LiveData<List<Report>>

    @Query("SELECT * FROM reports WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getReportsByUser(userId: String): List<Report>

    @Query("SELECT COUNT(*) FROM reports WHERE ticketId = :ticketId")
    suspend fun ticketExists(ticketId: String): Int

    /** Count queries for dashboard statistics */
    @Query("SELECT COUNT(*) FROM reports")
    suspend fun getTotalReportCount(): Int

    @Query("SELECT COUNT(*) FROM reports WHERE status = :status")
    suspend fun getReportCountByStatus(status: String): Int

    /** Update the status of a report */
    @Query("UPDATE reports SET status = :status WHERE ticketId = :ticketId")
    suspend fun updateReportStatus(ticketId: String, status: String)
}
