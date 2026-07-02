# AndroidRE-Lab

Android reverse engineering practice — static analysis, smali patching, and (later) dynamic analysis.

## Challenges

| Challenge | Focus | Tools |
|-----------|-------|-------|
| [UnCrackable Level 1](uncrackable-level1/) | Static analysis + smali patch | JADX, apktool, apksigner |

## Toolchain

- **JADX** — decompile APK to readable Java
- **apktool** — unpack / repack APK, edit smali
- **apksigner** — sign the rebuilt APK
- **adb** — install on a device
