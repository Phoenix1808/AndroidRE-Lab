package io.relab.ciphernest

import android.app.Activity
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import kotlin.math.min

internal object PinHash {
    fun of(pin: String): Int {
        var h = 0x1505
        for (c in pin) {
            h = (h * 33) xor c.code
            h = Integer.rotateLeft(h, 5) + 0x9E37
        }
        return h
    }
}

class PinActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val input = EditText(this).apply {
            hint = "6-digit PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            filters = arrayOf(InputFilter.LengthFilter(6))
        }
        status = Ui.text(this, "")
        Ui.screen(
            this,
            Ui.text(this, "Unlock vault", 24f),
            input,
            Button(this).apply {
                text = "Unlock"
                setOnClickListener { check(input.text.toString()) }
            },
            status,
        )
    }

    private fun check(pin: String) {
        val prefs = getSharedPreferences("cn_pin", MODE_PRIVATE)
        val now = System.currentTimeMillis()
        val until = prefs.getLong("until", 0)
        if (now < until) {
            status.text = "Too many attempts. Locked for ${(until - now) / 1000 + 1}s."
            return
        }
        if (PinHash.of(pin) != S.A) {
            val fails = prefs.getInt("fails", 0) + 1
            val edit = prefs.edit().putInt("fails", fails)
            if (fails >= 3) edit.putLong("until", now + 60_000L * (1 shl min(fails - 3, 4)))
            edit.apply()
            status.text = "Wrong PIN."
            return
        }
        prefs.edit().putInt("fails", 0).apply()
        status.text = try {
            "Vault open:\n" + String(Crypto.decrypt(Crypto.sha("cn:$pin".toByteArray()), S.B))
        } catch (_: Exception) {
            "Vault data corrupted."
        }
    }
}
