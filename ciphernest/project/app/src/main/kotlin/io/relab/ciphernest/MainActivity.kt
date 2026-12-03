package io.relab.ciphernest

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Thread { Telemetry.load(applicationContext) }.start()

        val col = Ui.screen(
            this,
            Ui.text(this, "CipherNest", 28f),
            Ui.text(this, "Your secrets, nested safely.", 14f),
        )
        listOf(
            "Unlock vault" to PinActivity::class.java,
            "Premium vault" to PremiumActivity::class.java,
            "Sealed note" to NoteActivity::class.java,
        ).forEach { (label, target) ->
            col.addView(Button(this).apply {
                text = label
                setOnClickListener { startActivity(Intent(this@MainActivity, target)) }
            })
        }
    }
}
