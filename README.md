# Alya Browser

Alya is an AI-powered, voice-controlled Android browser designed first for tablets, foldables, Chromebooks, laptops, and smart displays.

## Capabilities

- Browse HTTP and HTTPS pages in isolated WebView tabs.
- Search from the address field or enter a web address.
- Use back, forward, reload, stop, new tab, and close-tab controls.
- Smooth scroll (`up`, `down`, `top`, `bottom`) and configurable-speed auto-scroll (`Slow`, `Medium`, `Fast`) via toolbar, voice, or `Ctrl+Shift+A`.
- Keyboard shortcuts: `Ctrl+L` focus address, `Ctrl+T` new tab, `Ctrl+W` close tab, `Ctrl+R` reload, `Ctrl+Shift+A` toggle auto-scroll, `Ctrl+Shift+S` toggle AI Assistant, and `Alt+Left/Right` history.
- Push-to-talk speech input (`SpeechRecognizer`) with `"Hey Alya"` / `"Alya"` wake-phrase stripping and `TextToSpeech` spoken feedback toggle.
- Adaptive AI Assistant pane (side pane on `>= 840.dp`, overlay on compact widths) supporting page summarization, translation, and OpenRouter-compatible models using a user-supplied runtime API key (with local preview fallback when unconfigured).

## Build and Test

Install Android SDK Platform 37 and a Java 17 or newer runtime. This project uses Gradle Wrapper 9.4.1, Android Gradle Plugin 9.1.1, Kotlin 2.2.10, and Compose. Set `ANDROID_HOME`/`ANDROID_SDK_ROOT` or create an ignored `local.properties` with the SDK path, then run:

```sh
./gradlew assembleDebug testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project notes

- [Roadmap](docs/ROADMAP.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Development workflow](docs/DEVELOPMENT_WORKFLOW.md)
- [Development environment](docs/DEVELOPMENT_ENVIRONMENT.md)
- [Android tooling](docs/TOOLING.md)
- [Agent skills inventory](docs/SKILLS_INVENTORY.md)

Follow [AGENTS.md](AGENTS.md) before making changes. The maintainer's personal one-file-one-commit workflow is mandatory.
