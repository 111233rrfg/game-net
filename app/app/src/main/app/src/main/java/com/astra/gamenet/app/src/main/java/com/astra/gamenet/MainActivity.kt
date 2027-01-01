package com.astra.gamenet

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val requestVpn = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(48, 96, 48, 48)

        val title = TextView(this)
        title.text = "GameNet"
        title.textSize = 24f

        val start = Button(this)
        start.text = "تشغيل: قطع النت عن غير ببجي"
        start.setOnClickListener {
            val intent = VpnService.prepare(this)
            if (intent != null) {
                startActivityForResult(intent, requestVpn)
            } else {
                startVpn()
            }
        }

        val stop = Button(this)
        stop.text = "إيقاف"
        stop.setOnClickListener {
            val intent = Intent(this, BlockVpnService::class.java)
            intent.action = "STOP"
            startService(intent)
        }

        layout.addView(title)
        layout.addView(start)
        layout.addView(stop)
        setContentView(layout)
    }

    private fun startVpn() {
        startService(Intent(this, BlockVpnService::class.java))
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == requestVpn && resultCode == RESULT_OK) {
            startVpn()
        }
    }
}
