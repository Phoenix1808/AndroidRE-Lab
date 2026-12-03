package io.relab.ciphernest

import android.content.Context
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

internal object Crypto {
    fun sha(vararg parts: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").run {
            parts.forEach { update(it) }
            digest()
        }

    fun decrypt(key: ByteArray, ct: ByteArray): ByteArray =
        Cipher.getInstance("AES/ECB/PKCS5Padding").run {
            init(Cipher.DECRYPT_MODE, SecretKeySpec(key, 0, 16, "AES"))
            doFinal(ct)
        }

    fun unmask(v: IntArray, k: Int) = ByteArray(v.size) { (v[it] xor k).toByte() }

    fun reveal(v: IntArray) = String(CharArray(v.size) { ((v[it] xor (0x5A + it * 3)) and 0xff).toChar() })

    fun hex(b: ByteArray) = b.joinToString("") { "%02x".format(it) }

    fun asset(ctx: Context, name: String): ByteArray = ctx.assets.open(name).use { it.readBytes() }
}
