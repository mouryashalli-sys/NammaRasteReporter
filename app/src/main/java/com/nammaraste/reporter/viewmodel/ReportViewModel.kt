package com.nammaraste.reporter.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.nammaraste.reporter.data.db.AppDatabase
import com.nammaraste.reporter.data.model.Report
import kotlinx.coroutines.launch

/**
 * ViewModel for managing report data across all screens.
 * Provides methods for CRUD operations, statistics, and search.
 */
class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val reportDao = AppDatabase.getDatabase(application).reportDao()

    // Insert result
    private val _insertResult = MutableLiveData<Boolean>()
    val insertResult: LiveData<Boolean> = _insertResult

    // Search result for track status
    private val _searchResult = MutableLiveData<Report?>()
    val searchResult: LiveData<Report?> = _searchResult

    // All reports list
    private val _allReports = MutableLiveData<List<Report>>()
    val allReports: LiveData<List<Report>> = _allReports

    // Statistics
    private val _totalCount = MutableLiveData<Int>()
    val totalCount: LiveData<Int> = _totalCount

    private val _pendingCount = MutableLiveData<Int>()
    val pendingCount: LiveData<Int> = _pendingCount

    private val _resolvedCount = MutableLiveData<Int>()
    val resolvedCount: LiveData<Int> = _resolvedCount

    /** Insert a new report into the database */
    fun insertReport(report: Report) {
        viewModelScope.launch {
            try {
                reportDao.insertReport(report)
                _insertResult.postValue(true)
            } catch (e: Exception) {
                _insertResult.postValue(false)
            }
        }
    }

    /** Search for a report by ticket ID */
    fun searchReport(ticketId: String) {
        viewModelScope.launch {
            try {
                val report = reportDao.getReportByTicketId(ticketId)
                _searchResult.postValue(report)
            } catch (e: Exception) {
                _searchResult.postValue(null)
            }
        }
    }

    /** Load all reports from database */
    fun loadAllReports() {
        viewModelScope.launch {
            try {
                val reports = reportDao.getAllReports()
                _allReports.postValue(reports)
            } catch (e: Exception) {
                _allReports.postValue(emptyList())
            }
        }
    }

    /** Load dashboard statistics */
    fun loadStatistics() {
        viewModelScope.launch {
            try {
                _totalCount.postValue(reportDao.getTotalReportCount())
                _pendingCount.postValue(reportDao.getReportCountByStatus("Pending"))
                _resolvedCount.postValue(reportDao.getReportCountByStatus("Resolved"))
            } catch (e: Exception) {
                _totalCount.postValue(0)
                _pendingCount.postValue(0)
                _resolvedCount.postValue(0)
            }
        }
    }

    /** Update the status of a report */
    fun updateReportStatus(ticketId: String, newStatus: String) {
        viewModelScope.launch {
            try {
                reportDao.updateReportStatus(ticketId, newStatus)
            } catch (e: Exception) {
                // Handle error silently
            }
        }
    }

    /**
     * Generate a unique ticket ID in format NR-XXXXXX
     */
    suspend fun generateUniqueTicketId(): String {
        var ticketId: String
        do {
            val randomNum = (100000..999999).random()
            ticketId = "NR-$randomNum"
        } while (reportDao.ticketExists(ticketId) > 0)
        return ticketId
    }
}
