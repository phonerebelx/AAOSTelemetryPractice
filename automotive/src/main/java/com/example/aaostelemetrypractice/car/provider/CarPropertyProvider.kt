// File: car/provider/CarPropertyProvider.kt

package com.example.aaostelemetrypractice.car.provider

import android.content.Context
import android.util.Log
import com.example.aaostelemetrypractice.car.enum.Gear
import com.example.aaostelemetrypractice.car.enum.IgnitionState
import com.example.aaostelemetrypractice.car.listener.CarPropertyListener
import com.example.aaostelemetrypractice.car.model.VehicleState

/**
 * Provides vehicle property data using CarPropertyListener (callback-based)
 */

class CarPropertyProvider(context: Context) {

    private val carPropertyListener = CarPropertyListener(context)

    fun initialize() {
        carPropertyListener.initialize()

        // Subscribe to property changes and update CarContextAttributes automatically
        carPropertyListener.onPropertyChange { propertyName, value ->
            Log.d(TAG, "Property changed: $propertyName = $value")
            // You can update CarContextAttributes here in real-time if needed
        }
    }

    /**
     * Get current vehicle state from real-time callbacks
     */
    fun getVehicleState(): VehicleState {
        val speed = carPropertyListener.getSpeed()
        val gearValue = carPropertyListener.getGear()
        val fuel = carPropertyListener.getFuel()
        val parkingBrakeValue = carPropertyListener.getParkingBrake()
        val ignitionValue = carPropertyListener.getIgnition()
        val odometer = carPropertyListener.getOdometer()

        // Convert gear
        val gear = gearValue?.let {
            when (it) {
                1 -> Gear.NEUTRAL
                2 -> Gear.REVERSE
                4 -> Gear.PARK
                8 -> Gear.DRIVE
                else -> Gear.UNKNOWN
            }
        }
        // Convert parking brake
        val parkingBrake = parkingBrakeValue?.let { it == true }

        // Convert ignition
        val ignition = ignitionValue?.let {
            when (it) {
                0 -> IgnitionState.OFF
                1 -> IgnitionState.ACC
                2 -> IgnitionState.ON
                3 -> IgnitionState.START
                else -> IgnitionState.UNKNOWN
            }
        }

        Log.d(TAG, "Current state: speed=$speed, gear=$gear, fuel=$fuel")

        return VehicleState(
            speed = speed,
            gear = gear,
            fuelLevel = fuel,
            parkingBrakeOn = parkingBrake,
            ignitionState = ignition,
            odometer = odometer
        )
    }

    fun shutdown() {
        carPropertyListener.shutdown()
    }

    companion object {
        private const val TAG = "CarPropertyProvider"
    }
}
