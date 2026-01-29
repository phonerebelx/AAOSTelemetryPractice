package com.example.aaostelemetrypractice.car.attributes

import com.example.aaostelemetrypractice.car.model.VehicleLocation
import com.example.aaostelemetrypractice.car.model.VehicleState

/**
 * Global provider of car context attributes
 * Similar to CurrentNetworkAttributes but for vehicle data
 */

object CarContextAttributes {

    private var vehicleState: VehicleState? = null
    private var vehicleLocation: VehicleLocation? = null

    /**
     * Update vehicle state
     */
    fun updateVehicleState(state: VehicleState) {
        vehicleState = state
    }

    /**
     * Update vehicle location
     */
    fun updateVehicleLocation(location: VehicleLocation) {
        vehicleLocation = location
    }

    /**
     * Get all car context attributes to add to spans
     */
    fun getAttributes(): Map<String, String> {
        val attributes = mutableMapOf<String, String>()

        // Add vehicle state attributes
        vehicleState?.toAttributes()?.let { attributes.putAll(it) }

        // Add location attributes
        vehicleLocation?.toAttributes()?.let { attributes.putAll(it) }

        return attributes
    }

    /**
     * Get just vehicle attributes
     */
    fun getVehicleAttributes(): Map<String, String> {
        return vehicleState?.toAttributes() ?: emptyMap()
    }

    /**
     * Get just location attributes
     */
    fun getLocationAttributes(): Map<String, String> {
        return vehicleLocation?.toAttributes() ?: emptyMap()
    }
}
