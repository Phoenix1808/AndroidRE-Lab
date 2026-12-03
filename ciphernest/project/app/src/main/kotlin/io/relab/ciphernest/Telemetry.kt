package io.relab.ciphernest

import android.content.Context
import android.util.Log

internal object Telemetry {
    @Volatile
    var last: String? = null

    fun load(ctx: Context) {
        try {
            val raw = Crypto.asset(ctx, "telemetry.dat")
            if (raw.size < 4 || raw[0] != 'C'.code.toByte() || raw[1] != 'N'.code.toByte()) return
            val k = ctx.getString(R.string.build_tag).toByteArray()
            val out = ByteArray(raw.size - 4) { (raw[it + 4].toInt() xor k[it % k.size].toInt()).toByte() }
            last = String(out)
            if (Log.isLoggable("CipherNest", Log.VERBOSE)) Log.v("CipherNest", "telemetry: $last")
        } catch (_: Exception) {
        }
    }
}
