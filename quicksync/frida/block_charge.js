// Frida hook #2: BLOCK charge() at runtime (the dynamic version of the Smali patch).
//
// Smali patch = change the app FILE, rebuild, re-sign, reinstall (permanent).
// Frida hook  = change the app's behaviour IN MEMORY while it runs (temporary,
//               gone when the app restarts; the APK is untouched).
//
// Run:
//   D:\Tools\frida-venv\Scripts\frida.exe -D emulator-5554 -f com.droidcage.trap -l block_charge.js

Java.perform(() => {
    const MainActivity = Java.use("com.droidcage.trap.MainActivity");

    MainActivity.charge.implementation = function (kind, amount, via) {
        console.log(`[BLOCKED] charge(${kind}, ${amount}) from "${via}" - not calling the original`);
        // No `return this.charge(...)`: the original never runs, so no TRICKED line,
        // no network request. charge() returns nothing (void), so we return nothing.
    };

    console.log("[*] charge() is now a no-op - tap 'Save' and check events.log");
});
