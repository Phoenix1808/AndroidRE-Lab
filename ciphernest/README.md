# CipherNest: a 5-flag Android CTF

A crackme written for this lab (Kotlin, plain Android Views, R8 release build).
"Your secrets, nested safely." It isn't safe at all. Find all five flags.

```
ciphernest/
├── dist/CipherNest.apk     <- the target (built locally, gitignored)
├── dist/flags.sha256       <- hashes of the flags, for check_flag.py
├── check_flag.py           <- verify a flag without spoilers
└── project/                <- SOURCE: SPOILERS. Don't open until you've finished.
```

## Rules

- Flags look like `FLAG{...}`. Check them with `python check_flag.py "FLAG{...}"`.
- Work only from `dist/CipherNest.apk`. **Don't read `project/`**: it gives away the
  algorithms. The secret *values* (flags, PIN, passphrase, key) are random per build and
  live only in `project/.secrets/` (gitignored), so not even the source contains them.
- Any technique counts: jadx, apktool + smali, adb, Frida, writing your own scripts.
- Write up each level the way you did for UnCrackable / QuickSync (`notes.md`).

## Setup

```bash
bash project/build.sh                  # builds dist/ (first run rolls new random secrets)
adb install dist/CipherNest.apk
```

---

## Level 1: The door nobody uses   `[recon · manifest · intents]`

The app has a screen that no button opens.

**Objectives**
1. Find every component in the manifest. Which ones can *other apps* start?
2. Work out exactly what the hidden screen needs before it shows anything.
3. Get it to open **on the device** using only `adb`, and read the flag from the screen.
4. Bonus: recover the same flag *without* running the app.

<details><summary>Hint 1</summary>`android:exported`. Then look at what that activity reads from its <code>Intent</code>.</details>
<details><summary>Hint 2</summary><code>adb shell am start -n &lt;pkg&gt;/&lt;activity&gt; --es &lt;key&gt; &lt;value&gt;</code>. The expected value is computed. Compute it the same way (<code>String.hashCode()</code> is a well-defined algorithm).</details>

---

## Level 2: Read the fine print   `[assets · resources · XOR]`

The app decodes something at every launch and never shows it to you.

**Objectives**
1. Find the file that ships inside the APK but never appears in the UI.
2. Find the code that decodes it and work out the scheme and the key.
3. Decode it offline with your own script (Python is fine) and get the flag.
4. Bonus: find a way to make the app hand you the decoded data at runtime **without
   modifying the APK and without Frida**.

<details><summary>Hint 1</summary>Look in <code>assets/</code>, then search the code for the file name. R8 renamed the classes, so use the file name and the Android API calls as anchors.</details>
<details><summary>Hint 2 (bonus)</summary>That <code>Log.isLoggable</code> check is controlled by a system property.</details>

---

## Level 3: Patching won't save you   `[algorithm recovery · brute force]`

"Unlock vault" asks for a 6-digit PIN. Three wrong tries and it locks you out, and the lockout gets longer each time.

**Objectives**
1. Make "Unlock" accept any PIN with a smali patch, exactly as in UnCrackable L1. Rebuild, sign, install.
   **Note what happens and explain why.**
2. Recover the PIN-check algorithm from the bytecode (it's not a plain comparison).
3. Reimplement it outside the app and recover the **real** PIN.
4. Enter the real PIN in the *original* app and get the flag.

<details><summary>Hint 1</summary>Where does the decryption key for the flag come from? If it comes from the PIN, a patched check gives you a key built from the wrong PIN.</details>
<details><summary>Hint 2</summary>10^6 PINs is nothing for a laptop. Port the hash function exactly. Watch out for 32-bit int overflow and <code>rotateLeft</code> when porting to Python.</details>

---

## Level 4: Two locks, one certificate   `[anti-tamper · signing · SharedPreferences]`

"Premium vault" says upgrades aren't available in your region.

**Objectives**
1. Find what decides "premium". Where is that state stored on the device?
2. Find the integrity check and work out what exactly it measures.
3. Patch both checks (smali) and install your build. Explain why the flag still doesn't come out.
4. Get the flag. There are at least **three** different routes. Find two:
   - (a) a patch-based route that still produces the right key,
   - (b) a route that never modifies the APK,
   - (c) Frida, if your setup cooperates.

<details><summary>Hint 1</summary>Re-signing changes the certificate. What else uses the certificate besides the integrity check?</details>
<details><summary>Hint 2</summary><code>apksigner verify --print-certs dist/CipherNest.apk</code>. And on an emulator image without Play Store, <code>adb root</code> works: look in <code>/data/data/&lt;pkg&gt;/shared_prefs/</code>.</details>

---

## Level 5: Code that doesn't exist   `[dynamic code loading · string obfuscation · crypto]`

"Sealed note" wants a passphrase. The code that checks it isn't in `classes.dex`.

**Objectives**
1. Work out how the checking code gets into the process at runtime.
2. De-obfuscate the strings that name the asset, the class, and the method.
3. Recover the key and decrypt the hidden payload to a `.dex` file **offline**. Open it in jadx.
4. Reverse the check, recover the passphrase, unseal the note in the app, and get the flag.
5. Bonus: dump the payload at runtime instead (Frida hook on the class loader, or memory).

<details><summary>Hint 1</summary>Search for <code>dalvik.system</code> class loaders. The names are XOR-masked with a key that changes per index.</details>
<details><summary>Hint 2</summary>The payload is AES in a mode you already met in UnCrackable L1. A valid dex starts with <code>dex\n</code>.</details>

---

## Scoreboard

| Level | Flag found | Write-up |
|---|---|---|
| 1. The door nobody uses | [ ] | |
| 2. Read the fine print | [ ] | |
| 3. Patching won't save you | [ ] | |
| 4. Two locks, one certificate | [ ] | |
| 5. Code that doesn't exist | [ ] | |
