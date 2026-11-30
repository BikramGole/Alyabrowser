# Alya MVP architecture

## Scope

The first slice is a single-activity Android browser with a Compose control surface, independent WebView tabs, direct URL/search navigation, keyboard shortcuts, and explicit push-to-talk. It keeps the project in one Gradle module while ownership boundaries are still small. The first slice does not include an LLM provider, browser sync, bookmarks, downloads, private browsing, or wake-word detection.

## Ownership

- `MainActivity` owns the window and hosts the Compose UI. It requests microphone permission only after the user taps the microphone and owns the SpeechRecognizer for the composition lifecycle.
- `BrowserScreen` renders tab and navigation state, collects address input, and forwards user actions. It adapts the toolbar for compact and expanded window widths.
- `BrowserSessionHost` owns tab metadata and one WebView per tab. It resolves the currently active tab for navigation and releases each WebView when the browser owner is destroyed.
- `BrowserActionParser` maps direct text or final speech recognition results to an allowlisted `BrowserAction`. It does not execute model output and is not an LLM protocol.

## Browser security

- WebView JavaScript and DOM storage are enabled for ordinary site compatibility. No `addJavascriptInterface` bridge is exposed.
- WebView file/content access, mixed content, pop-ups, multiple windows, and geolocation are disabled. Only HTTP and HTTPS navigation is accepted by the browser session.
- TLS certificate errors are canceled. Never add a certificate-error bypass.
- Cleartext HTTP is permitted because this app is a general-purpose browser and users may navigate to HTTP sites. App-owned service traffic should use HTTPS.
- Web page content, URLs, redirects, and titles are untrusted. Model actions must use a separately validated typed interface and resolve their target tab immediately before execution.

## Voice and AI boundary

Voice is user-started and visible. The app requests `RECORD_AUDIO` when needed, consumes a final recognition result, supports cancellation, and destroys the recognizer with its owner. Recognition can depend on services installed on the device and may use network processing.

There is currently no model client. Before adding one, choose a provider/backend and define authentication, data minimization, schema versioning, action authorization, timeouts, retry policy, and confirmation rules. Never ship a provider secret inside the Android package.

## Next architecture steps

Before adding persistent tab state, downloads, or model tools, specify lifecycle restoration and platform-service behavior. Add focused parser/policy tests and device checks for WebView, voice permission, and recognizer integration. See `docs/DEVELOPMENT_WORKFLOW.md` for the expected test layers.
