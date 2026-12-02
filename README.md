# Alya Browser

Alya is an AI-powered, voice-controlled Android browser designed first for tablets, foldables, Chromebooks, laptops, and smart displays.

## Capabilities

- Browse HTTP and HTTPS pages in isolated WebView tabs.
- Start each new tab on a custom Alya home screen with engine-aware search, a six-site speed dial, and the real ALYA app logo.
- Search from the home screen or address field with the selected engine (Google, Bing, DuckDuckGo, Yandex, Brave Search, or Ecosia; DuckDuckGo by default), or enter a web address.
- Manage tabs in a collapsible vertical sidebar: an expanded list with favicons, titles, hosts, incognito marks, and close controls on wide windows, and a compact rail that opens a scrim-backed overlay on phones. The active tab is highlighted, and a new-tab action sits in the footer.
- Use back, forward, reload, stop, new tab, and close-tab controls.
- Smooth scroll (`up`, `down`, `top`, `bottom`) and configurable-speed auto-scroll (`Slow`, `Medium`, `Fast`) via toolbar, voice, or `Ctrl+Shift+A`.
- Keyboard shortcuts: `Ctrl+L` focus address, `Ctrl+T` new tab, `Ctrl+Shift+N` new incognito tab, `Ctrl+W` close tab (activates the most recently used tab), `Ctrl+R` reload, `Ctrl+H` history, `Ctrl+B` toggle the tab sidebar, `Ctrl+Tab`/`Ctrl+Shift+Tab` cycle tabs, `Ctrl+Shift+A` toggle auto-scroll, `Ctrl+Shift+S` toggle AI Assistant, `Ctrl+,` open settings, and `Alt+Left/Right` navigation.
- Browse history recorded per successful page load, with a History panel to reopen or clear entries. Incognito tabs are excluded from history and marked in the address field and tab rail.
- Pick an appearance theme in Settings: Midnight, Catppuccin Mocha, Macchiato, Frappé, or Daylight (light), plus the search engine. Both choices persist across launches.
- Push-to-talk speech input (`SpeechRecognizer`) with `"Hey Alya"` / `"Alya"` wake-phrase stripping and `TextToSpeech` spoken feedback toggle.
- Adaptive AI Assistant pane (side pane on `>= 840.dp`, overlay on compact widths) supporting page summarization, translation, key-point extraction, auto-scroll, and OpenRouter-compatible models using a user-supplied runtime API key (with local preview fallback when unconfigured).
- Adaptive UI without a branded top bar: the address toolbar carries a triple-dot menu for a new incognito tab, History, Settings, and the light-theme toggle, alongside a collapsible vertical tab sidebar and a forward control on wider windows. Pages and the home surface render inside a rounded, inset frame. Compact windows collapse the sidebar to an icon rail, open the expanded tab list as a scrim-backed overlay, and fold the assistant into a bottom sheet. A single AI entry lives in the address field.
- New tabs render the home surface immediately; WebView instances are created lazily on first navigation. The WebView uses a white page canvas while the first paint arrives, and the address field shows a loading spinner plus a progress line, matching standard browser loading behavior. New-tab icons use the dedicated `newtab.png` artwork, and the speed dial swaps in dark brand marks for ChatGPT and GitHub on the light theme.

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
