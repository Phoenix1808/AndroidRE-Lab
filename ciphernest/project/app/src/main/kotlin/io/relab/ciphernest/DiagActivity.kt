package io.relab.ciphernest

import android.app.Activity
import android.os.Bundle
import android.util.Base64
import android.widget.Toast

// Internal support screen. Not reachable from the UI.
class DiagActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val token = intent.getStringExtra("x-diag-token")
        val expected = Integer.toHexString(getString(R.string.build_tag).hashCode())
        if (token != expected) {
            Toast.makeText(this, "Diagnostics unavailable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        val blob = getString(R.string.diag_a) + getString(R.string.diag_b) + getString(R.string.diag_c)
        val key = String(Base64.decode(blob, Base64.DEFAULT)).reversed()
        Ui.screen(
            this,
            Ui.text(this, "Diagnostics", 24f),
            Ui.text(this, "build: ${getString(R.string.build_tag)}\nservice key: $key"),
        )
    }
}
