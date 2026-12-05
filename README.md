<div align="center">

<img src="assets/logo.png" width="120" height="120" alt="DevToggle logo">

# DevToggle

### Instant, independent switches for Android Developer Options, USB Debugging, and Wireless Debugging. No root.

Flip Developer Options, USB Debugging, or Wireless Debugging individually in one tap — from Quick Settings, your Home screen widget, or inside the app.

[![Download](https://img.shields.io/github/v/release/nourddinak/DevToggle?label=download%20APK&color=1E5AA8&style=for-the-badge&logo=android&logoColor=white)](https://github.com/nourddinak/DevToggle/releases/latest/download/DevToggle.apk)
[![Stars](https://img.shields.io/github/stars/nourddinak/DevToggle?color=F5B301&style=for-the-badge&logo=github&label=star%20on%20github)](https://github.com/nourddinak/DevToggle/stargazers)
[![Downloads](https://img.shields.io/github/downloads/nourddinak/DevToggle/total?color=2E7D32&style=for-the-badge&label=downloads)](https://github.com/nourddinak/DevToggle/releases)

![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![No root](https://img.shields.io/badge/root-not%20needed-blue)
![No ads, no tracking](https://img.shields.io/badge/ads%20%26%20tracking-none-blue)
![80 languages](https://img.shields.io/badge/languages-80-8A2BE2)
[![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

[**Download APK**](https://github.com/nourddinak/DevToggle/releases/latest/download/DevToggle.apk) &nbsp;&middot;&nbsp;
[**Star on GitHub**](https://github.com/nourddinak/DevToggle) &nbsp;&middot;&nbsp;
[Website](https://nourddinak.github.io/DevToggle/) &nbsp;&middot;&nbsp;
[Features](#features) &nbsp;&middot;&nbsp;
[Install](#install) &nbsp;&middot;&nbsp;
[80 Languages](#80-languages) &nbsp;&middot;&nbsp;
[FAQ](#faq)

</div>

> [!IMPORTANT]
> **DevToggle 2.0 is out.** Rebuilt from the ground up: simpler, faster, and cleaner.
> Adaptive Light & Pure-Black Dark theme, live independent switches, one-tap Quick Settings tile placement & Home widget pinning, a **Fix it** screen, permanent one-time permission via Shizuku or ADB, and **80 built-in languages**.
> **[Download DevToggle 2.0](https://github.com/nourddinak/DevToggle/releases/latest/download/DevToggle.apk)** — signed with the same key as 1.x so it installs directly as an update.

---

## Why DevToggle?

Jumping five menus deep into Android Settings every time you connect a cable, pair Wireless ADB, or hide Developer Options from a strict banking/game check gets old fast.

| Task | Standard Android Settings | With DevToggle 2.0 |
| :--- | :--- | :--- |
| Toggle **USB Debugging** or **Wireless Debugging** | Open Settings -> System -> Developer Options -> Scroll -> Confirm | **1 tap** from Quick Settings, Home widget, or app |
| Hide **Developer Options** without losing debugging prefs | Turning off Developer Options resets sub-switches | **Independent switches** — turn off Developer Options alone |
| Reboot persistence without root | Temporary shell workarounds die on restart | **Permanent** — `WRITE_SECURE_SETTINGS` stays granted after reboot |

---

## Features

| Feature | Details |
| :--- | :--- |
| **Independent toggles** | Flip **Developer Options**, **USB Debugging**, and **Wireless Debugging** independently. Turning off Developer Options never forces your other toggles off. |
| **Quick Settings tiles** | Dedicated native tiles for Developer Options, USB Debugging, and Wireless Debugging. Add them in **1 tap** directly from the Home screen on Android 13+. |
| **Home screen widget** | Clean 3-button pill widget with 48dp touch targets. Pin it to your launcher in **1 tap** right from the Home screen. |
| **One-time permission** | Grant `WRITE_SECURE_SETTINGS` once via [Shizuku](https://shizuku.rikka.app/) (1 tap, no PC needed) or via a single `adb` command. Android keeps the permission permanently across reboots — Shizuku does not need to stay running. |
| **Fix it** | One screen that checks system settings access and repairs it in one tap with Shizuku or copies the exact ADB command. |
| **Light & Pure Black** | Crisp light theme and true `#000000` OLED dark theme that follow your phone automatically. |
| **80 languages** | Searchable in-app language picker in the setup wizard, Home header, and Settings, with full right-to-left (RTL) support. |
| **Private by design** | Zero ads, zero analytics, zero telemetry, zero background services draining battery. Optional GitHub release check can be turned off anytime. |

---

## Install

1. On your Android phone, download **[DevToggle.apk](https://github.com/nourddinak/DevToggle/releases/latest/download/DevToggle.apk)**.
2. Open the APK to install (updates cleanly over 1.0.x).
3. Follow the 3-step setup wizard: pick your language, grant permission once, and pin your tiles or Home widget.

**Requirements:** Android 8.0+ (`minSdk 26`). Wireless Debugging tile requires Android 11+ (`API 30+`).

---

## Getting Started (One-Time Setup)

Android protects `Settings.Global` keys (`development_settings_enabled`, `adb_enabled`, `adb_wifi_enabled`) with `WRITE_SECURE_SETTINGS`. DevToggle gives you two ways to grant it **once**:

### Option A — On your phone with Shizuku (No PC)
1. Install and start **[Shizuku](https://shizuku.rikka.app/)** via Wireless Debugging (no root required).
2. Open **DevToggle** and tap **Grant with Shizuku**.
3. Done. Even after you restart your phone or stop Shizuku, DevToggle keeps working natively.

### Option B — From a computer with ADB
Run this single command once with USB Debugging connected:

```bash
adb shell pm grant com.devtoggle.app android.permission.WRITE_SECURE_SETTINGS
```

---

## 80 Languages

Switch languages at any time inside DevToggle (or keep **System default**). Search by native name, English name, or language code:

| | | | |
| :--- | :--- | :--- | :--- |
| **English** (`en`) | **Русский** — Russian (`ru`) | **العربية** — Arabic (`ar`) | **Español** — Spanish (`es`) |
| **Español (México)** (`es-MX`) | **Français** — French (`fr`) | **Français (Canada)** (`fr-CA`) | **Deutsch** — German (`de`) |
| **Português (Brasil)** (`pt-BR`) | **Português (Portugal)** (`pt-PT`) | **简体中文** — Chinese Simp. (`zh-CN`) | **繁體中文** — Chinese Trad. (`zh-TW`) |
| **繁體中文（香港）** (`zh-HK`) | **日本語** — Japanese (`ja`) | **한국어** — Korean (`ko`) | **हिन्दी** — Hindi (`hi`) |
| **Italiano** — Italian (`it`) | **Türkçe** — Turkish (`tr`) | **Nederlands** — Dutch (`nl`) | **Polski** — Polish (`pl`) |
| **Українська** — Ukrainian (`uk`) | **Bahasa Indonesia** (`id`) | **Tiếng Việt** — Vietnamese (`vi`) | **ไทย** — Thai (`th`) |
| **فارسی** — Persian (`fa`) | **اردو** — Urdu (`ur`) | **বাংলা** — Bengali (`bn`) | **עברית** — Hebrew (`he`) |
| **Ελληνικά** — Greek (`el`) | **Čeština** — Czech (`cs`) | **Română** — Romanian (`ro`) | **Magyar** — Hungarian (`hu`) |
| **Svenska** — Swedish (`sv`) | **Dansk** — Danish (`da`) | **Suomi** — Finnish (`fi`) | **Norsk** — Norwegian (`nb`) |
| **Slovenčina** — Slovak (`sk`) | **Български** — Bulgarian (`bg`) | **Српски** — Serbian (`sr`) | **Hrvatski** — Croatian (`hr`) |
| **Slovenščina** — Slovenian (`sl`) | **Lietuvių** — Lithuanian (`lt`) | **Latviešu** — Latvian (`lv`) | **Eesti** — Estonian (`et`) |
| **Català** — Catalan (`ca`) | **Euskara** — Basque (`eu`) | **Galego** — Galician (`gl`) | **Íslenska** — Icelandic (`is`) |
| **Gaeilge** — Irish (`ga`) | **Cymraeg** — Welsh (`cy`) | **Shqip** — Albanian (`sq`) | **Македонски** — Macedonian (`mk`) |
| **Bosanski** — Bosnian (`bs`) | **Беларуская** — Belarusian (`be`) | **Malti** — Maltese (`mt`) | **Bahasa Melayu** — Malay (`ms`) |
| **Filipino** (`tl`) | **தமிழ்** — Tamil (`ta`) | **తెలుగు** — Telugu (`te`) | **मराठी** — Marathi (`mr`) |
| **ગુજરાતી** — Gujarati (`gu`) | **ಕನ್ನಡ** — Kannada (`kn`) | **മലയാളം** — Malayalam (`ml`) | **ਪੰਜਾਬੀ** — Punjabi (`pa`) |
| **नेपाली** — Nepali (`ne`) | **සිංහල** — Sinhala (`si`) | **မြန်မာ** — Burmese (`my`) | **ខ្មែរ** — Khmer (`km`) |
| **ລາວ** — Lao (`lo`) | **ქართული** — Georgian (`ka`) | **Հայերեն** — Armenian (`hy`) | **Azərbaycan** — Azerbaijani (`az`) |
| **Қазақша** — Kazakh (`kk`) | **Oʻzbek** — Uzbek (`uz`) | **Монгол** — Mongolian (`mn`) | **Kiswahili** — Swahili (`sw`) |
| **አማርኛ** — Amharic (`am`) | **Afrikaans** (`af`) | **isiZulu** — Zulu (`zu`) | **پښتو** — Pashto (`ps`) |

---

## Privacy & Security

- **No ads, no analytics, no crash trackers, no accounts.**
- All Quick Settings tiles and Home screen widget actions run locally on your device.
- Unlock check (`unlockAndRun`) prevents toggling developer settings from a locked lockscreen.
- The only network call is the optional release check against `api.github.com/repos/nourddinak/DevToggle/releases/latest`, which sends no device or user data and can be disabled in **Settings -> Updates**.

---

## FAQ

<details>
<summary><b>Does DevToggle require root access?</b></summary>

No. Grant permission once using Shizuku (Wireless Debugging) or `adb shell pm grant`, and DevToggle writes directly via Android's standard `Settings.Global` API.
</details>

<details>
<summary><b>Does Shizuku need to stay running after setup?</b></summary>

No. Once DevToggle grants itself `WRITE_SECURE_SETTINGS`, Android remembers that permission permanently across reboots — even if Shizuku stops running.
</details>

<details>
<summary><b>Will turning off Developer Options disable my USB or Wireless Debugging switches?</b></summary>

No. Every switch in DevToggle 2.0 is independent — flipping Developer Options off only writes `development_settings_enabled = 0` without turning off your other toggles.
</details>

<details>
<summary><b>Does it drain battery in the background?</b></summary>

No. DevToggle runs zero persistent background services. Tiles and widget buttons run only at the instant you tap them.
</details>

---

## Star History

<a href="https://star-history.com/#nourddinak/DevToggle&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=nourddinak/DevToggle&type=Date&theme=dark">
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=nourddinak/DevToggle&type=Date">
    <img alt="Star history chart" src="https://api.star-history.com/svg?repos=nourddinak/DevToggle&type=Date" width="600">
  </picture>
</a>

If DevToggle saves you time every day, starring the repository on GitHub helps other Android developers find it.

---

## Build from Source

```bash
git clone https://github.com/nourddinak/DevToggle.git
cd DevToggle
./gradlew testDebugUnitTest assembleDebug assembleRelease
```

Requires JDK 17+ and Android SDK (`compileSdk 36`). For automated Windows release packaging with SHA-256 checksums:

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File .\build_release.ps1 -BuildBoth -NoPrompt
```

**Tech stack:** Kotlin 2.2 · Jetpack Compose · Material 3 · AppCompat Per-App Locales · WorkManager · Shizuku API · `minSdk 26` · `targetSdk 36`.

---

## License

Released under the [MIT License](LICENSE).

<sub>Keywords: Android Developer Options toggle · Quick Settings USB Debugging tile · Wireless Debugging tile · ADB tile Android · hide Developer Options Android · Shizuku WRITE_SECURE_SETTINGS · Android developer widget · open source Android tool</sub>
