package com.rzrw.newapp

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class LocalVpnService : VpnService() {

    private var tunnel: ParcelFileDescriptor? = null

    override fun onStartCommand(
        intent: Intent?, flags: Int, startId: Int
    ): Int {
        if (intent?.action == "STOP") {
            stopVpn()
            return START_NOT_STICKY
        }
        if (tunnel == null) {
            tunnel = Builder()
                .setSession("RZRW VPN")
                .addAddress("10.0.0.2", 32)
                .addRoute("10.0.0.0", 8)
                .addDnsServer("8.8.8.8")
                .establish()
            getSharedPreferences("rzrw_project", MODE_PRIVATE)
                .edit().putBoolean("vpn_on", tunnel != null).apply()
        }
        return START_STICKY
    }

    private fun stopVpn() {
        tunnel?.close()
        tunnel = null
        getSharedPreferences("rzrw_project", MODE_PRIVATE)
            .edit().putBoolean("vpn_on", false).apply()
        stopSelf()
    }

    override fun onRevoke() {
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        tunnel?.close()
        tunnel = null
        super.onDestroy()
    }
}
