// Frida hook #3: WATCH charge() in the OBFUSCATED release build.
//
// Why the release build: the debug build is "debuggable", which turns on Android's
// strict CheckJNI checker; it aborted the app as soon as Frida hooked it
// ("JNI DETECTED ERROR ... invalid JNI transition frame reference", SIGABRT).
// Release builds aren't debuggable, so CheckJNI stays off.
//
// Where charge() went (found with apktool/jadx by searching the string "TRICKED "):
//   debug:   com.droidcage.trap.MainActivity.charge(String kind, String amount, String via)
//   release: h90.f(Object, Object, Object)   <- R8 inlined charge() into the function-
//            reference object that the screens call, then renamed everything.
//            (h90 is in the default package: no "com.droidcage..." prefix.)
//
// Run:
//   D:\Tools\frida-venv\Scripts\frida.exe -D emulator-5554 -f com.droidcage.trap -l hook_charge_release.js

Java.perform(() => {
    const Charge = Java.use("h90");      // the obfuscated class name from apktool/jadx

    Charge.f.implementation = function (kind, amount, via) {
        // Parameters are typed Object, but they're the same 3 strings as before.
        console.log(`\n[charge] kind=${kind}  amount=${amount}  via=${via}`);

        const Log = Java.use("android.util.Log");
        const Exception = Java.use("java.lang.Exception");
        console.log(Log.getStackTraceString(Exception.$new()));

        return this.f(kind, amount, via);   // run the original
    };

    console.log("[*] hooked h90.f (= charge in the release build) - now tap a deceptive button");
});
