package com.oppo.dynamicisland.providers.tools

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.TrafficStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class NetworkSpeedState(
    val compactText: String = "0K",
    val detailedText: String = "Wi-Fi • 0 KB/s",
    val transportLabel: String = "Wi-Fi",
    val isConnected: Boolean = true
) {
    fun formatCompact(): String = compactText
    fun formatDetailed(): String = detailedText
}

/**
 * Ultra-low-power network speed monitor (v2.0.0):
 * - Caches Wi-Fi / 5G transport passively via NetworkCallback (no repeated ConnectivityManager IPC!).
 * - Adaptive polling interval (1500ms-3000ms based on PowerMode & whether panel is expanded).
 * - Only emits when formatted text actually changes -> ZERO idle recompositions at 0K!
 * - Stops immediately when screen turns off or not visible.
 */
class NetworkSpeedMonitor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var pollJob: Job? = null
    private var intervalMs: Long = 2500L
    private var callbackRegistered = false

    @Volatile
    private var cachedTransportLabel: String = "Wi-Fi"

    @Volatile
    private var cachedConnected: Boolean = true

    private val _speedState = MutableStateFlow(NetworkSpeedState())
    val speedState: StateFlow<NetworkSpeedState> = _speedState.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            refreshTransportOnce()
        }

        override fun onLost(network: Network) {
            refreshTransportOnce()
        }

        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
            updateFromCaps(caps)
        }
    }

    fun configure(active: Boolean, pollIntervalMs: Long = 2500L) {
        intervalMs = pollIntervalMs.coerceIn(1000L, 5000L)
        if (active) {
            registerNetworkCallbackIfNeeded()
            startIfNeeded()
        } else {
            stop()
            unregisterNetworkCallbackIfNeeded()
        }
    }

    private fun startIfNeeded() {
        if (pollJob?.isActive == true) return
        pollJob = scope.launch {
            refreshTransportOnce()
            var lastTotal = readTotalBytes()
            var lastTimeMs = System.currentTimeMillis()
            emitIfChanged(0L)

            while (isActive) {
                delay(intervalMs)
                val nowMs = System.currentTimeMillis()
                val nowBytes = readTotalBytes()
                val dtMs = (nowMs - lastTimeMs).coerceAtLeast(1L)
                val deltaBytes = (nowBytes - lastTotal).coerceAtLeast(0L)
                val bps = (deltaBytes * 1000L) / dtMs
                lastTotal = nowBytes
                lastTimeMs = nowMs
                emitIfChanged(bps)
            }
        }
    }

    private fun stop() {
        pollJob?.cancel()
        pollJob = null
    }

    private fun emitIfChanged(bps: Long) {
        val connected = cachedConnected
        val transport = cachedTransportLabel
        val compact = if (!connected) {
            "Off"
        } else when {
            bps >= 1_048_576L -> String.format(java.util.Locale.US, "%.1fM", bps / 1_048_576f)
            bps >= 1_024L -> "${bps / 1_024L}K"
            else -> "0K"
        }
        val detailed = if (!connected) {
            "Offline"
        } else {
            val speed = when {
                bps >= 1_048_576L -> String.format(java.util.Locale.US, "%.1f MB/s", bps / 1_048_576f)
                bps >= 1_024L -> "${bps / 1_024L} KB/s"
                else -> "0 KB/s"
            }
            "$transport • $speed"
        }

        val next = NetworkSpeedState(
            compactText = compact,
            detailedText = detailed,
            transportLabel = transport,
            isConnected = connected
        )
        if (_speedState.value != next) {
            _speedState.value = next
        }
    }

    private fun registerNetworkCallbackIfNeeded() {
        if (callbackRegistered) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        try {
            cm.registerDefaultNetworkCallback(networkCallback)
            callbackRegistered = true
        } catch (_: Exception) {
        }
    }

    private fun unregisterNetworkCallbackIfNeeded() {
        if (!callbackRegistered) return
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        try {
            cm.unregisterNetworkCallback(networkCallback)
        } catch (_: Exception) {
        }
        callbackRegistered = false
    }

    private fun refreshTransportOnce() {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val net = cm.activeNetwork
        val caps = net?.let { cm.getNetworkCapabilities(it) }
        if (caps == null) {
            cachedConnected = false
            cachedTransportLabel = "Off"
        } else {
            updateFromCaps(caps)
        }
    }

    private fun updateFromCaps(caps: NetworkCapabilities) {
        cachedConnected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        cachedTransportLabel = when {
            !cachedConnected -> "Off"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "5G"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "LAN"
            else -> "Net"
        }
    }

    private fun readTotalBytes(): Long {
        val rx = TrafficStats.getTotalRxBytes()
        val tx = TrafficStats.getTotalTxBytes()
        if (rx == TrafficStats.UNSUPPORTED.toLong() || tx == TrafficStats.UNSUPPORTED.toLong()) {
            return 0L
        }
        return (rx + tx).coerceAtLeast(0L)
    }
}
