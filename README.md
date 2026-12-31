<p align="center">
  <img src="app/src/main/res/drawable-nodpi/aira_os_logo.png" alt="AiraOS Logo" width="180" />
</p>

<h1 align="center">AiraOS 1.0 (Nova)</h1>

<p align="center">
  <strong>Open-Source Mobile OS Layer powered by Android Kernel &amp; AiraUI</strong><br />
  Built with Kotlin &amp; Jetpack Compose · Designed for OLED &amp; Modern Android (No Root Required)
</p>

---

## Features

- **AiraOS Home Screen & Dock:** Clean iOS-inspired Home pages, floating Dock, Spotlight search, and optional Side App Library toggle (off by default in **AiraOS Settings**).
- **Control Center & Dynamic Island:** Pull down on Home or edge-swipe over apps for AiraOS Control Center, Notification Center, and interactive Dynamic Island popups (no root required).
- **AiraOS Settings (`AiraSettings`):** Grouped iOS-style settings UI with live **About AiraOS** hardware specs (Model, Android Base, RAM, Storage, Linux Kernel) and direct deep-links to native Android system services (Wi-Fi, Bluetooth, SIM, Battery, Developer Options).
- **AiraTerminal (Kali UI + AiraLang):** Built-in Kali Linux styled terminal with automatic Root / Non-Root detection and **AiraLang** pre-installed out of the box.

## Roadmap (Phase 2 — Native Google-Free Suite)

- **AirPiX** — Offline AiraOS Gallery
- **AiraFiles** — Native File Manager
- **AiraTunes** — Native Music Player with Dynamic Island Now Playing
- **AiraMaps** — OpenStreetMap-based Maps
- **AiraPhone & AiraContacts** — iOS-style Dialer & Contacts

## Install on Android (Including Xiaomi HyperOS — Non-Root)

1. Download **`AiraOS-debug-apk`** from [GitHub Actions](https://github.com/adameehanairaai/AiraOS/actions).
2. Install the APK on your phone.
3. Set **Default Home App** to **AiraOS** (in *AiraOS Settings -> Default Home App*).
4. Grant **Notification Center Access** and **Control Center Over Apps** inside **AiraOS Settings** for the full experience.

## Build from Source

```bash
git clone https://github.com/adameehanairaai/AiraOS.git
cd AiraOS
./gradlew :app:assembleDebug
```

## License

Released under the **MIT License**. See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
