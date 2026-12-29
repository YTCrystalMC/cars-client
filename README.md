<div align="center">

<img src="grafika/k_kolo.png" alt="Cars Client icon" width="128" height="128">

# Cars Client

**Launcher, updater and save manager for the fan-patched *Cars: Fast as Lightning* on modern Android**

[![Version](https://img.shields.io/badge/version-1.3-E53935?style=for-the-badge)](../../releases)
[![Android](https://img.shields.io/badge/Android-5.0%20–%2017-3DDC84?style=for-the-badge&logo=android&logoColor=white)](#requirements)
[![32 & 64-bit](https://img.shields.io/badge/32%20%26%2064--bit-supported-8E24AA?style=for-the-badge)](#requirements)
[![Wear OS](https://img.shields.io/badge/Wear%20OS-supported-4285F4?style=for-the-badge&logo=wearos&logoColor=white)](#wear-os)
[![Languages](https://img.shields.io/badge/languages-32-1E88E5?style=for-the-badge)](#features)
[![YouTube](https://img.shields.io/badge/YouTube-YTCrystalMC-FF0000?style=for-the-badge&logo=youtube&logoColor=white)](https://www.youtube.com/channel/UChc0az0dZMjvTRZ16z1cT5Q)

Made by **YTCrystalMC**

[**Download**](../../releases/latest) · [Website](https://ytcrystalmc.github.io/cars-client/) · [Orion Store](https://rookieenough.github.io/Orion-Data/app/?id=cars-client) · [Features](#features) · [About](#about-the-project) · [Updates](#how-updates-work) · [Report a bug](#reporting-bugs)

<img src="screenshots/1_start.png" alt="Cars Client start screen" width="760">

</div>

---

## New in 1.3

- 🚗 Two more game versions: **1.2.2b** (the ICE update) and **1.0.1g** (the very first release)
- ☁️ **Cloud save** for Cars 1.3.4d through your own Google Drive
- ⚡ "Performance" mode rebuilt from scratch, in every game version
- 🎮 Optional cheats, new town themes, sorted backups and many fixes

[Full list of changes](../../releases/latest)

## Screenshots

| | |
|---|---|
| ![Versions](screenshots/2_versions.png) | ![Display](screenshots/3_display.png) |
| ![Saves](screenshots/4_saves.png) | ![Appearance](screenshots/5_appearance.png) |

## Game versions

| Version | What it is |
|---|---|
| **1.3.4d** | The newest one, with cloud save |
| **1.3.0v** | The Amazon version |
| **1.2.2b** | The ICE update |
| **1.1.0g** | An early version with a winter town |
| **1.0.1g** | The very first release |

Each one is a separate game with its own save, in 32-bit and 64-bit.

## Features

| | |
|---|---|
| 🏁 **Start** | Launch the game, pick the version (1.0.1g – 1.3.4d), see your level, coins and gems at a glance |
| 📦 **Versions** | Install and update game versions, 32-bit and 64-bit, with a progress bar right in the window |
| 🔄 **Updates** | The app checks for a new version on start; installed games show an **UPDATE** button with the list of changes – install it or skip that version |
| ⚙️ **Installation** | Default Android installer, **Root**, **Shizuku** or *Install with options* (allow downgrade, grant all permissions) |
| 🖥️ **Display** | Classic 16:9 or full screen, **town themes** (Christmas, Chinese New Year, snow, melting snow, night, neon, or *Automatic* by date and time), *Performance* graphics mode, experimental render resolution |
| 💾 **Saves** | Backups (automatic and your own, in folders), backup before playing, ZIP export / import, move progress between game versions, copy the save from the original game (Root, Shizuku or a computer via ADB – no root needed), remove leftovers of the original game that block installing |
| ☁️ **Cloud save** | One Cars 1.3.4d save on all your devices through your own Google Drive (off by default, sees only its own files) |
| 🎮 **Cheats** | Optional: coins, gems, fuel, all cars and paint jobs – with a backup first |
| ⌚ **Wear OS** | Works on smartwatches too – detects the watch and switches to a compact, round-screen layout; Cars 1.3.4d runs on the watch (other versions are marked *“Doesn't work on watch”* for now) |
| 🎨 **Look** | System / light / dark / OLED theme, accent colours, 32 languages |
| 🐞 **Reports** | Bug and crash reports straight from the app |

## About the project

Cars: Fast as Lightning is a game a lot of people remember fondly, and more and more of them want to play it again for the nostalgia. The problem is installing it. It's not just "tap the APK" – the game files have to go into a folder that Android 11+ locks, and only root, Shizuku or ADB can get in there.

I ran into this myself in 2021. I wanted to play it again, but back then I didn't know enough to get it working. Then, while fixing an old device, I found my own save from 2015 on it and got hooked again. I wanted to make a small app that changes two screen settings – and kind of by accident it turned into what Cars Client is now.

It became a really useful tool for the players and modders on the Cars: Fast As Lightning modding Discord. I fix the bugs people send me and the ones they post on that server, and I'm planning to keep growing it and making it better. That's also why I'm putting it on more stores. The repo here is only about a week old, but I worked on the project for longer before publishing it.

I use AI (Claude) as a tool – mostly when I don't know how something inside the game works, it saves me a lot of time digging through 2014 game code. That's why the commits have a co-author line. But the ideas, the decisions and the testing are mine: every build is tested by hand on real devices, from an Android 5 tablet to Android 16 phones and a Wear OS watch, and most changes come straight from player bug reports.

**Feedback:** the *Report a bug* button in the app · crystalmc.app@gmail.com · the Cars: Fast As Lightning modding Discord · YouTube: [YTCrystalMC](https://www.youtube.com/channel/UChc0az0dZMjvTRZ16z1cT5Q)

## Download

Get the latest APK from **[Releases](../../releases/latest)** and install it.

[![Download Cars Client](https://img.shields.io/badge/GitHub-Releases-181717?style=for-the-badge&logo=github&logoColor=white)](../../releases/latest)

<a href="https://rookieenough.github.io/Orion-Data/app/?id=cars-client"><img src="https://raw.githubusercontent.com/RookieEnough/Orion-Store/main/assets/orion-badge.png" alt="Get it on Orion Store" height="60"></a>

Cars Client is also available on **[Orion Store](https://rookieenough.github.io/Orion-Data/app/?id=cars-client)** – it installs and updates the app for you.

After that the app updates itself – no need to come back here.

> [!NOTE]
> The game itself is **not** part of this repository. Cars Client works only with game builds patched by YTCrystalMC (signed with the same key).

## Requirements

- Android **5.0 or newer** (tested up to Android 16), **32-bit and 64-bit** devices – the app recommends the right game build for your phone
- <a id="wear-os"></a>**Wear OS** watches are supported (tested on a Samsung Galaxy Watch) – the watch layout turns on automatically
- For Root / Shizuku installation: a rooted phone or a running [Shizuku](https://shizuku.rikka.app/)
- Internet only for downloads and update checks – everything else works offline

## How updates work

| What | Where from | What you see |
|---|---|---|
| **Cars Client** | GitHub Releases of this repository | On start: *“Update available”* window with the changes, then download & install with a progress bar |
| **Game versions** | The game file server of the project | **UPDATE** instead of *PLAY*, a window with what changed in that game version – *Install* or *Ignore this update* |

Every download is checked (SHA-256) before it is installed. Unfinished downloads continue where they stopped.
The update check can be turned off in **Settings → Updates**, where you can also choose the default installation method.

## Privacy

No ads, no analytics, no tracking. Cloud save talks directly to your own Google Drive and is off until you turn it on. See the [privacy policy](PRIVACY.md).

## Reporting bugs

Tap **Report a bug** on the start screen or in **Settings → About** – the report includes the device model, Android version and the app log, so the problem can be found faster.

## Build (no Gradle)

Requirements: JDK 17+, Android SDK (platform 34, build-tools 34.0.0), Shizuku API 13.1.5 jars
(`dev.rikka.shizuku:api`, `provider`, `aidl`, `shared` from Maven Central, each as `<dir>\<name>\classes.jar`).

```powershell
$env:CARS_KS_PASS = '<keystore password>'
powershell -NoProfile -ExecutionPolicy Bypass -File build.ps1 -Sdk <android-sdk> -Jdk <jdk> -Keystore <your.jks> -Alias <alias> -Shizuku <dir>
```

> [!IMPORTANT]
> A build signed with a different key cannot talk to the patched game (signature permission), and game downloads are disabled in builds from source (`Pobieranie.R2` is empty).

## Disclaimer

Unofficial fan project. Not affiliated with, endorsed or sponsored by Gameloft or Disney/Pixar.
*Cars* and all related names are trademarks of their respective owners.

## License

Copyright © 2026 YTCrystalMC.

Cars Client is free software, licensed under the [GNU General Public License v3.0](LICENSE): you can use, study, change and share it, as long as your version stays open source under the same license and keeps the author notice.
The license covers the code of Cars Client only – not the game, its files or the *Cars* name and artwork.
