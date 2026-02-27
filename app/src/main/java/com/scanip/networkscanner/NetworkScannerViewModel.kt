package com.scanip.networkscanner

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.Inet4Address
import java.net.NetworkInterface

class NetworkScannerViewModel(
    private val repository: NetworkScannerRepository = NetworkScannerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<ScanState>(ScanState.Idle)
    val uiState: StateFlow<ScanState> = _uiState.asStateFlow()

    private val _wifiSsid = MutableStateFlow("Bilinmiyor")
    val wifiSsid: StateFlow<String> = _wifiSsid.asStateFlow()

    private val _deviceIp = MutableStateFlow("Bulunamadı")
    val deviceIp: StateFlow<String> = _deviceIp.asStateFlow()

    private val _subnet = MutableStateFlow("Bulunamadı")
    val subnet: StateFlow<String> = _subnet.asStateFlow()

    private var isListening = false

    fun startNetworkListening(context: Context) {
        if (isListening) return
        isListening = true

        val appContext = context.applicationContext
        val connectivityManager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        refreshNetworkInfo(appContext)

        val networkRequest = android.net.NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()

        connectivityManager.registerNetworkCallback(networkRequest, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                refreshNetworkInfo(appContext)
            }

            override fun onCapabilitiesChanged(network: android.net.Network, networkCapabilities: NetworkCapabilities) {
                refreshNetworkInfo(appContext)
            }

            override fun onLost(network: android.net.Network) {
                _wifiSsid.value = "Bağlı Değil"
                _deviceIp.value = "Bulunamadı"
                _subnet.value = "Bulunamadı"
            }
        })
    }

    fun refreshNetworkInfo(context: Context) {
        _wifiSsid.value = getWifiSSID(context)
        val ip = getLocalIpAddress()
        _deviceIp.value = ip ?: "Bulunamadı"
        _subnet.value = if (ip != null) "${ip.substringBeforeLast(".")}.0" else "Bulunamadı"
    }

    fun startScan() {
        viewModelScope.launch {
            _uiState.value = ScanState.Scanning("Tarama başlatılıyor...", 0f)
            
            val results = repository.scanNetwork { percentage, ip ->
                // UI uzerinde anlik yuzde ve okunan IP bilgisini guncelle
                _uiState.value = ScanState.Scanning("$ip taranıyor...", percentage.toFloat())
            }
            
            _uiState.value = ScanState.Completed(results.sortedBy { it.lastDigit })
        }
    }

    fun resetScan() {
        _uiState.value = ScanState.Idle
    }

    suspend fun checkOpenPorts(ipAddress: String): List<Int> {
        return repository.scanPorts(ipAddress)
    }

    private fun getWifiSSID(context: Context): String {
        return try {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val info = wifiManager?.connectionInfo
            val ssid = info?.ssid
            
            if (ssid != null && ssid.length > 2 && ssid.startsWith("\"") && ssid.endsWith("\"")) {
                ssid.substring(1, ssid.length - 1)
            } else if (!ssid.isNullOrEmpty() && ssid != "<unknown ssid>") {
                ssid
            } else {
                "Bağlı Değil / İzin Yok"
            }
        } catch (e: Exception) {
            "Bilinmiyor"
        }
    }

    private fun getLocalIpAddress(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                for (inetAddress in intf.inetAddresses) {
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        return inetAddress.hostAddress
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return null
    }
}
