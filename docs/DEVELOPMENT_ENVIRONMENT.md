# Development environment

Observed on 2026-11-30. Recheck tool versions when upgrading the Android toolchain.

## Host

| Component | Observed |
|---|---|
| Distribution / architecture | Arch Linux (rolling), x86_64 |
| Java | OpenJDK 26.0.2.1 |
| Gradle | Project Wrapper 9.4.1; first `assembleDebug` succeeded on Java 26 |
| Android Gradle Plugin | 9.1.1 |
| Kotlin / Compose compiler plugin | 2.2.10 |
| Compose BOM | 2026.03.01 |
| Git / GitHub CLI | Git 2.55.0 / `gh` 2.100.0 |
| Android CLI | 1.1.16919734 at `~/.local/bin/android` |
| OpenCode | 1.18.29 |

The project compiles Java bytecode against Java 17 while Gradle runs on the installed Java 26. No separate JDK 17 toolchain or system Gradle is needed. The wrapper verifies the Gradle 9.4.1 distribution with the published SHA-256 checksum.

## Android SDK

The Android CLI uses `~/Android/Sdk`. Installed packages:

| Package | Version |
|---|---|
| Android SDK Platform | 37.0 |
| Android SDK Build Tools | 37.0.0 and 36.0.0 (AGP installed 36.0.0 during the first build) |
| Android SDK Platform Tools | 37.0.3 |

The project compiles against API 37 and targets API 36, with minimum API 26. `local.properties` points Gradle at the local SDK and is ignored by Git. Other machines should set `ANDROID_HOME` or provide their own ignored `local.properties`.

The first build emitted an SDK XML version warning because the installed command-line tooling reads an SDK metadata version newer than its own parser. Build and packaging still completed successfully. Revisit the command-line tools package if that warning becomes operationally significant.

## Build verification

`./gradlew --no-daemon --console=plain assembleDebug` completed successfully. The debug APK is at `app/build/outputs/apk/debug/app-debug.apk` and build outputs are ignored by Git.

## Waydroid

- Waydroid 1.6.3, session and container running.
- Android 13 / API 33, density 180, physical display 1360×732.
- ADB serial `192.168.240.112:5555` reported `device` at the last check.
- The debug APK installed and launched. `com.alya.browser/.MainActivity` was the resumed activity and the process was alive. A screenshot was captured to `/tmp/alya-smoke.png` and inspected; it showed the browser toolbar and loaded Google page.
- This smoke check demonstrates one Waydroid window only. It does not establish physical tablet, microphone-service, or multi-window coverage.

Check ADB authorization and device details again before using Waydroid. Commands and limitations are in [TOOLING.md](TOOLING.md).

## Skills and agent setup

Review [SKILLS_INVENTORY.md](SKILLS_INVENTORY.md) for existing skills, relevant task mappings, and the mandatory personal one-file-one-commit workflow. Project-specific Android, browser, AI, voice, and Waydroid skills are under `.agents/skills/`.
