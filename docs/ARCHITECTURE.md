# Alya Architecture

## Scope

Alya is a large-screen-first Android browser built with Kotlin, Jetpack Compose, isolated WebView tabs, push-to-talk speech recognition, TextToSpeech spoken feedback, scrolling/auto-scroll, and a modular AI action engine. It keeps the project in a single Gradle module while ownership boundaries remain clean and explicit.

## Ownership

- `MainActivity` owns the window, runtime `RECORD_AUDIO` permission launcher, `SharedPreferences` for user-supplied AI configuration, the appearance palette, the search engine, the sidebar-expanded preference, and the `BrowsingHistory` store, and composes `AlyaTheme` plus `AlyaBrowser`.
- `BrowserScreen` renders a single address toolbar with the AI entry point, back/forward/reload, and a triple-dot menu for a new incognito tab, History, Settings, and the light-theme toggle. It owns keyboard shortcuts (`Ctrl+L`, `Ctrl+T`, `Ctrl+Shift+N`, `Ctrl+W`, `Ctrl+R`, `Ctrl+H`, `Ctrl+B`, `Ctrl+Tab`/`Ctrl+Shift+Tab`, `Ctrl+Shift+A`, `Ctrl+Shift+S`, `Ctrl+,`, `Alt+Left/Right`) and voice/scroll controls. A focusable root receives initial focus so shortcuts work before any control is clicked. `VerticalTabRail` renders an expanded list (favicon, title, host, incognito mark, close control) or a collapsed icon rail; compact windows keep the rail collapsed and open the expanded list as a scrim-backed overlay. `FramedContent` insets pages and the home surface behind a gutter and rounded-corner mask. The address toolbar and rail are layered above the web content so the WebView surface cannot overdraw them. The AI Assistant appears as a side pane on `>= 840.dp` and as a bottom sheet on compact widths.
- `AlyaHomeScreen` renders the custom new-tab surface with the ALYA logo, engine-aware search, an incognito banner, and a six-site speed dial (ChatGPT, YouTube, GitHub, Reddit, Yandex, Abyssal) using real brand artwork, with dark ChatGPT/GitHub marks on the light theme. `SettingsOverlay` provides runtime appearance and search-engine selection plus browser/about information; `HistoryOverlay` lists recorded visits with reopen and clear actions.
- `AlyaTheme` exposes a `CompositionLocal` palette so Midnight, Catppuccin, and Daylight variants recolor the whole UI without restarting, selecting `lightColorScheme` for the light palette.
- `SearchEngine` and `SearchEngineSettings` define the six supported engines and the process-wide selection. `BrowserActionParser` and `AiActionValidator` build search URLs from the current engine, so the home screen, address bar, and AI actions stay consistent.
- `BrowserSessionHost` owns tab metadata (including the `incognito` flag, captured favicons, and page errors), one lazily created `WebView` per tab, smooth scrolling, configurable-speed auto-scroll (`Slow`, `Medium`, `Fast`), and bounded read-only page text extraction (`evaluateJavascript`). It tracks tab usage order so closing the active tab activates the most recently used remaining tab, and exposes next/previous tab selection for `Ctrl+Tab` cycling. Successful non-incognito page loads report the URL and title to `BrowsingHistory` through a callback. New tabs start blank so the Compose home surface is shown, and no WebView is created until the tab navigates. The WebView uses a white page canvas while first paint arrives, and the address field shows a loading spinner and progress line, matching standard browser loading behavior. New-tab icons use the dedicated `newtab.png` artwork. Releases every `WebView` and stops auto-scroll on `destroy()`.
- `BrowserActionParser` maps direct user text or final speech results (with optional `"Hey Alya"` / `"Alya"` wake-phrase stripping) to allowlisted `BrowserAction`s. Web searches use the selected `SearchEngine`; new tabs and last-tab resets land on the Alya home surface.
- `VoiceController` and `VoiceStateMachine` own `SpeechRecognizer` and `TextToSpeech` lifecycles on the main thread, preventing overlapping recognition requests and separating interim/final/speaking states.
- `AiOrchestrator`, `AiActionValidator`, and `OpenRouterClient` separate untrusted model JSON parsing, schema version 1 validation, allowlist authorization, and HTTPS transport.

## Browser security

- WebView JavaScript and DOM storage are enabled for ordinary site compatibility. No `addJavascriptInterface` bridge is exposed.
- WebView file/content access, mixed content, pop-ups, multiple windows, and geolocation are disabled. Only HTTP and HTTPS navigation is accepted.
- TLS certificate errors are canceled. Never add a certificate-error bypass.
- Web page content, URLs, redirects, titles, and model outputs are untrusted. `AiActionValidator` rejects unknown actions, wrong schema versions, oversized payloads, and non-HTTP(S) URLs.
- No API keys or provider secrets are bundled in the APK or repository. OpenRouter credentials are entered at runtime by the user and stored only in app-private `SharedPreferences`.
- Browsing history is stored only in app-private `SharedPreferences`, capped at 200 entries, and never reported to the AI engine. Incognito tabs skip history recording; they do not provide a separate WebView cookie jar, so document that limitation rather than implying full session isolation.

## Verification

- JVM unit tests (`app/src/test/`) cover `BrowserActionParser`, `BrowsingHistory` codec round-trips and malformed input, `TabOrder` MRU close/cycling behavior, `VoiceStateMachine`, `AiActionValidator`, and `AiOrchestrator` without network or hardware dependencies.
- Waydroid (`192.168.240.112:5555`) is used for APK installation, launch, UI layout, WebView navigation, scrolling/auto-scroll, keyboard/pointer, and Logcat verification.
