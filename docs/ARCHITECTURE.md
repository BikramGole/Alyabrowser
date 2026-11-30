# Alya Architecture

## Scope

Alya is a large-screen-first Android browser built with Kotlin, Jetpack Compose, isolated WebView tabs, push-to-talk speech recognition, TextToSpeech spoken feedback, scrolling/auto-scroll, and a modular AI action engine. It keeps the project in a single Gradle module while ownership boundaries remain clean and explicit.

## Ownership

- `MainActivity` owns the window, runtime `RECORD_AUDIO` permission launcher, `SharedPreferences` for user-supplied AI configuration, and composes `AlyaBrowser`.
- `BrowserScreen` renders the adaptive toolbar, tab strip, address bar, scroll/auto-scroll controls, keyboard shortcuts (`Ctrl+L`, `Ctrl+T`, `Ctrl+W`, `Ctrl+R`, `Ctrl+Shift+A`, `Ctrl+Shift+S`, `Alt+Left/Right`), and adaptive AI Assistant pane (side pane on `>= 840.dp`, bottom overlay on compact widths).
- `BrowserSessionHost` owns tab metadata, one `WebView` per tab, smooth scrolling, configurable-speed auto-scroll (`Slow`, `Medium`, `Fast`), and bounded read-only page text extraction (`evaluateJavascript`). Releases every `WebView` and stops auto-scroll on `destroy()`.
- `BrowserActionParser` maps direct user text or final speech results (with optional `"Hey Alya"` / `"Alya"` wake-phrase stripping) to allowlisted `BrowserAction`s.
- `VoiceController` and `VoiceStateMachine` own `SpeechRecognizer` and `TextToSpeech` lifecycles on the main thread, preventing overlapping recognition requests and separating interim/final/speaking states.
- `AiOrchestrator`, `AiActionValidator`, and `OpenRouterClient` separate untrusted model JSON parsing, schema version 1 validation, allowlist authorization, and HTTPS transport.

## Browser security

- WebView JavaScript and DOM storage are enabled for ordinary site compatibility. No `addJavascriptInterface` bridge is exposed.
- WebView file/content access, mixed content, pop-ups, multiple windows, and geolocation are disabled. Only HTTP and HTTPS navigation is accepted.
- TLS certificate errors are canceled. Never add a certificate-error bypass.
- Web page content, URLs, redirects, titles, and model outputs are untrusted. `AiActionValidator` rejects unknown actions, wrong schema versions, oversized payloads, and non-HTTP(S) URLs.
- No API keys or provider secrets are bundled in the APK or repository. OpenRouter credentials are entered at runtime by the user and stored only in app-private `SharedPreferences`.

## Verification

- JVM unit tests (`app/src/test/`) cover `BrowserActionParser`, `VoiceStateMachine`, `AiActionValidator`, and `AiOrchestrator` without network or hardware dependencies.
- Waydroid (`192.168.240.112:5555`) is used for APK installation, launch, UI layout, WebView navigation, scrolling/auto-scroll, keyboard/pointer, and Logcat verification.
