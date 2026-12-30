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
            val builder = Builder()
                .setSession("RZRW VPN")
                .addAddress("10.0.0.2", 32)
                .setMtu(1500)
                .setBlocking(false)
            val bebas = listOf(
                packageName,
                "com.mobile.legends",
                "mobile.legends.com",
                "com.mobile.legends.usa",
                "com.mobile.legends.india"
            )
            bebas.forEach { pkg ->
                try {
                    builder.addDisallowedApplication(pkg)
                } catch (e: Exception) { }
            }
            tun = builder.establish()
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
