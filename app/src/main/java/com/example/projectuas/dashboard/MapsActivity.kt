package com.example.projectuas.dashboard

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.projectuas.R
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import kotlin.random.Random

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val LOCATION_PERMISSION_REQUEST_CODE = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)

        // Setup Header Back Button
        val btnBack = findViewById<android.widget.ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        if (checkPermission()) {
            enableMyLocation()
        } else {
            requestPermission()
        }
    }

    private fun checkPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun requestPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    private fun enableMyLocation() {
        if (checkPermission()) {
            mMap.isMyLocationEnabled = true
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    val userLatLng = LatLng(location.latitude, location.longitude)
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 15f))
                    
                    // Generate dynamic markers around user
                    generateNearbyPsychologists(userLatLng)
                } else {
                    // Fallback to Jakarta if location is null (e.g. GPS off)
                    val jakarta = LatLng(-6.175392, 106.827153)
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(jakarta, 13f))
                    Toast.makeText(this, "Lokasi tidak ditemukan, menampilkan Jakarta", Toast.LENGTH_SHORT).show()
                    generateNearbyPsychologists(jakarta)
                }
            }
        }
    }

    private fun generateNearbyPsychologists(center: LatLng) {
        val names = listOf(
            "Dr. Budi Santoso, S.Psi", "Klinik Anak Ceria", "Rumah Psikologi Bunda", 
            "Layanan Konseling Keluarga", "Pusat Tumbuh Kembang"
        )
        
        for (i in names.indices) {
            // Generate random offset within ~1km
            val latOffset = (Random.nextDouble() - 0.5) / 50.0 // approx +/- 0.01 deg
            val lngOffset = (Random.nextDouble() - 0.5) / 50.0
            
            val position = LatLng(center.latitude + latOffset, center.longitude + lngOffset)
            
            mMap.addMarker(MarkerOptions()
                .position(position)
                .title(names[i])
                .snippet("Jarak Dekat")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)))
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation()
            } else {
                Toast.makeText(this, "Izin lokasi diperlukan untuk fitur ini", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
