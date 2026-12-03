# AndroidRE-Lab

Android reverse engineering practice — static analysis, smali patching, and (later) dynamic analysis.

## Challenges

| Challenge | Focus | Tools |
|-----------|-------|-------|
| [UnCrackable Level 1](uncrackable-level1/) | Static analysis + smali patch | JADX, apktool, apksigner |
| [QuickSync](quicksync/notes.md) | Compose, R8 release, smali patch, Frida | jadx, apktool, Frida |
| [CipherNest](ciphernest/) | 5-flag CTF: IPC, assets, algorithm recovery, anti-tamper, dynamic DEX | all of the above |

## Toolchain

- **JADX** — decompile APK to readable Java
- **apktool** — unpack / repack APK, edit smali
- **apksigner** — sign the rebuilt APK
- **adb** — install on a device
