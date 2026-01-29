package com.example.aaostelemetrypractice.car.model

/**
 * Location data
 */
data class VehicleLocation(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val altitude: Double? = null,
    val speed: Float? = null,      // Speed from GPS (m/s)
    val bearing: Float? = null,    // Direction (degrees)
    val accuracy: Float? = null    // Accuracy (meters)
) {
    /**
     * Convert to attributes map
     */
    fun toAttributes(): Map<String, String> {
        val attrs = mutableMapOf<String, String>()

        latitude?.let { attrs["location.latitude"] = String.format("%.6f", it) }
        longitude?.let { attrs["location.longitude"] = String.format("%.6f", it) }
        altitude?.let { attrs["location.altitude"] = String.format("%.1f", it) }
        speed?.let { attrs["location.speed"] = String.format("%.1f", it) }
        bearing?.let { attrs["location.bearing"] = String.format("%.1f", it) }
        accuracy?.let { attrs["location.accuracy"] = String.format("%.1f", it) }

        return attrs
    }
}