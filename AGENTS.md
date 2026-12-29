# AGENTS.md

Instructions for agents and maintainers working in this repository.

## What this repository is

DoNotTryAccessibility is a small Xposed module (Kotlin, Android) that hooks the Android system framework so selected apps cannot read accessibility state. This repository (`kilvz/DoNotTryAccessibility`) is an English edition fork of upstream `Nitsuya/DoNotTryAccessibility`, kept under GPL-3.0.

## Language policy

- Product source is English-only: README, docs, default UI strings in `app/src/main/res/values/`, code comments, commit messages and release notes.
- Chinese is allowed only as localization data in `app/src/main/res/values-zh-rCN/`.
- Run before every push: `python3 tools/english/check.py`.
- When porting upstream commits, translate any new Chinese comments or default strings to English. Update `app/src/main/res/values-zh-rCN/` when new or changed UI strings need a Chinese translation.

## Build

- Requires JDK 17 and Android SDK platform 34.
- `./gradlew assembleDebug` builds the debug APK; debug builds use the standard Android debug keystore.
- Release builds are signed with the keystore at `KEYSTORE_FILE` (default `key.jks`) and password `KEY_ANDROID`. Pushing a `v*` tag runs `.github/workflows/release.yml`, which uses the `KEYSTORE_BASE64` and `KEY_ANDROID` repository secrets and publishes the signed APK plus `SHA256SUMS.txt` to GitHub Releases.
- CI (`.github/workflows/ci.yml`) runs the English check and builds the debug APK on every push and pull request.
