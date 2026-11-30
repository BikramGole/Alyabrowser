# Android tooling reference

## Android CLI and SDK

The official Android CLI is installed at `~/.local/bin/android` (version `1.1.16919734`). It uses `~/Android/Sdk` and can inspect/operate on connected Android devices.

```sh
android --version
android info
android sdk list 'platforms/android-37.0'
android sdk list 'build-tools/37.0.0'
android sdk list 'platform-tools'
android emulator list
```

The repository has a pinned Gradle Wrapper. Build with `./gradlew assembleDebug`; do not depend on a global Gradle installation. SDK packages can be installed with the official CLI, for example `android sdk install platforms/android-37.0 build-tools/37.0.0 platform-tools`.

Official references: [Android CLI overview](https://developer.android.com/tools/agents/android-cli), [CLI command reference](https://developer.android.com/tools/agents/android-cli/reference), and [SDK package commands](https://developer.android.com/tools/agents/android-cli/commands/sdk).

## Java, Kotlin, and Gradle

- Gradle Wrapper: 9.4.1; AGP: 9.1.1; Kotlin and Compose compiler plugin: 2.2.10.
- Gradle runs on the installed JDK 26. Java source/target compatibility is 17.
- The debug artifact is `app/build/outputs/apk/debug/app-debug.apk`.
- The Wrapper distribution checksum is pinned in `gradle/wrapper/gradle-wrapper.properties`.

## Waydroid and ADB

Before every device run, confirm the ADB state is `device` and record the selected target:

```sh
waydroid status
adb devices -l
waydroid prop get ro.build.version.release
waydroid prop get ro.sf.lcd_density
adb -s <serial> shell wm size
adb -s <serial> shell wm density
```

Install and launch the debug APK using the Android CLI:

```sh
android run --device <serial> app/build/outputs/apk/debug/app-debug.apk
```

The verified Waydroid target is Android 13/API 33, 1360×732 at density 180. It is useful for first-pass layout and WebView checks, but it does not replace a physical tablet or verify microphone hardware/service behavior. Store captures and logs outside the repository unless explicitly reviewed as fixtures.

## Git

Git 2.55.0 and GitHub CLI 2.100.0 are installed. The personal one-file-one-commit skill is mandatory: read its full current instructions before repository changes, stage one explicit path, inspect the staged diff, commit per file, and push safely to the current task branch when appropriate. Never print or copy credentials from local CLI configuration into project files.
