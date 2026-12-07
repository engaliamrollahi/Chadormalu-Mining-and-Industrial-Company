package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val TAG = "VpnStatusMonitor"

data class VpnMonitorState(
  val hasBaseInternet: Boolean = false,
  val isVpnActive: Boolean = false,
  val transportLabelFa: String = "نامشخص",
  val transportLabelEn: String = "Unknown",
)

/**
 * Monitors primary network internet connectivity and VPN tunnel status separately
 * using two isolated `ConnectivityManager.NetworkCallback` registrations.
 */
class VpnStatusMonitor(context: Context) {
  private val cm =
    context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

  private val _state = MutableStateFlow(computeSnapshot())
  val state: StateFlow<VpnMonitorState> = _state.asStateFlow()

  private var registered = false

  private val baseCallback =
    object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) = refresh()
      override fun onLost(network: Network) = refresh()
      override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refresh()
    }

  private val vpnCallback =
    object : ConnectivityManager.NetworkCallback() {
      override fun onAvailable(network: Network) = refresh()
      override fun onLost(network: Network) = refresh()
      override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refresh()
    }

  fun start() {
    val manager = cm ?: return
    if (registered) {
      refresh()
      return
    }
    runCatching {
      val baseReq =
        NetworkRequest.Builder()
          .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
          .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
          .build()
      manager.registerNetworkCallback(baseReq, baseCallback)

      val vpnReq =
        NetworkRequest.Builder()
          .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
          .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
          .build()
      manager.registerNetworkCallback(vpnReq, vpnCallback)
      registered = true
    }.onFailure {
      Log.w(TAG, "Unable to register dual network callbacks", it)
    }
    refresh()
  }

  fun stop() {
    val manager = cm ?: return
    if (!registered) return
    runCatching { manager.unregisterNetworkCallback(baseCallback) }
    runCatching { manager.unregisterNetworkCallback(vpnCallback) }
    registered = false
  }

  fun refresh() {
    _state.value = computeSnapshot()
  }

  @Suppress("DEPRECATION")
  private fun computeSnapshot(): VpnMonitorState {
    val manager = cm ?: return VpnMonitorState()
    var baseInternet = false
    var vpnActive = false
    var hasWifi = false
    var hasCellular = false
    var hasEthernet = false

    runCatching {
      val networks = manager.allNetworks
      for (net in networks) {
        val caps = manager.getNetworkCapabilities(net) ?: continue
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val isVpn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        if (isVpn) {
          vpnActive = true
        } else if (hasInternet) {
          baseInternet = true
          if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) hasWifi = true
          if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) hasCellular = true
          if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) hasEthernet = true
        }
      }
    }

    val (fa, en) =
      when {
        !baseInternet && !vpnActive -> "بدون اتصال اینترنت" to "Offline"
        hasWifi -> "وای‌فای (Wi-Fi)" to "Wi-Fi"
        hasCellular -> "داده موبایل (4G/5G)" to "Mobile Data"
        hasEthernet -> "کابل شبکه (Ethernet)" to "Ethernet"
        else -> "متصل" to "Connected"
      }

    return VpnMonitorState(
      hasBaseInternet = baseInternet,
      isVpnActive = vpnActive,
      transportLabelFa = fa,
      transportLabelEn = en,
    )
  }
}
