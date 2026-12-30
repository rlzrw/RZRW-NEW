package com.rzrw.newapp

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle

class VpnPermissionActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val izin = VpnService.prepare(this)
        if (izin != null) {
            startActivityForResult(izin, 1001)
        } else {
            nyalakan()
        }
    }

    override fun onActivityResult(
        requestCode: Int, resultCode: Int, data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001 && resultCode == RESULT_OK) {
            nyalakan()
        } else {
            selesai()
        }
    }

    private fun nyalakan() {
        startService(Intent(this, LocalVpnService::class.java))
        selesai()
    }

    private fun selesai() {
        finishAndRemoveTask()
    }
}
