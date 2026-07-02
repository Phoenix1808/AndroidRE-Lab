# UnCrackable Level 1

OWASP MASTG crackme. The app asks for a secret; enter the right value to pass.
Solved two ways: recover the secret (static analysis) and bypass the check (smali patch).

## 1. Static analysis — recover the secret

Entry point `MainActivity.verify()` sends the user input to `a.a(String)`:

```java
if (a.a(string)) { /* Success */ } else { /* Nope */ }
```

`a.a()` compares the input against an AES-decrypted value:

```java
return str.equals(new String(bArrA));
// bArrA = AES-decrypt(key, ciphertext)
// key        = hex  "8d127684cbc37c17616d806cf50473cc"
// ciphertext = b64  "5UJiFctbmgbDoLXmpL12mkno8HT4Lv8dlat8FxR2GOc="
```

The crypto helper uses `AES/ECB/PKCS7Padding` in decrypt mode. Running that
decryption over the key + ciphertext yields the secret:

```
I want to believe
```

## 2. Bypass — smali patch

Instead of recovering the secret, force `a.a()` to always return `true`.
In [`smali/a.smali`](smali/a.smali), return early at the top of the method:

```smali
.method public static a(Ljava/lang/String;)Z
    .locals 5

    const/4 v0, 0x1    # true
    return v0          # exit here — everything below is now dead code
    ...
```

Rebuild, sign, install:

```bash
apktool b uc1-patch -o uc1-patched.apk
apksigner sign --ks re.keystore --ks-key-alias key uc1-patched.apk
adb install uc1-patched.apk
```

Any input now passes the check.

## Anti-tamper checks (for reference)

- [`smali/c.smali`](smali/c.smali) — root detection: `su` binary on `PATH`,
  `Build.TAGS` containing `test-keys`, and known root file paths.
- [`smali/b.smali`](smali/b.smali) — debuggable check: `ApplicationInfo.flags & 2`.

Both are called in `MainActivity.onCreate()`; either can be neutralized the same
way (force the method to return `false`).

## Files

| File | Role |
|------|------|
| `smali/a.smali` | Verify method (patched to always return true) |
| `smali/MainActivity.smali` | Entry point — verify + root/debug checks |
| `smali/c.smali` | Root detection |
| `smali/b.smali` | Debuggable detection |
