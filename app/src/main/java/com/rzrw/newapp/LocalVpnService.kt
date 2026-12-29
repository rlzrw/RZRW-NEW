package com.rzrw.newapp

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor

class LocalVpnService : VpnService() {

    private var tun: ParcelFileDescriptor? = null

    override fun onStartCommand(
        intent: Intent?, flags: Int, startId: Int
    ): Int {
        if (tun == null) {
            tun = Builder()
                .setSession("RZRW VPN")
                .addAddress("10.0.0.2", 32)
                .addDnsServer("8.8.8.8")
                .setMtu(1500)
                .establish()
        }
        return START_STICKY
    }

    override fun onDestroy() {
        try { tun?.close() } catch (e: Exception) { }
        tun = null
        super.onDestroy()
    }

    override fun onRevoke() {
        stopSelf()
        super.onRevoke()
    }
}
