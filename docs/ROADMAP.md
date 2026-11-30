# Alya Browser Roadmap

## Milestone 1: Installable Browser MVP (Completed)
- Gradle 9.4.1 / AGP 9.1.1 / Kotlin 2.2.10 / Compose BOM 2026.03.01 single-module Android app (`minSdk = 26`, `targetSdk = 36`, `compileSdk = 37`).
- `BrowserSessionHost` with isolated `WebView` per tab, HTTP/HTTPS-only navigation, SSL error cancellation, and hardened `WebSettings`.
- `BrowserAction` & `BrowserActionParser` for `Navigate`, `Back`, `Forward`, `Reload`, `NewTab`, and `CloseTab`.
- `BrowserScreen` with adaptive compact/expanded toolbar (`>= 700.dp`), tab strip, address bar, progress bar, and keyboard shortcuts (`Ctrl+L`, `Ctrl+T`, `Ctrl+W`, `Ctrl+R`, `Alt+Left/Right`).
- `MainActivity` with `RECORD_AUDIO` runtime permission and push-to-talk `SpeechRecognizer` lifecycle.

## Milestone 2: Testing Foundation & Scrolling / Auto-Scroll (Next)
- Add JUnit unit test infrastructure (`app/src/test/`) for `BrowserActionParser`, scrolling/auto-scroll state, voice state machine, and AI action validation.
- Add scrolling (`ScrollUp`, `ScrollDown`, `ScrollToTop`, `ScrollToBottom`) and configurable-speed `AutoScroll` (`StartAutoScroll`, `StopAutoScroll`) to `BrowserSessionHost` and `BrowserScreen` (UI controls + keyboard/voice triggers).
- Verify on Waydroid (`1920x1080` / `1360x732`) with ADB and Logcat inspection.

## Milestone 3: Voice System & Text-to-Speech
- Extract explicit voice state machine (`Idle`, `RequestingPermission`, `Listening`, `Processing`, `Speaking`, `Error`) behind a testable interface.
- Integrate Android `TextToSpeech` with explicit initialization, stop/cancel, and `shutdown()` tied to lifecycle.
- Support natural-language wake-phrase stripping (`"Hey Alya, ..."` / `"Alya, ..."`) and spoken action confirmations/summaries.

## Milestone 4: Modular AI Action Engine & OpenRouter Integration
- Extend `BrowserAction` with `SummarizePage`, `TranslatePage`, `Scroll`, and `AutoScroll` actions.
- Implement `AiActionEngine` separating untrusted model output parsing, schema/bounds validation, authorization, and execution.
- Add OpenRouter-compatible HTTPS client (`OpenRouterClient`) using user-supplied runtime API key (never bundled in APK/repo), with local deterministic fallback when unconfigured.
- Safe, bounded read-only page text extraction via `WebView.evaluateJavascript` (no `addJavascriptInterface`).

## Milestone 5: Large-Screen AI Assistant Pane & Compose UI Tests
- Adaptive two-pane layout on tablets/laptops/desktops (`>= 840.dp` / `>= 700.dp`) with collapsible AI Assistant & Settings drawer/pane, and bottom sheet on compact phones.
- Add Compose UI tests (`app/src/androidTest/`) for adaptive layout, tab management, keyboard shortcuts, and assistant pane.
- Full Waydroid E2E verification across navigation, tabs, address bar, scrolling, auto-scroll, voice permission flow, AI action parsing, landscape/large-screen UI, keyboard, and mouse.
