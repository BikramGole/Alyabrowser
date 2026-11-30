---
name: alya-browser-engine
description: Use when designing, implementing, reviewing, or testing Alya's Android browser engine, WebView integration, navigation, tabs, downloads, or browser security.
---

# Alya browser engine

## Purpose

Guide browser-specific Android work in Alya. The engine owns browser navigation and web content; app UI and AI actions interact with it through explicit interfaces.

## When to activate

Activate for WebView configuration, page navigation, browser history, tabs, downloads, external links, browser lifecycle, or browser security. Load the official Android `android-intent-security` skill when exported components or inbound intents are part of the change. Load `adaptive` for browser UI layout work.

## Technical guidelines

- Keep WebView instances and their navigation state owned by a browser tab/session abstraction. Keep rendering and browser controls outside that owner.
- Treat every remote page, redirect, URL, title, and page script as untrusted. Validate schemes and hand off external schemes through a narrow, user-visible policy.
- Enable JavaScript only where browser compatibility requires it. Never expose an app-wide privileged JavaScript interface to arbitrary internet pages. If a native messaging feature is required, scope its origin allowlist and methods narrowly, validate every message, and keep it separate from general browser content.
- Keep file/content access, mixed content, downloads, pop-ups, geolocation, and permission grants disabled or denied by default until an explicit Alya feature requires them. Use the narrowest per-origin and per-action grant available.
- Cancel certificate errors; do not teach code to bypass TLS failures. Keep app-owned network calls on HTTPS. Treat normal user navigation to HTTP as a product policy decision and do not silently turn it into privileged app traffic.
- Keep browser history and back handling deterministic across tabs. A page back action, closing an overlay, and leaving the app must have distinct owners and tests.
- Do not use a WebView JavaScript bridge as the AI action API. Route typed app actions through the browser/session interface and verify the target tab at execution time.
- Follow Android's current WebView guidance for APIs and lifecycle details: [Build web apps in WebView](https://developer.android.com/develop/ui/views/layout/webapps/webview), [WebView native bridge risks](https://developer.android.com/privacy-and-security/risks/insecure-webview-native-bridges), and [WebView API reference](https://developer.android.com/reference/android/webkit/WebView).

## Testing requirements

- Cover load, redirect, error, reload, history, back, tab isolation, and lifecycle restoration with focused tests.
- Verify untrusted pages cannot invoke native app capabilities; exercise disallowed schemes, redirects, SSL errors, and origin changes.
- Test browser controls with keyboard and pointer input on a large window as well as touch input. Keep a device smoke test for WebView behavior that unit tests cannot establish.

## Common mistakes

- Adding `addJavascriptInterface` to a WebView that can show arbitrary websites.
- Treating page text or a URL supplied by a model as trusted.
- Sharing a single WebView's state between tabs or retaining it past its lifecycle without an explicit owner.
- Handling every back event at the activity level without asking the active tab or overlay first.
- Granting WebView permissions globally or ignoring TLS certificate errors.
