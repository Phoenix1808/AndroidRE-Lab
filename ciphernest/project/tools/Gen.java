// Build-time secret generator for CipherNest.
//   java tools/Gen.java init                      -> random secrets (once) + payload Gate.kt
//   java tools/Gen.java main <cert.der> <payload.dex> -> app constants, assets, resources, flag hashes
// Everything is written under .secrets/ (gitignored). Secret VALUES never live in source control.
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

public class Gen {
    static final Path SEC = Path.of(".secrets");
    static final Path PROPS = SEC.resolve("secrets.properties");
    static final SecureRandom RNG = new SecureRandom();
    static final String[] WORDS = {"amber", "falcon", "quiet", "river", "copper", "lantern", "hollow", "ember",
        "willow", "granite", "velvet", "harbor", "cinder", "meadow", "raven", "silver", "thunder", "orchid",
        "glacier", "saffron", "marble", "cobalt", "juniper", "tundra"};
    static final String[] THEMES = {"h1dd3n_c0mp0n3nts", "4ss3ts_4r3_publ1c", "p4tch1ng_c4nt_f4k3_4_k3y",
        "tw0_l0cks_0n3_c3rt", "c0d3_th4t_0nly_3x1sts_4t_runt1m3"};

    static String rhex(int bytes) { byte[] b = new byte[bytes]; RNG.nextBytes(b); return hex(b); }
    static String hex(byte[] b) { StringBuilder s = new StringBuilder(); for (byte x : b) s.append(String.format("%02x", x)); return s.toString(); }
    static byte[] u(String s) { return s.getBytes(StandardCharsets.UTF_8); }
    static byte[] sha(byte[]... parts) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        for (byte[] p : parts) md.update(p);
        return md.digest();
    }
    static byte[] aes(byte[] key, byte[] pt) throws Exception {
        Cipher c = Cipher.getInstance("AES/ECB/PKCS5Padding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, 0, 16, "AES"));
        return c.doFinal(pt);
    }
    static int pinHash(String p) {
        int h = 0x1505;
        for (int i = 0; i < p.length(); i++) { h = (h * 33) ^ p.charAt(i); h = Integer.rotateLeft(h, 5) + 0x9E37; }
        return h;
    }
    static int[] obf(String s) { int[] r = new int[s.length()]; for (int i = 0; i < r.length; i++) r[i] = (s.charAt(i) ^ (0x5A + i * 3)) & 0xff; return r; }
    static String ints(int[] v) { StringJoiner j = new StringJoiner(", ", "intArrayOf(", ")"); for (int x : v) j.add("0x" + Integer.toHexString(x)); return j.toString(); }
    static String bytes(byte[] v) { StringJoiner j = new StringJoiner(", ", "byteArrayOf(", ")"); for (byte x : v) j.add(Byte.toString(x)); return j.toString(); }
    static void write(Path p, String s) throws Exception { Files.createDirectories(p.getParent()); Files.writeString(p, s); }
    static void write(Path p, byte[] b) throws Exception { Files.createDirectories(p.getParent()); Files.write(p, b); }

    static Properties loadOrCreate() throws Exception {
        Properties p = new Properties();
        if (Files.exists(PROPS)) { try (var r = Files.newBufferedReader(PROPS)) { p.load(r); } return p; }
        String pin;
        do { pin = String.format("%06d", RNG.nextInt(1_000_000)); } while (collisions(pin) != 1);
        List<String> w = new ArrayList<>(Arrays.asList(WORDS));
        Collections.shuffle(w, RNG);
        p.setProperty("pin", pin);
        p.setProperty("pass", String.join(" ", w.subList(0, 4)));
        p.setProperty("tag", "cn-" + rhex(3));
        p.setProperty("k5", rhex(8));
        for (int i = 0; i < 5; i++) p.setProperty("f" + (i + 1), "FLAG{" + THEMES[i] + "_" + rhex(4) + "}");
        Files.createDirectories(SEC);
        try (var o = Files.newBufferedWriter(PROPS)) { p.store(o, "CipherNest secrets - SPOILERS, do not open while playing"); }
        return p;
    }
    static int collisions(String pin) { int h = pinHash(pin), c = 0; for (int i = 0; i < 1_000_000; i++) if (pinHash(String.format("%06d", i)) == h) c++; return c; }

    public static void main(String[] a) throws Exception {
        Properties p = loadOrCreate();
        String pass = p.getProperty("pass"), f5 = p.getProperty("f5");

        if (a[0].equals("init")) {
            int[] t = new int[pass.length()];
            for (int i = 0; i < t.length; i++) t[i] = (pass.charAt(i) ^ (i * 7 + 0x13)) & 0xff;
            int[] uu = new int[f5.length()];
            for (int i = 0; i < uu.length; i++) uu[i] = f5.charAt(i) ^ pass.charAt(i % pass.length());
            write(SEC.resolve("gen/payload/q/r/Gate.kt"), "package q.r\n\nobject Gate {\n"
                + "    private val T = " + ints(t) + "\n"
                + "    private val U = " + ints(uu) + "\n\n"
                + "    @JvmStatic\n    fun open(s: String?): String? {\n"
                + "        if (s == null || s.length != T.size) return null\n"
                + "        for (i in T.indices) if (((s[i].code xor (i * 7 + 0x13)) and 0xff) != T[i]) return null\n"
                + "        return String(CharArray(U.size) { (U[it] xor s[it % s.length].code).toChar() })\n"
                + "    }\n}\n");
            return;
        }

        byte[] certDigest = sha(Files.readAllBytes(Path.of(a[1])));
        byte[] dex = Files.readAllBytes(Path.of(a[2]));
        Path app = SEC.resolve("gen/app");
        String tag = p.getProperty("tag"), pin = p.getProperty("pin");

        // L1: reversed + base64, split across three string resources
        String b = Base64.getEncoder().encodeToString(u(new StringBuilder(p.getProperty("f1")).reverse().toString()));
        int n = b.length() / 3;
        write(app.resolve("res/values/gen_strings.xml"), "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n"
            + "    <string name=\"build_tag\">" + tag + "</string>\n"
            + "    <string name=\"diag_a\">" + b.substring(0, n) + "</string>\n"
            + "    <string name=\"diag_b\">" + b.substring(n, 2 * n) + "</string>\n"
            + "    <string name=\"diag_c\">" + b.substring(2 * n) + "</string>\n</resources>\n");

        // L2: telemetry asset XOR'd with build_tag
        byte[] tel = u("{\"v\":3,\"ts\":1764763200,\"dev\":\"cn-internal\",\"dbg\":\"" + p.getProperty("f2") + "\",\"ok\":true}");
        byte[] tk = u(tag), telOut = new byte[tel.length + 4];
        System.arraycopy(u("CNT1"), 0, telOut, 0, 4);
        for (int i = 0; i < tel.length; i++) telOut[4 + i] = (byte) (tel[i] ^ tk[i % tk.length]);
        write(app.resolve("assets/telemetry.dat"), telOut);

        // L3: PIN hash + flag encrypted with a key derived from the PIN
        byte[] c3 = aes(sha(u("cn:" + pin)), u(p.getProperty("f3")));
        // L4: flag encrypted with a key derived from the signing cert; integrity constant
        byte[] c4 = aes(sha(certDigest, u("premium")), u(p.getProperty("f4")));
        byte[] sg = sha(u("cn-sig" + hex(certDigest)));
        long sig = 0; for (int i = 0; i < 8; i++) sig = (sig << 8) | (sg[i] & 0xff);
        // L5: encrypted payload dex
        byte[] k5 = u(p.getProperty("k5"));
        write(app.resolve("assets/note.pak"), aes(k5, dex));
        int[] k5m = new int[k5.length]; for (int i = 0; i < k5.length; i++) k5m[i] = (k5[i] ^ 0x5A) & 0xff;

        write(app.resolve("kotlin/io/relab/ciphernest/S.kt"), "package io.relab.ciphernest\n\ninternal object S {\n"
            + "    const val A: Int = " + pinHash(pin) + "\n"
            + "    val B = " + bytes(c3) + "\n"
            + "    val C = " + bytes(c4) + "\n"
            + "    const val D: Long = " + sig + "L\n"
            + "    val E = " + ints(k5m) + "\n"
            + "    val F = " + ints(obf("note.pak")) + "\n"
            + "    val G = " + ints(obf("q.r.Gate")) + "\n"
            + "    val H = " + ints(obf("open")) + "\n}\n");

        StringBuilder hs = new StringBuilder();
        for (int i = 1; i <= 5; i++) hs.append(hex(sha(u(p.getProperty("f" + i))))).append("  level").append(i).append('\n');
        write(SEC.resolve("flags.sha256"), hs.toString());
        write(SEC.resolve("SPOILERS.txt"), "cert sha256 : " + hex(certDigest) + "\npin         : " + pin
            + "\npassphrase  : " + pass + "\ndiag token  : " + Integer.toHexString(tag.hashCode())
            + "\nnote.pak key: " + p.getProperty("k5") + "\n\n"
            + String.join("\n", p.getProperty("f1"), p.getProperty("f2"), p.getProperty("f3"), p.getProperty("f4"), f5) + "\n");
    }
}
