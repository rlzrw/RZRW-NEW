package com.rzrw.newapp

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class LocalVpnService : VpnService() {

    private var tun: ParcelFileDescriptor? = null

    override fun onStartCommand(
        intent: Intent?, flags: Int, startId: Int
    ): Int {
        if (intent?.action == "STOP") {
            matikan()
            return START_NOT_STICKY
        }
        if (tun == null) {
            tun = Builder()
                .setSession("RZRW VPN")
                .addAddress("10.0.0.2", 32)
                .addDnsServer("8.8.8.8")
                .setMtu(1500)
                .establish()
        }
        return START_NOT_STICKY
    }

    private fun matikan() {
        try { tun?.close() } catch (e: Exception) { }
        tun = null
        stopSelf()
    }

    override fun onDestroy() {
        try { tun?.close() } catch (e: Exception) { }
        tun = null
        super.onDestroy()
    }

    override fun onRevoke() {
        matikan()
        super.onRevoke()
    }
}
