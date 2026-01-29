// File: app/src/main/java/com/example/aaostelemetry/MyApplication.kt

package com.example.aaostelemetry

import android.app.Application
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.example.aaostelemetrypractice.CallbackRegisteration.ActivityLifecycleTracer
import com.example.aaostelemetrypractice.car.attributes.CarContextAttributes
import com.example.aaostelemetrypractice.car.provider.CarPropertyProvider
import com.example.aaostelemetrypractice.car.provider.LocationProvider
import com.example.aaostelemetrypractice.car.telemetry.CarTelemetryEmitter
import com.example.aaostelemetrypractice.core.json.EnhancedSpanExporter
import com.example.aaostelemetrypractice.network.CurrentNetwork
import com.example.aaostelemetrypractice.network.tracer.CurrentNetworkAttributes
import com.example.aaostelemetrypractice.network.tracer.NetworkAttributeProvider
import com.example.aaostelemetrypractice.network.tracer.NetworkMonitoringTracer



class MyApplication : Application() {

    private lateinit var activityTracer: ActivityLifecycleTracer
    private lateinit var networkTracer: NetworkMonitoringTracer
    private lateinit var carPropertyProvider: CarPropertyProvider
    private lateinit var locationProvider: LocationProvider
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()

        Log.i(TAG, "AAOS Application starting...")
        Log.i(TAG, "Running on Android Automotive OS")

        // CAR PROPERTY PROVIDER
        // -------------------------
        carPropertyProvider = CarPropertyProvider(this)
        carPropertyProvider.initialize()

        // -------------------------
        // LOCATION PROVIDER
        // -------------------------
        locationProvider = LocationProvider(this)
        locationProvider.startLocationUpdates()

        // -------------------------
        // START POLLING VEHICLE DATA
        // -------------------------
        startCarTelemetryLoop()


        // STEP 1: Initialize JSON exporter
        EnhancedSpanExporter.initialize(this)
        Log.i(TAG, "JSON exporter initialized")

        // STEP 2: Initialize network monitoring
        networkTracer = NetworkMonitoringTracer(this)

        networkTracer.registerAttributeProvider(object : NetworkAttributeProvider {
            override fun onNetworkChanged(network: CurrentNetwork) {
                CurrentNetworkAttributes.updateNetwork(network)

                Log.i(TAG,
                    "AAOS Network changed to: ${network.state.humanName}" +
                            (network.subType?.let { " ($it)" } ?: ""))
            }
        })

        networkTracer.install()
        CurrentNetworkAttributes.updateNetwork(networkTracer.getCurrentNetwork())

        // STEP 3: Install activity lifecycle tracer
        activityTracer = ActivityLifecycleTracer()
        activityTracer.install(this)


        //Call car telemetry after 5 second
        handler.post(snapshotRunnable)


        Log.i(TAG, "AAOS Telemetry installed!")
        Log.i(TAG, "Current network: ${networkTracer.getCurrentNetwork().state}")
        Log.i(TAG, "All spans will include network information")
    }

    override fun onTerminate() {
        super.onTerminate()
        networkTracer.stop()
    }

    private fun startCarTelemetryLoop() {
        val handler = android.os.Handler(mainLooper)

        val runnable = object : Runnable {
            override fun run() {

                // 1️⃣ Read vehicle state
                val vehicleState = carPropertyProvider.getVehicleState()
                CarContextAttributes.updateVehicleState(vehicleState)

                Log.d(TAG, "VehicleState updated: $vehicleState")

                // 2️⃣ Read location
                locationProvider.getCurrentLocation()?.let {
                    CarContextAttributes.updateVehicleLocation(it)
                    Log.d(TAG, "VehicleLocation updated: $it")
                }

                // Repeat every 1 second
                handler.postDelayed(this, 1000)
            }
        }

        handler.post(runnable)
    }

    private val snapshotRunnable = object : Runnable {
        override fun run() {

            val hasVehicleData = CarContextAttributes
                .getVehicleAttributes()
                .isNotEmpty()

            if (hasVehicleData) {
                CarTelemetryEmitter.emitSnapshot(reason = "periodic")
            } else {
                Log.d(TAG, "Skipping snapshot – no vehicle data yet")
            }

            handler.postDelayed(this, 60_000)
        }
    }

    companion object {
        private const val TAG = "AAOS_Application"
    }
}


