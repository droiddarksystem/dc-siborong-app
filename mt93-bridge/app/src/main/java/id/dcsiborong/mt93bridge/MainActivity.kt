package id.dcsiborong.mt93bridge

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var scans: TextView
    private val scannerReceiver = ScanReceiver()
    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: android.content.Intent?) { renderScans() }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
        }
        status = TextView(this).apply {
            text = "DIAGNOSTIK MT93: menunggu Broadcast scanner…"
            textSize = 18f
            gravity = Gravity.CENTER
        }
        val note = TextView(this).apply {
            text = "Biarkan aplikasi ini terbuka, lalu lakukan satu kali scan di FMS. Log di bawah akan menampilkan action dan semua extra yang diterima."
            textSize = 14f
            setPadding(0, 12, 0, 12)
        }
        val refresh = Button(this).apply {
            text = "Perbarui log"
            setOnClickListener { renderScans() }
        }
        val clear = Button(this).apply {
            text = "Hapus log diagnostik"
            setOnClickListener {
                getSharedPreferences(ScanReceiver.PREFS, MODE_PRIVATE).edit().remove(ScanReceiver.KEY_LOG).apply()
                renderScans()
            }
        }
        scans = TextView(this).apply { textSize = 14f; setPadding(0, 20, 0, 20) }
        root.addView(status)
        root.addView(note)
        root.addView(refresh)
        root.addView(clear)
        root.addView(ScrollView(this).apply { addView(scans) }, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        renderScans()
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(updateReceiver, IntentFilter(ScanReceiver.ACTION_SCAN_UPDATED))
        val scannerFilter = IntentFilter(ScanReceiver.ACTION_SCANNER_RESULT)
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(scannerReceiver, scannerFilter, Context.RECEIVER_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(scannerReceiver, scannerFilter)
        }
    }

    override fun onStop() {
        unregisterReceiver(scannerReceiver)
        unregisterReceiver(updateReceiver)
        super.onStop()
    }

    private fun renderScans() {
        val raw = getSharedPreferences(ScanReceiver.PREFS, MODE_PRIVATE).getString(ScanReceiver.KEY_LOG, "") ?: ""
        val lines = raw.lines().filter { it.isNotBlank() }
        status.text = if (lines.isEmpty()) {
            "Belum ada Broadcast masuk. Pastikan Bridge tetap terbuka saat mengetes scan."
        } else {
            "Menerima ${lines.size} Broadcast. Entri terbaru berada paling atas."
        }
        scans.text = lines.mapIndexed { index, line ->
            val parts = line.split("|", limit = 4)
            "${index + 1}. waktu=${parts.getOrElse(0) { "?" }}\n" +
                parts.drop(1).joinToString("\n") + "\n"
        }.joinToString("\n")
    }
}
