package com.example.aaostelemetrypractice.network

/**
 * Represents mobile carrier information (for cellular networks)
 */
data class Carrier(
    val id: Int = -1,
    val name: String? = null,
    val mobileCountryCode: String? = null,  // MCC
    val mobileNetworkCode: String? = null,  // MNC
    val isoCountryCode: String? = null      // ISO country code
)
