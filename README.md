# Cars Client

Launcher and save manager for the fan-patched **Cars FAL** game on modern Android (5.0 – 17).
Made by **YTCrystalMC**.

## Features
- **Start** – launch the game (1.3.4d 32/64-bit, 1.1.0g Christmas), see your level, coins and gems.
- **Screen** – Classic 16:9 or full screen; experimental render resolution.
- **Saves** – export/import save ZIP, automatic and named backups, move progress between game versions,
  copy the save from the original game (root, Shizuku or computer/ADB – no root needed).
- **Settings** – dark / light / OLED theme, accent colour, 32 languages, bug report.

> Works only with game builds patched by YTCrystalMC (signed with the same key). The game itself is **not** included in this repository.

## Download
See [Releases](../../releases).

## Build (no Gradle)
Requirements: JDK 17, Android SDK (platform 34, build-tools 34.0.0), Shizuku API 13.1.5 jars
(`dev.rikka.shizuku:api`, `provider`, `aidl`, `shared` from Maven Central, each as `<dir>\<name>\classes.jar`).

```powershell
$env:CARS_KS_PASS = '<keystore password>'
powershell -NoProfile -ExecutionPolicy Bypass -File build.ps1 -Sdk <android-sdk> -Jdk <jdk17> -Keystore <your.jks> -Alias <alias> -Shizuku <dir>
```
A build signed with a different key cannot talk to the patched game (signature permission).

## Notes
Unofficial fan project.

## License
Copyright © 2026 YTCrystalMC. All rights reserved.
The source code is published for reference only; no permission is granted to copy, modify or redistribute it without the author's written consent.
