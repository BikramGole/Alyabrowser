# Android tooling reference

## Android CLI

The official Android CLI is installed at `~/.local/bin/android` and runs as version `1.1.16919734`. It detects the SDK root at `~/Android/Sdk`, currently with no installed SDK packages.

Useful discovery commands (`android skills list` without `--project` shows available skills; with the project and agent flags it shows installed project skills):

```sh
android --version
android info
android sdk list
android skills list --project=. --agent=codex
android skills list
android emulator list
```

For SDK setup, choose versions from the project's AGP/compile SDK decisions, then use `android sdk` or the official SDK tooling. Do not install everything or select a platform version by guesswork. Android CLI collects basic command/option usage metrics by default; `--no-metrics` disables collection.

Official references: [Android CLI overview](https://developer.android.com/tools/agents/android-cli), [CLI command reference](https://developer.android.com/tools/agents/android-cli/reference), [Android CLI installation](https://developer.android.com/tools/agents/android-cli#install-android-cli).

## Java, Kotlin, and Gradle

- OpenJDK 26.0.2.1 is available. Confirm the selected AGP's JDK range before relying on this version.
- No global Gradle or Kotlin compiler is installed. Add and commit a Gradle Wrapper as part of the Android project; keep Kotlin compiler/plugin versions in the build configuration.
- No project build can be run until the Android app and wrapper exist.

## ADB and Waydroid

Waydroid is installed and running. ADB currently reports it as `device`; it was `unauthorized` at the first check, so recheck authorization before each run.

Read-only checks:

```sh
waydroid status
adb devices -l
waydroid prop get ro.build.version.release
waydroid prop get ro.sf.lcd_density
```

Current Android release is 13 (SDK 33), physical display size is `1360x732`, and density is 180. These values were queried through ADB after the device became authorized. Do not infer Android dimensions from the host monitor or assume a running container is accessible.

## Git and GitHub

- Git 2.55.0 and GitHub CLI 2.100.0 are available.
- The repository's `main` branch tracks `origin/main`. Read the personal one-file-one-commit skill for staging, commits, and push decisions.
- Never place credentials from local OpenCode or CLI configuration in Alya files or command output.

## OpenCode and plugin notes

OpenCode 1.18.29 is installed with the `goal-opencode` and `opencode-wakatime` plugins configured, plus GitHub and Vercel MCP entries. The OpenCode config contains an inline credential-bearing Authorization header. Its value is intentionally omitted from all project docs; rotate that credential and move future credentials to a secret store or supported environment reference. No project-level OpenCode configuration is needed for Alya at this stage.
