package com.nammaraste.reporter.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.nammaraste.reporter.R
import com.nammaraste.reporter.databinding.ActivityMapBinding
import java.util.Locale

/**
 * Displays the location of a reported issue on a Google Map.
 * Receives latitude, longitude, ticket ID, and issue type via intent extras.
 */
class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMapBinding

    private var latitude: Double = 0.0
    private var longitude: Double = 0.0
    private var ticketId: String = ""
    private var issueType: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        // Get data from intent
        latitude = intent.getDoubleExtra("LATITUDE", 0.0)
        longitude = intent.getDoubleExtra("LONGITUDE", 0.0)
        ticketId = intent.getStringExtra("TICKET_ID") ?: ""
        issueType = intent.getStringExtra("ISSUE_TYPE") ?: ""

        // Update UI
        binding.tvMapIssueType.text = "$issueType Issue"
        binding.tvMapLocation.text = String.format(Locale.US, "%.6f, %.6f", latitude, longitude)

        // Initialize map fragment
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        val issueLocation = LatLng(latitude, longitude)

        // Add marker at issue location with info
        googleMap.addMarker(
            MarkerOptions()
                .position(issueLocation)
                .title("$issueType Issue")
                .snippet("Ticket: $ticketId")
        )

        // Move camera to the marker with zoom
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(issueLocation, 16f))

        // Enable zoom controls
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMapToolbarEnabled = true
    }
}
