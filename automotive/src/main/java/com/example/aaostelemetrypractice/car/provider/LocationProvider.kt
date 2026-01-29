package com.example.aaostelemetrypractice.car.provider

// File: app/src/main/java/com/example/aaostelemetry/telemetry/car/LocationProvider.kt

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import androidx.core.app.ActivityCompat
import com.example.aaostelemetrypractice.car.model.VehicleLocation
/**
 * Provides GPS location data
 */
class LocationProvider(private val context: Context) : LocationListener {

    private val locationManager: LocationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private var currentLocation: VehicleLocation? = null

    /**
     * Start location updates
     */
    fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Location permission not granted")
            return
        }

        try {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000L,  // 1 second interval
                1f,     // 1 meter minimum distance
                this
            )

            // Get last known location
            val lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            lastLocation?.let { onLocationChanged(it) }

            Log.i(TAG, "Location updates started")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start location updates", e)
        }
    }

    /**
     * Stop location updates
     */
    fun stopLocationUpdates() {
        try {
            locationManager.removeUpdates(this)
            Log.i(TAG, "Location updates stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping location updates", e)
        }
    }

    /**
     * Get current location
     */
    fun getCurrentLocation(): VehicleLocation? {
        return currentLocation
    }

    override fun onLocationChanged(location: Location) {
        currentLocation = VehicleLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            altitude = location.altitude,
            speed = location.speed,
            bearing = location.bearing,
            accuracy = location.accuracy
        )

        Log.d(TAG, "Location updated: ${location.latitude}, ${location.longitude}")
    }

    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
        // Deprecated but required for interface
    }

    override fun onProviderEnabled(provider: String) {
        Log.i(TAG, "Location provider enabled: $provider")
    }

    override fun onProviderDisabled(provider: String) {
        Log.w(TAG, "Location provider disabled: $provider")
    }

    companion object {
        private const val TAG = "LocationProvider"
    }
}

