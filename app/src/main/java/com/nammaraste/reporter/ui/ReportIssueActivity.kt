package com.nammaraste.reporter.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.nammaraste.reporter.R
import com.nammaraste.reporter.data.model.Report
import com.nammaraste.reporter.databinding.ActivityReportIssueBinding
import com.nammaraste.reporter.viewmodel.ReportViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Screen for capturing photos and submitting infrastructure issue reports.
 * Integrates CameraX and GPS location.
 */
class ReportIssueActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportIssueBinding
    private lateinit var viewModel: ReportViewModel
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private var imageCapture: ImageCapture? = null
    private var capturedImagePath: String? = null
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null

    // Permission launcher for Camera + Location
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val locationGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false

        if (cameraGranted) {
            startCamera()
        } else {
            Toast.makeText(this, getString(R.string.camera_permission_required), Toast.LENGTH_LONG).show()
        }

        if (locationGranted) {
            fetchLocation()
        } else {
            Toast.makeText(this, getString(R.string.location_permission_required), Toast.LENGTH_LONG).show()
            binding.tvLocationStatus.text = getString(R.string.location_failed)
            binding.progressLocation.visibility = View.GONE
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportIssueBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ReportViewModel::class.java]
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupToolbar()
        setupIssueTypeDropdown()
        setupClickListeners()
        requestPermissions()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupIssueTypeDropdown() {
        val issueTypes = resources.getStringArray(R.array.issue_types)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, issueTypes)
        binding.spinnerIssueType.setAdapter(adapter)
    }

    private fun setupClickListeners() {
        binding.btnCapture.setOnClickListener { capturePhoto() }

        binding.btnRetake.setOnClickListener {
            capturedImagePath = null
            binding.imgCaptured.visibility = View.GONE
            binding.previewView.visibility = View.VISIBLE
            binding.captureOverlay.visibility = View.VISIBLE
            binding.btnRetake.visibility = View.GONE
            startCamera()
        }

        binding.btnSubmit.setOnClickListener { submitReport() }
    }

    private fun requestPermissions() {
        val permissions = arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        val needsPermission = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }

        if (needsPermission) {
            permissionLauncher.launch(permissions)
        } else {
            startCamera()
            fetchLocation()
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(binding.previewView.surfaceProvider)
                }

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to start camera: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun capturePhoto() {
        val imageCapture = imageCapture ?: return

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val imageFile = File(filesDir, "IMG_${timestamp}.jpg")

        val outputOptions = ImageCapture.OutputFileOptions.Builder(imageFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    capturedImagePath = imageFile.absolutePath
                    runOnUiThread {
                        Glide.with(this@ReportIssueActivity)
                            .load(imageFile)
                            .centerCrop()
                            .into(binding.imgCaptured)
                        binding.imgCaptured.visibility = View.VISIBLE
                        binding.previewView.visibility = View.GONE
                        binding.captureOverlay.visibility = View.GONE
                        binding.btnRetake.visibility = View.VISIBLE
                        Toast.makeText(this@ReportIssueActivity, "📸 Photo captured!", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(
                        this@ReportIssueActivity,
                        "Photo capture failed: ${exception.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    private fun fetchLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            binding.tvLocationStatus.text = getString(R.string.location_failed)
            binding.progressLocation.visibility = View.GONE
            return
        }

        binding.tvLocationStatus.text = getString(R.string.fetching_location)
        binding.progressLocation.visibility = View.VISIBLE

        val cancellationToken = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationToken.token
        ).addOnSuccessListener { location ->
            if (location != null) {
                currentLatitude = location.latitude
                currentLongitude = location.longitude
                binding.tvLocationStatus.text =
                    "${String.format(Locale.US, "%.6f", location.latitude)}, ${String.format(Locale.US, "%.6f", location.longitude)}"
                binding.progressLocation.visibility = View.GONE
            } else {
                fusedLocationClient.lastLocation.addOnSuccessListener { lastLoc ->
                    if (lastLoc != null) {
                        currentLatitude = lastLoc.latitude
                        currentLongitude = lastLoc.longitude
                        binding.tvLocationStatus.text =
                            "${String.format(Locale.US, "%.6f", lastLoc.latitude)}, ${String.format(Locale.US, "%.6f", lastLoc.longitude)}"
                    } else {
                        binding.tvLocationStatus.text = getString(R.string.location_failed)
                    }
                    binding.progressLocation.visibility = View.GONE
                }
            }
        }.addOnFailureListener {
            binding.tvLocationStatus.text = getString(R.string.location_failed)
            binding.progressLocation.visibility = View.GONE
        }
    }

    private fun submitReport() {
        if (capturedImagePath == null) {
            Toast.makeText(this, getString(R.string.photo_required), Toast.LENGTH_SHORT).show()
            return
        }

        val selectedIssue = binding.spinnerIssueType.text.toString()
        if (selectedIssue.isEmpty()) {
            Toast.makeText(this, getString(R.string.issue_type_required), Toast.LENGTH_SHORT).show()
            return
        }

        if (currentLatitude == null || currentLongitude == null) {
            Toast.makeText(this, getString(R.string.location_required), Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = getString(R.string.submitting)

        lifecycleScope.launch {
            val ticketId = viewModel.generateUniqueTicketId()

            val report = Report(
                ticketId = ticketId,
                issueType = selectedIssue,
                imagePath = capturedImagePath!!,
                latitude = currentLatitude!!,
                longitude = currentLongitude!!,
                timestamp = System.currentTimeMillis(),
                status = "Pending",
                severity = "Moderate" // Default severity
            )

            viewModel.insertReport(report)

            // Navigate to confirmation with basic data
            val intent = Intent(this@ReportIssueActivity, TicketConfirmationActivity::class.java).apply {
                putExtra("TICKET_ID", ticketId)
                putExtra("ISSUE_TYPE", selectedIssue)
            }
            startActivity(intent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}
