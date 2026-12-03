// Frida hook #1: WATCH QuickSync's charge() while the app runs.
//
// Run (from a PC terminal, emulator + frida-server running):
//   D:\Tools\frida-venv\Scripts\frida.exe -D emulator-5554 -f com.droidcage.trap -l hook_charge.js
//
// Then on the emulator: Edit profile -> Save. Every call prints here, live.

Java.perform(() => {
    // Java.use = "give me a handle to this class inside the running app".
    // Debug build: the real name. Release (R8) build: it would be the obfuscated
    // name instead (e.g. "g90") - found with jadx first (static), hooked here (dynamic).
    const MainActivity = Java.use("com.droidcage.trap.MainActivity");

    // Replace charge()'s implementation with our own function...
    MainActivity.charge.implementation = function (kind, amount, via) {
        console.log(`\n[charge] kind=${kind}  amount=${amount}  via=${via}`);

        // Who called it? Print the Java call stack (the path the tap took).
        const Log = Java.use("android.util.Log");
        const Exception = Java.use("java.lang.Exception");
        console.log(Log.getStackTraceString(Exception.$new()));

        // ...and then call the ORIGINAL charge(), so the app behaves normally.
        return this.charge(kind, amount, via);
    };

    console.log("[*] hooked MainActivity.charge - now tap a deceptive button");
});
