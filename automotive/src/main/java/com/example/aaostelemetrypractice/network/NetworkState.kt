package com.example.aaostelemetrypractice.network

/**
 * Represents the current network state
 */
enum class NetworkState(val humanName: String) {
    NO_NETWORK_AVAILABLE("unavailable"),
    TRANSPORT_CELLULAR("cell"),
    TRANSPORT_WIFI("wifi"),
    TRANSPORT_WIRED("wired"),
    TRANSPORT_VPN("vpn"),
    TRANSPORT_UNKNOWN("unknown")
}