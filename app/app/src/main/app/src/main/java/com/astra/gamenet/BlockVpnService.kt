package com.astra.gamenet

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import java.io.FileInputStream

class BlockVpnService : VpnService() {

    private var tunnel: ParcelFileDescriptor? = null
    private var worker: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopVpn()
            return START_NOT_STICKY
        }
        startVpn()
        return START_STICKY
    }

    private fun startVpn() {
        if (tunnel != null) return
        val builder = Builder()
            .setSession("GameNet")
            .addAddress("10.0.0.2", 32)
            .addRoute("0.0.0.0", 0)
            .addAddress("fd00::2", 128)
            .addRoute("::", 0)

        for (pkg in GAMES) {
            try {
                builder.addDisallowedApplication(pkg)
            } catch (e: Exception) {
            }
        }

        tunnel = builder.establish()
        val fd = tunnel ?: return
        val input = FileInputStream(fd.fileDescriptor)
        worker = Thread {
            val buf = ByteArray(32767)
            try {
                while (input.read(buf) >= 0) {
                }
            } catch (e: Exception) {
            }
        }
        worker?.start()
    }

    private fun stopVpn() {
        worker?.interrupt()
        tunnel?.close()
        tunnel = null
        stopSelf()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    companion object {
        val GAMES = listOf(
            "com.tencent.ig",
            "com.pubg.imobile",
            "com.pubg.krmobile",
            "com.vng.pubgmobile",
            "com.rekoo.pubgm"
        )
    }
}
