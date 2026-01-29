package com.example.aaostelemetrypractice.network


/**
 * Represents the current network connection
 */
data class CurrentNetwork(
    val state: NetworkState,
    val carrier: Carrier? = null,
    val subType: String? = null  // "LTE", "5G", "3G", etc.
) {
    /**
     * Get network attributes as a map
     */
    fun toAttributes(): Map<String, String> {
        val attributes = mutableMapOf<String, String>()

        // Network type
        attributes["network.connection.type"] = state.humanName

        // Network subtype (for cellular)
        subType?.let {
            attributes["network.connection.subtype"] = it
        }

        // Carrier information (for cellular)
        carrier?.let {
            it.name?.let { name ->
                attributes["network.carrier.name"] = name
            }
            it.mobileCountryCode?.let { mcc ->
                attributes["network.carrier.mcc"] = mcc
            }
            it.mobileNetworkCode?.let { mnc ->
                attributes["network.carrier.mnc"] = mnc
            }
            it.isoCountryCode?.let { icc ->
                attributes["network.carrier.icc"] = icc
            }
        }

        return attributes
    }

    /**
     * Check if network is available
     */
    fun isAvailable(): Boolean {
        return state != NetworkState.NO_NETWORK_AVAILABLE
    }
}
