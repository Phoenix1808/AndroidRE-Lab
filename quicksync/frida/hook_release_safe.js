// Frida hook #4: watch the release build through SAFER hook points.
//
// Why: hooking h90.f (= charge, an INTERFACE method after R8) crashed the app on
// Android 17 inside ART itself (SIGSEGV in ThrowIncompatibleClassChangeError ->
// PrettyMethod, during interface method lookup). Frida's ART support lags behind
// the newest Android versions, and interface/virtual dispatch is where it breaks first.
//
// So we hook two ORDINARY methods that charge() calls anyway:
//   1. MainActivity.e(String)   = record(), the app's diary writer (found in apktool:
//      ".method public final declared-synchronized e(Ljava/lang/String;)V")
//   2. java.net.URL(String)     = Java's own class: never obfuscated, stable to hook
//
// Run:
//   D:\Tools\frida-venv\Scripts\frida.exe -D emulator-5554 -f com.droidcage.trap -l hook_release_safe.js

Java.perform(() => {
    // 1. The diary: every TRICKED / CHARGE_FAILED line passes through here.
    const MainActivity = Java.use("com.droidcage.trap.MainActivity");
    MainActivity.e.implementation = function (line) {
        console.log(`[record] ${line}`);
        return this.e(line);
    };

    // 2. Every URL the app builds (the "payment" request starts here).
    //    URL has several constructors; .overload picks the one taking one String.
    const URL = Java.use("java.net.URL");
    URL.$init.overload("java.lang.String").implementation = function (spec) {
        console.log(`[network] new URL("${spec}")`);
        return this.$init(spec);
    };

    console.log("[*] hooked record() and URL(String) - now tap a deceptive button");
});
