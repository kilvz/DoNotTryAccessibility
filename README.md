# DoNotTryAccessibility

English edition of [Nitsuya/DoNotTryAccessibility](https://github.com/Nitsuya/DoNotTryAccessibility) — an Xposed module that hooks the Android system framework so apps believe accessibility is not enabled.

[![DoNotTryAccessibility English Edition](https://img.shields.io/badge/DoNotTryAccessibility-English%20Edition-blue?logo=github)](https://github.com/kilvz/DoNotTryAccessibility)
[![GitHub Release](https://img.shields.io/github/v/release/kilvz/DoNotTryAccessibility)](https://github.com/kilvz/DoNotTryAccessibility/releases)
[![Xposed Module](https://img.shields.io/badge/Xposed-Module-blue)](#requirements)
[![License](https://img.shields.io/github/license/kilvz/DoNotTryAccessibility)](https://github.com/kilvz/DoNotTryAccessibility/blob/main/LICENSE)
![Android SDK min 27](https://img.shields.io/badge/Android%20SDK-%3E%3D%2027-brightgreen?logo=android)
![Android SDK target 34](https://img.shields.io/badge/Android%20SDK-target%2034-brightgreen?logo=android)

-----

## What it does

Some apps read the accessibility state of your device and treat an enabled accessibility service as a reason to restrict features or refuse to run. This module hooks the Android system framework (`system_server`) and makes the apps you choose believe accessibility is turned off:

- `AccessibilityManagerService.addClient` reports that accessibility is not enabled.
- `AccessibilityManagerService.getEnabledAccessibilityServiceList` returns an empty list.
- `Settings.Secure` lookups for `accessibility_enabled` and `enabled_accessibility_services` report accessibility as disabled and the enabled service list as empty.

Apps you have not selected are unaffected, and accessibility services themselves keep working normally.

> **Warning**
> Blocked apps lose the ability to read accessibility state. This is by design of the Android Client SDK; if you want to have it both ways, you are on your own.

## Requirements

- Android 8.1 or newer (min SDK 27; target SDK 34)
- LSPosed or another Xposed framework with Xposed API 93+

## Install

1. Download the APK from [Releases](https://github.com/kilvz/DoNotTryAccessibility/releases) or [build it from source](#build).
2. Install the APK on the device.
3. Enable **DoNotTryAccessibility** in LSPosed. Its module scope is **System Framework** (`android`).
4. Reboot the device (or restart the system framework).
5. Open the app, choose **Manage Apps Config**, and tick the apps that should not be able to read accessibility.
   - **Export Config** and **Import Config** save and restore the app list as XML.
   - The filter button narrows the list to user apps, system apps, or all apps, and searches by app name or package name.
6. If the app reports **Module not fully activated**, restart the system and open it again.

The launcher icon can be hidden from the in-app display settings. If you hide it, reopen the module settings from LSPosed.

## Build

Requirements: JDK 17 and an Android SDK with platform 34.

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.

Release builds are signed with a keystore whose path comes from `KEYSTORE_FILE` (default: the bundled `key.jks`) and whose password comes from `KEY_ANDROID`. This fork's release workflow (`.github/workflows/release.yml`) reads them from the repository secrets `KEYSTORE_BASE64` and `KEY_ANDROID` when a `v*` tag is pushed, then publishes `DoNotTryAccessibility-<version>.apk` and `SHA256SUMS.txt` to [Releases](https://github.com/kilvz/DoNotTryAccessibility/releases).

## English edition notes

This fork keeps the upstream code and package name (`io.github.nitsuya.donottryaccessibility`) and makes the project English-first:

- Version `1.0.3-en` (versionCode 4), based on upstream `1.0.3`.
- English README and English comments in all source files.
- Fully English default UI strings. Upstream's default `xposed_desc` was still Chinese and is now translated.
- Fixed the default `export_success` string, which upstream displayed as "Import successful".
- Simplified Chinese localization (`values-zh-rCN`) is kept, so devices set to Chinese still show Chinese UI text.

## Credits

Original project and implementation by [Nitsuya](https://github.com/Nitsuya/DoNotTryAccessibility).

Thanks to the projects and resources this module builds on:

- [IAmNotDisabled](https://github.com/AoEiuV020/IAmNotDisabled)
- [AppErrorsTracking](https://github.com/KitsunePie/AppErrorsTracking)
- [YuKiHookAPI](https://github.com/HighCapable/YuKiHookAPI)
- [SweetDependency](https://github.com/HighCapable/SweetDependency)
- [AOSP](https://source.android.com/)
- [LSPosed](https://github.com/LSPosed/LSPosed)
- [Material](https://material.io/)

## License

[GPL-3.0](LICENSE). This repository is a modified fork of [Nitsuya/DoNotTryAccessibility](https://github.com/Nitsuya/DoNotTryAccessibility); the original license and copyright notices are preserved.
