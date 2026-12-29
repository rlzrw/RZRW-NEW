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
            startActivityForResult(izin, 1)
        } else {
            mulaiVpn()
            finish()
        }
    }

    private fun mulaiVpn() {
        startService(Intent(this, LocalVpnService::class.java))
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(
        requestCode: Int, resultCode: Int, data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) mulaiVpn()
        finish()
    }
}
