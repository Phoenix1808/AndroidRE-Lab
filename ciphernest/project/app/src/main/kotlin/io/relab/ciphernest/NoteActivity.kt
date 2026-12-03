package io.relab.ciphernest

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import dalvik.system.InMemoryDexClassLoader
import java.lang.reflect.Method
import java.nio.ByteBuffer

class NoteActivity : Activity() {
    private var gate: Method? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val input = EditText(this).apply { hint = "passphrase" }
        val status = Ui.text(this, "")
        Ui.screen(
            this,
            Ui.text(this, "Sealed note", 24f),
            Ui.text(this, "Only the right words break the seal.", 14f),
            input,
            Button(this).apply {
                text = "Open"
                setOnClickListener {
                    status.text = try {
                        (gate().invoke(null, input.text.toString()) as String?) ?: "The note stays sealed."
                    } catch (_: Exception) {
                        "The seal is damaged."
                    }
                }
            },
            status,
        )
    }

    private fun gate(): Method = gate ?: run {
        val dex = Crypto.decrypt(Crypto.unmask(S.E, 0x5A), Crypto.asset(this, Crypto.reveal(S.F)))
        val loader = InMemoryDexClassLoader(ByteBuffer.wrap(dex), classLoader)
        loader.loadClass(Crypto.reveal(S.G)).getMethod(Crypto.reveal(S.H), String::class.java).also { gate = it }
    }
}
