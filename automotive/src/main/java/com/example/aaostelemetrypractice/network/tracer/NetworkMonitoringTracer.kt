package com.example.aaostelemetrypractice.network.tracer

import android.content.Context
import android.util.Log
import com.example.aaostelemetrypractice.network.CurrentNetwork
import com.example.aaostelemetrypractice.network.NetworkChangeEvent
import com.example.aaostelemetrypractice.network.provider.CurrentNetworkProvider


class NetworkMonitoringTracer(private val context: Context) {

    private val networkProvider = CurrentNetworkProvider(context)
    private var previousNetwork: CurrentNetwork? = null

    // Listeners that want to know about current network
    private val attributeProviders = mutableListOf<NetworkAttributeProvider>()

    /**
     * Install and start network monitoring
     */
    fun install() {
        Log.i(TAG, "Installing network monitoring...")

        // Get initial network state
        val initialNetwork = networkProvider.getCurrentNetwork()
        previousNetwork = initialNetwork

        // Emit initial network state
        emitNetworkChangeEvent(null, initialNetwork)

        // Listen for network changes
        networkProvider.addNetworkChangeListener { currentNetwork ->
            handleNetworkChange(currentNetwork)
        }

        // Start monitoring
        networkProvider.startMonitoring()

        Log.i(TAG, "Network monitoring installed. Current network: ${initialNetwork.state}")
    }

    /**
     * Stop network monitoring
     */
    fun stop() {
        networkProvider.stopMonitoring()
        Log.i(TAG, "Network monitoring stopped")
    }

    /**
     * Get current network state
     */
    fun getCurrentNetwork(): CurrentNetwork {
        return networkProvider.getCurrentNetwork()
    }

    /**
     * Register a network attribute provider
     * These providers will be notified when network changes
     */
    fun registerAttributeProvider(provider: NetworkAttributeProvider) {
        attributeProviders.add(provider)
    }

    /**
     * Handle network change
     */
    private fun handleNetworkChange(currentNetwork: CurrentNetwork) {
        Log.i(TAG, "Network changed: ${previousNetwork?.state} -> ${currentNetwork.state}")

        // Emit log event
        emitNetworkChangeEvent(previousNetwork, currentNetwork)

        // Notify attribute providers
        attributeProviders.forEach { provider ->
            provider.onNetworkChanged(currentNetwork)
        }

        // Update previous
        previousNetwork = currentNetwork
    }

    /**
     * Emit a network change log event
     */
    private fun emitNetworkChangeEvent(
        previousNetwork: CurrentNetwork?,
        currentNetwork: CurrentNetwork
    ) {
        val event = NetworkChangeEvent(
            previousNetwork = previousNetwork,
            currentNetwork = currentNetwork
        )

        // Create log record
        val logRecord = LogRecord(
            timestamp = event.timestamp,
            severity = "INFO",
            body = "Network changed to ${currentNetwork.state.humanName}",
            eventName = "network.change",
            attributes = event.toAttributes()
        )

        // Export the log record
        NetworkLogExporter.export(logRecord)

        Log.d(TAG, "Network change event emitted: ${event.toAttributes()}")
    }

    companion object {
        private const val TAG = "NetworkMonitoringTracer"
    }
}

/**
 * Interface for components that want to know about current network
 */
interface NetworkAttributeProvider {
    fun onNetworkChanged(network: CurrentNetwork)
}


/**
 * Provides current network attributes to spans
 * This can be used by Activity/Fragment/HTTP instrumentations
 */
object CurrentNetworkAttributes {
    private var currentNetwork: CurrentNetwork? = null

    /**
     * Update current network
     */
    fun updateNetwork(network: CurrentNetwork) {
        currentNetwork = network
    }

    /**
     * Get attributes to add to spans
     */
    fun getAttributes(): Map<String, String> {
        return currentNetwork?.toAttributes() ?: emptyMap()
    }
}

object NetworkLogExporter {

    fun export(logRecord: LogRecord) {
        // Log to Logcat
        android.util.Log.i("NetworkLog",
            "Event: ${logRecord.eventName}, Severity: ${logRecord.severity}")
        android.util.Log.i("NetworkLog",
            "Body: ${logRecord.body}")
        android.util.Log.i("NetworkLog",
            "Attributes: ${logRecord.attributes}")

        // TODO: Export to JSON file or HTTP endpoint
        // For now, just logging
    }
}

data class LogRecord(
    val timestamp: Long,
    val severity: String,
    val body: String,
    val eventName: String? = null,
    val attributes: Map<String, String> = emptyMap()
)