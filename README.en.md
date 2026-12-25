# Galaxy Update Guard

[日本語](README.md) · [English](README.en.md)

Galaxy Update Guard uses root access to pause Samsung Galaxy OS update services and restore their previous states. Google Play system updates and app updates are unaffected.

Galaxy Update Guard is part of [OneUI Mods](https://github.com/OneUI-Mods). It is not an official Samsung app.

## Requirements

- Installing **v0.1.15** requires Android 17 (API 37) or later (`minSdk 37` / `targetSdk 37`).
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

- **OS updates** shows the status and version of each update service. You can refresh the status and follow the on-screen guidance to restore the previous states.
- **Information** lets you choose the app language from **System default**, **日本語** (Japanese), and **English**.
  - Turn on **Material You (Dynamic Color)** to match the theme colors to your wallpaper on supported devices. The app uses the standard blue theme when the switch is off or the device does not support dynamic colors.
  - Open **Open-source licenses** to search a single full-screen list of licenses for the app and its libraries, then read or copy the license text.

## Privacy and safety

- The app does not access the internet or send analytics. It runs no persistent background service and performs no periodic polling.
- The app only changes whether the two update services are enabled. It leaves the OS, update files, and network settings unchanged.

## Development, issue reports, and licensing

To keep the release APK small, the build shrinks code with R8, removes unused resources, and includes only English and Japanese translations. The app uses Kotlin and AndroidX and bundles no native libraries (`.so`).

- For build and verification instructions, see the [developer guide (Japanese)](docs/development.md) and [build environment](docs/build-environment.md).
- Report bugs in [Issues](https://github.com/OneUI-Mods/galaxy-update-guard/issues). Include your device model, OS version, app version, update service versions, and steps to reproduce the issue.
- The app is distributed under the [MIT License](LICENSE). Library licenses and attributions are available in the app.
