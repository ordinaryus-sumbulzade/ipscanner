package com.scanip.networkscanner

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetAddress
import java.net.NetworkInterface

class NetworkScannerRepository {
    suspend fun scanNetwork(onProgress: (Int, String) -> Unit): List<IpInfo> = withContext(Dispatchers.IO) {
        val subnet = getLocalSubnet() ?: return@withContext emptyList()
        var completedScans = 0

        val deferredResults = (0..255).map { index ->
            async {
                val ip = "$subnet.$index"
                val result = checkIpActive(ip, index)
                
                // Atomik olmayan basit bir sayacimiz var ama Coroutine yapisi geregi senkronize edilmeli
                // Hiz icin UI tarafinda % uzerinden gidiyoruz.
                completedScans++
                val percentage = (completedScans / 256f) * 100f
                onProgress(percentage.toInt(), ip)
                
                result
            }
        }
        deferredResults.awaitAll()
    }

    private suspend fun checkIpActive(ipAddress: String, index: Int): IpInfo = withContext(Dispatchers.IO) {
        var isActive = false
        var hostname: String? = null
        var pingTimeMs: Long? = null
        var macAddress: String? = null
        var deviceVendor: String? = null

        try {
            val startTime = System.currentTimeMillis()
            val process = Runtime.getRuntime().exec("/system/bin/ping -c 1 -W 1 $ipAddress")
            val exitValue = process.waitFor()
            isActive = (exitValue == 0)

            if (isActive) {
                pingTimeMs = System.currentTimeMillis() - startTime
                val inetAddress = InetAddress.getByName(ipAddress)
                val resolvedHost = inetAddress.canonicalHostName
                if (resolvedHost != ipAddress) {
                    hostname = resolvedHost
                }
                
                macAddress = getMacFromArpCache(ipAddress)
                deviceVendor = getVendorFromMac(macAddress)
            }
        } catch (e: Exception) {
            isActive = false
        }

        IpInfo(ipAddress, index, isActive, hostname, pingTimeMs, macAddress, deviceVendor, null)
    }

    suspend fun scanPorts(ipAddress: String): List<Int> = withContext(Dispatchers.IO) {
        val commonPorts = listOf(21, 22, 23, 25, 53, 80, 110, 135, 137, 138, 139, 443, 445, 1433, 3306, 3389, 8080, 8443)
        val openPorts = mutableListOf<Int>()

        val deferredScans = commonPorts.map { port ->
            async {
                try {
                    val socket = java.net.Socket()
                    socket.connect(java.net.InetSocketAddress(ipAddress, port), 500)
                    socket.close()
                    port
                } catch (e: Exception) {
                    null
                }
            }
        }

        deferredScans.awaitAll().filterNotNull().forEach { openPorts.add(it) }
        openPorts.sorted()
    }

    private fun getMacFromArpCache(ipAddress: String): String? {
        var mac: String? = null
        try {
            val file = java.io.File("/proc/net/arp")
            if (file.exists() && file.canRead()) {
                val lines = file.readLines()
                for (line in lines) {
                    val parts = line.split("\\s+".toRegex())
                    if (parts.size >= 4 && parts[0] == ipAddress) {
                        val hwAddr = parts[3]
                        if (hwAddr != "00:00:00:00:00:00") {
                            mac = hwAddr.uppercase()
                        }
                        break
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return mac
    }

    private fun getVendorFromMac(macAddress: String?): String? {
        if (macAddress == null || macAddress.length < 8) return null
        
        val oui = macAddress.substring(0, 8).replace(":", "").uppercase()
        // Kapsamlı olmayan ama en yaygın markaları içeren basit bir liste
        return when (oui) {
            "001CD8", "001422", "001E52", "002312", "002500", "0026B0", "002608", "00602F", "008865", "00A0C6", "04F7E4", "08F69C", "0C4DE9", "0C84DC", "0CD40E", "102ADA", "1040F3", "104938", "10A5D0", "14109F", "14205E", "148F21", "14CDBA", "18002D", "182032", "18AF61", "18EE69", "18F643", "1C36BB", "1C5C12", "1CC1F3", "20107A", "20A2E4", "20AB37", "20C9D0", "241EBC", "24418C", "24A87D", "24C696", "24E314", "24F677", "283A4D" -> "Apple Inc."
            "B427B9", "9CBD3B", "3C46D8", "6A8FD5" -> "Apple"
            "000000", "00E083", "00F620", "04D6AA", "0821EF", "083E8E", "0CD40E", "10DF4F" -> "Samsung Electronics"
            "DC0398", "BCEF8C", "A09F22", "FC8F90" -> "Samsung"
            "001E10", "14109F" -> "Xiaomi"
            "000E04", "001E10", "DCDF75", "1048B1", "E8088B" -> "Huawei"
            "042211", "000E84", "00508D", "001C62" -> "Sony"
            "C8D3A3", "F4DD9E" -> "D-Link"
            "00904C", "000C43", "00223F" -> "Cisco"
            "B40E22", "6038E0" -> "TP-Link"
            "4CDA63" -> "Asustek"
            "B4B024" -> "Intel"
            "708DE1", "1CA532", "6CCA08" -> "HP"
            "A4B197", "40E230", "E4115B", "F0B3EC" -> "Intel"
            // Devam edilebilir
            else -> null
        }
    }

    private fun getLocalSubnet(): String? {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                for (inetAddress in intf.inetAddresses) {
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        val ip = inetAddress.hostAddress
                        return ip?.substringBeforeLast(".")
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return null
    }
}
