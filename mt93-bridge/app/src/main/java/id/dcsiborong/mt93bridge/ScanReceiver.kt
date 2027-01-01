package id.dcsiborong.mt93bridge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ScanReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: "(action kosong)"
        val barcode = intent.getStringExtra(EXTRA_BARCODE1)?.takeIf { it.isNotBlank() }
            ?: intent.getStringExtra(EXTRA_BARCODE2)?.takeIf { it.isNotBlank() }
            ?: "(barcode tidak ditemukan)"

        val extras = intent.extras?.keySet()?.sorted()?.joinToString("; ") { key ->
            val value = intent.extras?.get(key)
            "$key=${value ?: "(null)"}"
        } ?: "(tanpa extra)"

        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = prefs.getString(KEY_LOG, "") ?: ""
        val line = "${System.currentTimeMillis()}|action=$action|barcode=$barcode|extras=$extras"
        val updated = (listOf(line) + old.lines().filter { it.isNotBlank() }).take(100).joinToString("\n")
        prefs.edit().putString(KEY_LOG, updated).apply()
        context.sendBroadcast(Intent(ACTION_SCAN_UPDATED).setPackage(context.packageName))
    }

    companion object {
        const val ACTION_SCANNER_RESULT = "nlscan.action.SCANNER_RESULT"
        const val ACTION_SCAN_UPDATED = "id.dcsiborong.mt93bridge.SCAN_UPDATED"
        const val EXTRA_BARCODE1 = "SCAN_BARCODE1"
        const val EXTRA_BARCODE2 = "SCAN_BARCODE2"
        const val PREFS = "mt93_scans"
        const val KEY_LOG = "scan_log"
    }
}
