package com.example.aaostelemetrypractice.car.model

import com.example.aaostelemetrypractice.car.enum.Gear
import com.example.aaostelemetrypractice.car.enum.IgnitionState

/**
 * Represents the current state of the vehicle
 */data class VehicleState(
    val speed: Float? = null,              // km/h
    val gear: Gear? = null,                // Current gear
    val fuelLevel: Float? = null,          // Percentage (0-100)
    val parkingBrakeOn: Boolean? = null,   // Parking brake status
    val ignitionState: IgnitionState? = null,
    val odometer: Float? = null,           // Total km driven
    val dataSource: String = "unknown"     // "car_api", "gps", "mixed", "unknown"
) {
    /**
     * Convert to attributes map for spans
     */
    fun toAttributes(): Map<String, String> {
        val attrs = mutableMapOf<String, String>()

        speed?.let { attrs["vehicle.speed"] = String.format("%.1f", it) }
        gear?.let { attrs["vehicle.gear"] = it.name }
        fuelLevel?.let { attrs["vehicle.fuel.level"] = String.format("%.1f", it) }
        parkingBrakeOn?.let { attrs["vehicle.parking_brake"] = it.toString() }
        ignitionState?.let { attrs["vehicle.ignition"] = it.name }
        odometer?.let { attrs["vehicle.odometer"] = String.format("%.1f", it) }
        attrs["vehicle.data_source"] = dataSource

        // Derived attributes
        attrs["vehicle.parked"] = isParked().toString()
        attrs["vehicle.moving"] = isMoving().toString()

        return attrs
    }

    /**
     * Is vehicle parked?
     */
    fun isParked(): Boolean {
        return gear == Gear.PARK || (speed ?: 0f) < 1f
    }

    /**
     * Is vehicle moving?
     */
    fun isMoving(): Boolean {
        return (speed ?: 0f) > 1f
    }
}