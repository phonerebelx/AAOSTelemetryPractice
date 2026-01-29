package com.example.aaostelemetrypractice.network


/**
 * Network change event
 */
data class NetworkChangeEvent(
    val previousNetwork: CurrentNetwork?,
    val currentNetwork: CurrentNetwork,
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Get event attributes
     */
    fun toAttributes(): Map<String, String> {
        val attributes = mutableMapOf<String, String>()

        // Status
        val status = if (currentNetwork.isAvailable()) "available" else "lost"
        attributes["network.status"] = status

        // Current network attributes
        attributes.putAll(currentNetwork.toAttributes())

        // Previous network type (if changed)
        previousNetwork?.let {
            if (it.state != currentNetwork.state) {
                attributes["previous.network.type"] = it.state.humanName
            }
        }

        return attributes
    }
}