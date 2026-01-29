package com.example.aaostelemetrypractice.car.listener

import android.car.Car
import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.content.Context
import android.util.Log

/**
 * Listens to Car property changes using callbacks (the correct way!)
 */

class CarPropertyListener(private val context: Context) {

    private var car: Car? = null
    private var carPropertyManager: CarPropertyManager? = null
    private var isInitialized = false

    // Current values (updated by callbacks)
    @Volatile private var currentSpeed: Float? = null
    @Volatile private var currentGear: Int? = null
    @Volatile private var currentFuel: Float? = null
    @Volatile private var currentParkingBrake: Boolean? = null
    @Volatile private var currentIgnition: Int? = null
    @Volatile private var currentOdometer: Float? = null

    // Callbacks for property changes
    private val propertyChangeListeners = mutableListOf<(String, Any?) -> Unit>()

    fun initialize() {
        try {
            car = Car.createCar(context)
            carPropertyManager = car?.getCarManager(Car.PROPERTY_SERVICE) as? CarPropertyManager

            if (carPropertyManager == null) {
                Log.w(TAG, "CarPropertyManager not available")
                return
            }

            // Register callbacks for all properties
            registerCallbacks()

            isInitialized = true
            Log.i(TAG, "Car Property Listener initialized with callbacks")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize Car Property Listener", e)
            isInitialized = false
        }
    }

    private fun registerCallbacks() {
        val manager = carPropertyManager ?: return

        try {
            // Speed callback (10 Hz update rate)
            manager.registerCallback(
                speedCallback,
                VehiclePropertyIds.PERF_VEHICLE_SPEED,
                10f
            )
            Log.i(TAG, "✓ Registered speed callback")
        } catch (e: Exception) {
            Log.w(TAG, "✗ Could not register speed callback: ${e.message}")
        }

        try {
            // Gear callback
            manager.registerCallback(
                gearCallback,
                VehiclePropertyIds.GEAR_SELECTION,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
            )
            Log.i(TAG, "✓ Registered gear callback")
        } catch (e: Exception) {
            Log.w(TAG, "✗ Could not register gear callback: ${e.message}")
        }

        try {
            // Fuel callback
            manager.registerCallback(
                fuelCallback,
                VehiclePropertyIds.FUEL_LEVEL,
                5f
            )
            Log.i(TAG, "✓ Registered fuel callback")
        } catch (e: Exception) {
            Log.w(TAG, "✗ Could not register fuel callback: ${e.message}")
        }

        try {
            // Parking brake callback
            manager.registerCallback(
                parkingBrakeCallback,
                VehiclePropertyIds.PARKING_BRAKE_ON,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
            )
            Log.i(TAG, "✓ Registered parking brake callback")
        } catch (e: Exception) {
            Log.w(TAG, "✗ Could not register parking brake callback: ${e.message}")
        }

        try {
            // Ignition callback
            manager.registerCallback(
                ignitionCallback,
                VehiclePropertyIds.IGNITION_STATE,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
            )
            Log.i(TAG, "✓ Registered ignition callback")
        } catch (e: Exception) {
            Log.w(TAG, "✗ Could not register ignition callback: ${e.message}")
        }

        try {
            // Odometer callback
            manager.registerCallback(
                odometerCallback,
                VehiclePropertyIds.PERF_ODOMETER,
                CarPropertyManager.SENSOR_RATE_ONCHANGE
            )
            Log.i(TAG, "✓ Registered odometer callback")
        } catch (e: Exception) {
            Log.w(TAG, "✗ Could not register odometer callback: ${e.message}")
        }
    }

    // Speed callback
    private val speedCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(property: CarPropertyValue<*>?) {
            val speedMps = property?.value as? Float
            currentSpeed = speedMps?.let { it * 3.6f } // Convert m/s to km/h
            Log.d(TAG, "Speed updated: $currentSpeed km/h")
            notifyListeners("speed", currentSpeed)
        }

        override fun onErrorEvent(propId: Int, areaId: Int) {
            Log.w(TAG, "Error reading speed property")
        }
    }

    // Gear callback
    private val gearCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(property: CarPropertyValue<*>?) {
            currentGear = property?.value as? Int
            Log.d(TAG, "Gear updated: $currentGear")
            notifyListeners("gear", currentGear)
        }

        override fun onErrorEvent(propId: Int, areaId: Int) {
            Log.w(TAG, "Error reading gear property")
        }
    }

    // Fuel callback
    private val fuelCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(property: CarPropertyValue<*>?) {
            currentFuel = property?.value as? Float
            Log.d(TAG, "Fuel updated: $currentFuel")
            notifyListeners("fuel", currentFuel)
        }

        override fun onErrorEvent(propId: Int, areaId: Int) {
            Log.w(TAG, "Error reading fuel property")
        }
    }

    // Parking brake callback
    private val parkingBrakeCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(property: CarPropertyValue<*>?) {
            Log.d(TAG, "Parking brake updated: ${property?.value.toString() ?: ""}")

            currentParkingBrake = property?.value as? Boolean
            notifyListeners("parkingBrake", currentParkingBrake)
        }

        override fun onErrorEvent(propId: Int, areaId: Int) {
            Log.w(TAG, "Error reading parking brake property")
        }
    }

    // Ignition callback
    private val ignitionCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(property: CarPropertyValue<*>?) {
            currentIgnition = property?.value as? Int
            Log.d(TAG, "Ignition updated: $currentIgnition")
            notifyListeners("ignition", currentIgnition)
        }

        override fun onErrorEvent(propId: Int, areaId: Int) {
            Log.w(TAG, "Error reading ignition property")
        }
    }

    // Odometer callback
    private val odometerCallback = object : CarPropertyManager.CarPropertyEventCallback {
        override fun onChangeEvent(property: CarPropertyValue<*>?) {

            Log.d(TAG, "Odometer value: ${property?.value.toString()}")
            currentOdometer = property?.value as? Float
            Log.d(TAG, "Odometer updated: $currentOdometer")
            notifyListeners("odometer", currentOdometer)
        }

        override fun onErrorEvent(propId: Int, areaId: Int) {
            Log.w(TAG, "Error reading odometer property")
        }
    }

    // Notify listeners of property changes
    private fun notifyListeners(propertyName: String, value: Any?) {
        propertyChangeListeners.forEach { it(propertyName, value) }
    }

    /**
     * Subscribe to property changes
     */
    fun onPropertyChange(listener: (String, Any?) -> Unit) {
        propertyChangeListeners.add(listener)
    }

    /**
     * Get current values
     */
    fun getSpeed(): Float? = currentSpeed
    fun getGear(): Int? = currentGear
    fun getFuel(): Float? = currentFuel
    fun getParkingBrake(): Boolean? = currentParkingBrake
    fun getIgnition(): Int? = currentIgnition
    fun getOdometer(): Float? = currentOdometer

    fun shutdown() {
        try {
            carPropertyManager?.apply {
                unregisterCallback(speedCallback)
                unregisterCallback(gearCallback)
                unregisterCallback(fuelCallback)
                unregisterCallback(parkingBrakeCallback)
                unregisterCallback(ignitionCallback)
                unregisterCallback(odometerCallback)
            }

            car?.disconnect()
            Log.i(TAG, "Car Property Listener shut down")
        } catch (e: Exception) {
            Log.w(TAG, "Error during shutdown", e)
        }
    }

    companion object {
        private const val TAG = "CarPropertyListener"
    }
}
