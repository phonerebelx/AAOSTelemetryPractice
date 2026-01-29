package com.example.aaostelemetrypractice.network.provider

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.telephony.TelephonyManager
import android.util.Log
import androidx.annotation.RequiresPermission
import com.example.aaostelemetrypractice.network.Carrier
import com.example.aaostelemetrypractice.network.CurrentNetwork
import com.example.aaostelemetrypractice.network.NetworkState

/**
 * Provides information about the current network state
 *
 * HOW IT WORKS:
 * 1. Registers with Android's ConnectivityManager
 * 2. Listens for network changes
 * 3. Provides current network state on demand
 */
class CurrentNetworkProvider(private val context: Context) {

    private val connectivityManager: ConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val telephonyManager: TelephonyManager =
        context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

    private var currentNetwork: CurrentNetwork = detectCurrentNetwork()
    private val networkChangeListeners = mutableListOf<(CurrentNetwork) -> Unit>()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {

        override fun onAvailable(network: Network) {
            Log.d(TAG, "Network available: $network")
            updateCurrentNetwork()
        }

        override fun onLost(network: Network) {
            Log.d(TAG, "Network lost: $network")
            updateCurrentNetwork()
        }

        override fun onCapabilitiesChanged(
            network: Network,
            networkCapabilities: NetworkCapabilities
        ) {
            Log.d(TAG, "Network capabilities changed: $network")
            updateCurrentNetwork()
        }
    }

    /**
     * Start monitoring network changes
     */
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    fun startMonitoring() {
        val networkRequest = NetworkRequest.Builder().build()

        try {
            connectivityManager.registerNetworkCallback(networkRequest, networkCallback)
            Log.i(TAG, "Network monitoring started")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to register network callback", e)
        }
    }

    /**
     * Stop monitoring network changes
     */
    fun stopMonitoring() {
        try {
            connectivityManager.unregisterNetworkCallback(networkCallback)
            Log.i(TAG, "Network monitoring stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to unregister network callback", e)
        }
    }

    /**
     * Get the current network state
     */
    fun getCurrentNetwork(): CurrentNetwork {
        return currentNetwork
    }

    /**
     * Register a listener for network changes
     */
    fun addNetworkChangeListener(listener: (CurrentNetwork) -> Unit) {
        networkChangeListeners.add(listener)
    }

    /**
     * Update and notify about current network
     */
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    private fun updateCurrentNetwork() {
        val newNetwork = detectCurrentNetwork()

        if (newNetwork.state != currentNetwork.state ||
            newNetwork.subType != currentNetwork.subType) {

            Log.i(TAG, "Network changed: ${currentNetwork.state} -> ${newNetwork.state}")

            val previousNetwork = currentNetwork
            currentNetwork = newNetwork

            // Notify listeners
            networkChangeListeners.forEach { listener ->
                listener(currentNetwork)
            }
        }
    }

    /**
     * Detect the current network state
     */
    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    private fun detectCurrentNetwork(): CurrentNetwork {
        val activeNetwork = connectivityManager.activeNetwork

        if (activeNetwork == null) {
            Log.d(TAG, "No active network")
            return CurrentNetwork(state = NetworkState.NO_NETWORK_AVAILABLE)
        }

        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)

        if (capabilities == null) {
            Log.d(TAG, "No network capabilities")
            return CurrentNetwork(state = NetworkState.NO_NETWORK_AVAILABLE)
        }

        // Determine network type based on capabilities
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> {
                Log.d(TAG, "Network type: WiFi")
                CurrentNetwork(
                    state = NetworkState.TRANSPORT_WIFI
                )
            }

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> {
                Log.d(TAG, "Network type: Cellular")
                val carrier = getCarrierInfo()
                val subType = getCellularSubType()

                CurrentNetwork(
                    state = NetworkState.TRANSPORT_CELLULAR,
                    carrier = carrier,
                    subType = subType
                )
            }

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> {
                Log.d(TAG, "Network type: Ethernet")
                CurrentNetwork(
                    state = NetworkState.TRANSPORT_WIRED
                )
            }

            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> {
                Log.d(TAG, "Network type: VPN")
                CurrentNetwork(
                    state = NetworkState.TRANSPORT_VPN
                )
            }

            else -> {
                Log.d(TAG, "Network type: Unknown")
                CurrentNetwork(
                    state = NetworkState.TRANSPORT_UNKNOWN
                )
            }
        }
    }

    /**
     * Get cellular subtype (3G, 4G, 5G, LTE, etc.)
     */
    @RequiresPermission(Manifest.permission.READ_PHONE_STATE)
    private fun getCellularSubType(): String? {
        if (!hasReadPhoneStatePermission()) {
            Log.w(TAG, "READ_PHONE_STATE permission not granted, skipping cellular subtype")
            return null
        }

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                // Use TelephonyManager to get data network type
                when (telephonyManager.dataNetworkType) {
                    TelephonyManager.NETWORK_TYPE_GPRS,
                    TelephonyManager.NETWORK_TYPE_EDGE,
                    TelephonyManager.NETWORK_TYPE_CDMA,
                    TelephonyManager.NETWORK_TYPE_1xRTT,
                    TelephonyManager.NETWORK_TYPE_IDEN -> "2G"

                    TelephonyManager.NETWORK_TYPE_UMTS,
                    TelephonyManager.NETWORK_TYPE_EVDO_0,
                    TelephonyManager.NETWORK_TYPE_EVDO_A,
                    TelephonyManager.NETWORK_TYPE_HSDPA,
                    TelephonyManager.NETWORK_TYPE_HSUPA,
                    TelephonyManager.NETWORK_TYPE_HSPA,
                    TelephonyManager.NETWORK_TYPE_EVDO_B,
                    TelephonyManager.NETWORK_TYPE_EHRPD,
                    TelephonyManager.NETWORK_TYPE_HSPAP -> "3G"

                    TelephonyManager.NETWORK_TYPE_LTE -> "LTE"

                    TelephonyManager.NETWORK_TYPE_NR -> "5G"  // API 29+

                    else -> "Unknown"
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get cellular subtype", e)
            null
        }
    }

    /**
     * Get carrier information (for cellular networks)
     */
    private fun getCarrierInfo(): Carrier? {
        return try {
            val carrierName = telephonyManager.networkOperatorName
            val networkOperator = telephonyManager.networkOperator

            if (networkOperator.isNullOrEmpty() || networkOperator.length < 5) {
                null
            } else {
                val mcc = networkOperator.substring(0, 3)  // Mobile Country Code
                val mnc = networkOperator.substring(3)     // Mobile Network Code

                Carrier(
                    name = carrierName.takeIf { it.isNotEmpty() },
                    mobileCountryCode = mcc,
                    mobileNetworkCode = mnc,
                    isoCountryCode = telephonyManager.networkCountryIso
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get carrier info", e)
            null
        }
    }
    private fun hasReadPhoneStatePermission(): Boolean {
        return context.checkSelfPermission(
            Manifest.permission.READ_PHONE_STATE
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
    }
    companion object {
        private const val TAG = "CurrentNetworkProvider"
    }
}