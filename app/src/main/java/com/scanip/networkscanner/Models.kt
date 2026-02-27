package com.scanip.networkscanner

data class IpInfo(
    val ipAddress: String,
    val lastDigit: Int,
    val isActive: Boolean,
    val hostname: String? = null,
    val pingTimeMs: Long? = null,
    val macAddress: String? = null,
    val deviceVendor: String? = null,
    val openPorts: List<Int>? = null
)

sealed class ScanState {
    object Idle : ScanState()
    data class Scanning(val progressText: String, val progressPercentage: Float) : ScanState()
    data class Completed(val results: List<IpInfo>) : ScanState()
}
