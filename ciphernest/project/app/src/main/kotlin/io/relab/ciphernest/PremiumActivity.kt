package io.relab.ciphernest

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast

internal object License {
    fun certDigest(ctx: Context): ByteArray = try {
        val info = ctx.packageManager.getPackageInfo(ctx.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
        Crypto.sha(info.signingInfo!!.apkContentsSigners[0].toByteArray())
    } catch (_: Exception) {
        ByteArray(32)
    }

    fun intact(ctx: Context): Boolean {
        val v = Crypto.sha(("cn-sig" + Crypto.hex(certDigest(ctx))).toByteArray())
        var r = 0L
        for (i in 0 until 8) r = (r shl 8) or (v[i].toLong() and 0xff)
        return r == S.D
    }

    fun isPro(ctx: Context) =
        ctx.getSharedPreferences("cn_license", Context.MODE_PRIVATE).getBoolean("pro", false)
}

class PremiumActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!License.intact(this)) {
            Toast.makeText(this, "Integrity check failed", Toast.LENGTH_LONG).show()
            finish()
            return
        }
        val body = if (!License.isPro(this)) {
            "Premium vault is locked.\nUpgrades are not available in your region."
        } else try {
            val key = Crypto.sha(License.certDigest(this), "premium".toByteArray())
            "Welcome back, premium user.\n" + String(Crypto.decrypt(key, S.C))
        } catch (_: Exception) {
            "License blob corrupted."
        }
        Ui.screen(this, Ui.text(this, "Premium vault", 24f), Ui.text(this, body))
    }
}
