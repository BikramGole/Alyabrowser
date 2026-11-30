# Alya Browser

Alya is an Android browser designed first for tablets, foldables, Chromebooks, laptops, and shared displays. This repository currently contains the first installable MVP.

## MVP capabilities

- Browse HTTP and HTTPS pages in isolated tabs.
- Search from the address field or enter a web address.
- Use back, forward, reload, stop, and close-tab controls.
- Use keyboard shortcuts: `Ctrl+L` focus address, `Ctrl+T` new tab, `Ctrl+W` close tab, `Ctrl+R` reload, and `Alt+Left/Right` history.
- Tap the microphone for push-to-talk speech input. Recognized phrases can navigate/search or invoke the local browser commands `back`, `forward`, `reload`, `new tab`, and `close tab`.
- Resize the window; the toolbar and tab strip adapt to compact and expanded widths.

The MVP has no LLM provider or backend connected. Voice commands use a small, local typed action parser; the app does not send page contents to an AI service. Android's speech-recognition service may use a network service depending on the device and its configuration. There is no always-on microphone or wake-word listener.

## Build

Install Android SDK Platform 37 and a Java 17 or newer runtime. This project uses Gradle Wrapper 9.4.1, Android Gradle Plugin 9.1.1, Kotlin 2.2.10, and Compose. Set `ANDROID_HOME`/`ANDROID_SDK_ROOT` or create an ignored `local.properties` with the SDK path, then run:

```sh
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project notes

- [Architecture and MVP boundaries](docs/ARCHITECTURE.md)
- [Development workflow](docs/DEVELOPMENT_WORKFLOW.md)
- [Development environment](docs/DEVELOPMENT_ENVIRONMENT.md)
- [Android tooling](docs/TOOLING.md)
- [Agent skills inventory](docs/SKILLS_INVENTORY.md)

Follow [AGENTS.md](AGENTS.md) before making changes. The maintainer's personal one-file-one-commit workflow is mandatory.
