# Alya Architecture

## Scope

Alya is a large-screen-first Android browser built with Kotlin, Jetpack Compose, isolated GeckoView sessions, push-to-talk speech recognition, TextToSpeech spoken feedback, scrolling/auto-scroll, WebExtensions, and a modular AI action engine. It keeps the project in a single Gradle module while ownership boundaries remain clean and explicit.

## Ownership

- `MainActivity` owns the window, runtime `RECORD_AUDIO` permission launcher, `SharedPreferences` for user-supplied AI configuration, the appearance palette, search engine, sidebar-expanded preference, tab-layout preference, and the `BrowsingHistory`, `Bookmarks`, `HomeLinks`, and `Downloads` stores. It composes `AlyaTheme` plus `AlyaBrowser`.
- `BrowserScreen` renders the address toolbar with the AI entry point, back/forward/reload, and a triple-dot menu for a new incognito tab, History, Bookmarks, Downloads, Extensions, Reader view, Settings, and the light-theme toggle. It owns keyboard shortcuts (`Ctrl+L`, `Ctrl+T`, `Ctrl+Shift+N`, `Ctrl+W`, `Ctrl+R`, `Ctrl+H`, `Ctrl+Shift+D`, `Ctrl+D`, `Ctrl+J`, `Ctrl+B`, `Ctrl+Tab`/`Ctrl+Shift+Tab`, `Ctrl+Shift+A`, `Ctrl+Shift+S`, `Ctrl+,`, `Alt+Left/Right`) and voice/scroll controls. A focusable root receives initial focus so shortcuts work before any control is clicked.
- `VerticalTabRail` and `HorizontalTabStrip` render the two persisted tab layouts. The rail expands to favicon/title/host rows or collapses to an icon rail; compact windows open the expanded list as a scrim-backed overlay. The strip uses scrollable chips and follows the active tab. `FramedContent` insets pages and the home surface behind a gutter and rounded-corner mask. The AI Assistant appears as a side pane on `>= 840.dp` and as a bottom sheet on compact widths.
- `AlyaHomeScreen` renders the custom new-tab surface with the ALYA logo, engine-aware search, an incognito banner, and a configurable shortcut grid. `HomeCustomizeOverlay` adds, removes, and restores links stored by `HomeLinks`; unknown hosts use a globe glyph. `SettingsOverlay` provides appearance, tab-layout, search-engine, and tracking-protection information; `HistoryOverlay`, `BookmarksOverlay`, and `DownloadsOverlay` provide their respective management surfaces.
- `ReaderOverlay` uses GeckoView page-text extraction to render a clean reading surface with independent light/dark controls. The app also updates GeckoView's preferred color scheme from `AlyaTheme` so web content receives a matching `prefers-color-scheme`.
- `AlyaTheme` exposes a `CompositionLocal` palette so Midnight, Catppuccin, and Daylight variants recolor the whole UI without restarting, selecting `lightColorScheme` for the light palette.
- `SearchEngine` and `SearchEngineSettings` define the six supported engines and the process-wide selection. `BrowserActionParser` and `AiActionValidator` build search URLs from the current engine, so the home screen, address bar, and AI actions stay consistent.
- `BrowserSessionHost` owns tab metadata (including incognito, loading/progress, navigation state, favicons, and page errors), one lazily created `GeckoView` plus `GeckoSession` per tab, smooth scrolling, configurable-speed auto-scroll, bounded page-text extraction, downloads, and WebExtension management. It tracks tab usage order so closing the active tab activates the most recently used remaining tab, and exposes next/previous tab selection for `Ctrl+Tab` cycling. Successful non-incognito page loads report the URL and title to `BrowsingHistory` through a callback. `onExternalResponse` forwards download responses to `Downloads`.
- `Bookmarks` and `HomeLinks` persist Base64-encoded records in app-private `SharedPreferences` using the same defensive codec pattern as `BrowsingHistory`. `Downloads` runs transfers on a worker thread, publishes progress on the main thread, writes into the app-specific external Downloads directory, and uniquifies filenames.
- `BrowserActionParser` maps direct user text or final speech results (with optional `"Hey Alya"` / `"Alya"` wake-phrase stripping) to allowlisted `BrowserAction`s. Web searches use the selected `SearchEngine`; new tabs and last-tab resets land on the Alya home surface.
- `VoiceController` and `VoiceStateMachine` own `SpeechRecognizer` and `TextToSpeech` lifecycles on the main thread, preventing overlapping recognition requests and separating interim/final/speaking states.
- `AiOrchestrator`, `AiActionValidator`, and `OpenRouterClient` separate untrusted model JSON parsing, schema version 1 validation, allowlist authorization, and HTTPS transport.

## Browser security

- GeckoView JavaScript and web fonts are enabled for ordinary site compatibility. No native JavaScript bridge (`addJavascriptInterface`) is exposed to arbitrary pages.
- Only HTTP, HTTPS, and internal `about` navigation is accepted; other schemes are denied. No certificate-error bypass exists.
- Enhanced Tracking Protection runs at the strict level with first-party cookie isolation. Safe browsing and GeckoView defaults remain enabled.
- WebExtension installs require an explicit user action through `approveNextInstall`; optional permissions are denied, and updates are allowed only when no new permissions are requested. Debug builds disable signature enforcement for local test XPIs; release builds keep signature enforcement.
- Downloaded files stay in the app-specific external Downloads directory until the user clears their entries. Downloads follow normal HTTP(S) navigation and do not expose a native bridge.
- Web page content, URLs, redirects, titles, and model outputs are untrusted. `AiActionValidator` rejects unknown actions, wrong schema versions, oversized payloads, and non-HTTP(S) URLs.
- No API keys or provider secrets are bundled in the APK or repository. OpenRouter credentials are entered at runtime by the user and stored only in app-private `SharedPreferences`.
- History, bookmarks, and home shortcuts are stored only in app-private `SharedPreferences`, capped defensively, and never reported to the AI engine. Incognito tabs use GeckoView private sessions and skip history recording.

## Verification

- JVM unit tests (`app/src/test/`) cover `BrowserActionParser`, `BrowsingHistory`/`Bookmarks`/`HomeLinks` codec round-trips and malformed input, `TabOrder` MRU close/cycling behavior, `VoiceStateMachine`, `AiActionValidator`, and `AiOrchestrator` without network or hardware dependencies.
- Waydroid (`192.168.240.112:5555`) is used for APK installation, launch, UI layout, GeckoView navigation, downloads, reader extraction, bookmarks, home customization, theme/color-scheme sync, WebExtension install/enable/disable/remove, scrolling/auto-scroll, keyboard/pointer, and Logcat verification.
