# Galaxy Update Guard

[![GitHub stars](https://img.shields.io/github/stars/OneUI-Mods/galaxy-update-guard?style=flat-square&color=e0a500)](https://github.com/OneUI-Mods/galaxy-update-guard/stargazers)
[![GitHub release downloads](https://img.shields.io/github/downloads/OneUI-Mods/galaxy-update-guard/total?style=flat-square&color=007ec6)](https://github.com/OneUI-Mods/galaxy-update-guard/releases)
[![GitHub release](https://img.shields.io/github/v/release/OneUI-Mods/galaxy-update-guard?style=flat-square&color=2da44e)](https://github.com/OneUI-Mods/galaxy-update-guard/releases/latest)

[日本語](README.md) · [**English**](README.en.md) · [한국어](docs/README.ko.md) · [简体中文](docs/README.zh-CN.md) · [繁體中文](docs/README.zh-TW.md) · [Русский](docs/README.ru.md) · [Português (Brasil)](docs/README.pt-BR.md) · [Bahasa Indonesia](docs/README.id.md) · [Türkçe](docs/README.tr.md) · [Español](docs/README.es.md)

Galaxy Update Guard uses root access to pause Samsung Galaxy OS update services and restore their previous states. Google Play system updates and app updates are unaffected.

Galaxy Update Guard is part of [OneUI Mods](https://github.com/OneUI-Mods). It is not an official Samsung app.

## Requirements

- Installation requires Android 17 (API 37) or later (`minSdk 37` / `targetSdk 37`).
- You can pause update services only on Samsung Galaxy devices running Android 17 (API 37). Both Samsung OS update services must be installed as system apps.
- Use the device’s main user account. **Root access** is required to pause and restore services. Neither Xposed nor Vector is required.

## Installation and usage

1. Install the signed release APK from [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) or [Releases](https://github.com/OneUI-Mods/galaxy-update-guard/releases).
2. On the **OS updates** tab, turn on **Block OS updates** and grant access in your root manager. The app saves each service’s current state before stopping the services.
3. Tap **Refresh status** and check that both services show **Disabled**.
4. To lift the block, turn off **Block OS updates**. The app restores the states it saved, so services you had already disabled elsewhere stay disabled.

## Restoring services and limitations

> **Always restore the previous service states before uninstalling the app or clearing its data.** The block remains in effect even if temporary root access expires. You need root access again to lift it.

- If an older version paused only one service, tap **Restore previous state** to restore that service.
- If you see “Restore is not complete,” grant root access and tap **Restore previous state** on the **OS updates** tab to try again.
- The app cannot interrupt an update that is already being installed.
- The app does not cover carrier variants that use different update services, managed devices, or updates installed via USB or recovery mode.

## Interface and settings

The app uses Material 3 throughout. The main screen has two tabs.

- **OS updates** shows the status and version of each update service. You can refresh the status and follow the on-screen guidance to restore the previous states; recent operation errors are preserved even across automatic resume refreshes.
- **Information** provides an in-app language picker where you can select **System default** or any of the 10 supported languages.
  - Turn on **Material You (Dynamic Color)** to match the theme colors to your wallpaper on supported devices. The app uses the standard blue theme when the switch is off or the device does not support dynamic colors.
  - Open **Open-source licenses** to search a single full-screen list of licenses for the app and its libraries, then read or copy the license text.

## Supported languages

The app supports all 10 languages below:

- 日本語 / English / 한국어 / 简体中文 / 繁體中文 / Русский / Português (Brasil) / Bahasa Indonesia / Türkçe / Español

You can switch languages using the **in-app language picker** on the **Information** tab (all 10 languages + System default) as well as Android 13+ **Settings → Apps → App languages** (`android:localeConfig`).

## Privacy and safety

- The app does not access the internet or send analytics. It runs no persistent background service and performs no periodic polling.
- The app only changes whether the two update services are enabled. It leaves the OS, update files, and network settings unchanged.

## Development, issue reports, and licensing

To keep the release APK small, the build shrinks code with R8, removes unused resources, and includes only the 10 supported locale translations. The app uses Kotlin and AndroidX and bundles no native libraries (`.so`).

- For build and verification instructions, see the [developer guide (Japanese)](docs/development.md) and [build environment](docs/build-environment.md).
- Report bugs in [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues). Include your device model, OS version, app version, update service versions, and steps to reproduce the issue.
- The app is distributed under the [MIT License](LICENSE). Library licenses and attributions are available in the app.

## Support development

If this project helps you, consider supporting my work on [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Support development](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)
