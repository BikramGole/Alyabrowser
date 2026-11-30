# Development environment

This records the environment observed on 2026-11-30. Recheck versions before choosing Android Gradle Plugin (AGP), Kotlin, and SDK targets; this repository does not yet contain an Android project or Gradle wrapper.

## Host

| Component | Observed |
|---|---|
| Distribution / kernel | Arch Linux (rolling), Linux 6.18.51-1-lts |
| Architecture | x86_64 |
| Java | OpenJDK 26.0.2.1 (`java` and `javac`) |
| Git | 2.55.0 |
| GitHub CLI | 2.100.0 |
| Android CLI | 1.1.16919734 at `~/.local/bin/android` |
| OpenCode | 1.18.29 |
| Node / npm / npx | Node 26.8.2 / npm 12.0.2 / npx 12.0.2 |

The Android CLI binary came from Google's official Linux x86_64 download at `https://dl.google.com/android/cli/latest/linux_x86_64/android`. Its SHA-256 at install time was `2aabb936c5e67d580ba164a9ee6c01e5142db55e2cd567b5c57a25d92b1b84cf4`.

The supplied official shell installer was inspected before installation. It downloads the same binary, moves it to `~/.local/bin`, edits a shell startup file if needed, and runs it. Because `~/.local/bin` was already on PATH, the binary was installed there directly without root or profile edits. Android CLI bootstrapped its embedded installation on first run and returned version 1.1.16919734.

## Android build tools

| Tool | Observed |
|---|---|
| Android SDK | Android CLI selects `~/Android/Sdk`; only CLI metadata is present, no SDK packages are installed |
| Android SDK Platform Tools / ADB | `android-tools` 37.0.0-5 is installed; `/usr/bin/adb` is available |
| Gradle | No system `gradle` command and no project wrapper yet |
| Kotlin compiler | No system `kotlinc`; Kotlin should be selected through the future project's Gradle plugin/toolchain |
| Android emulator | No `emulator` or `avdmanager` command found |
| Android Studio | No command found |
| Waydroid | Installed; see device status below |

The CLI SDK path exists but contains no installed build packages. Do not install arbitrary API/build-tools versions before the project chooses its AGP and compile SDK. Use Gradle Wrapper for project builds; a system Gradle install is not required.

## Waydroid

- `waydroid status`: session and container both `RUNNING`, vendor type `MAINLINE`, with an IP assigned.
- Android release `13` (SDK `33`), physical display `1360x732`, and density `180` were queried through ADB.
- Waydroid tools version is `1.6.3`. ADB now reports the Waydroid serial as `device`; it was `unauthorized` in the first check and became available during setup.

The target is currently available for checks; verify `adb devices -l` before each run because authorization can change. Do not treat the running container as physical-device coverage. See [Tooling](TOOLING.md) for commands and limitations.

## Next setup decisions

1. Choose the app's AGP and Kotlin versions, then confirm the project's JDK requirement. The installed JDK 26 has not been validated against a project build.
2. Install the matching Android SDK platform, build tools, and platform tools through Android CLI or official Android SDK tooling.
3. Add a Gradle Wrapper and use it for all project builds.
4. Authorize ADB for Waydroid or create a supported Android emulator before claiming device coverage.

See [Development workflow](DEVELOPMENT_WORKFLOW.md), [Tooling](TOOLING.md), and [Skills inventory](SKILLS_INVENTORY.md).
