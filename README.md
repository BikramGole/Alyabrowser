# Alya Browser

Alya is an AI-powered, voice-controlled Android browser designed first for tablets, foldables, Chromebooks, laptops, and smart displays.

## Capabilities

- Browse HTTP and HTTPS pages in isolated GeckoView sessions.
- Desktop mode is enabled by default: pages request desktop layouts through GeckoView's desktop user agent and viewport. Toggle it from the triple-dot menu or Settings → General; the choice persists and reloads the active page when changed.
- Start each new tab on a custom Alya home screen with engine-aware search, a responsive shortcut grid, and the real ALYA app logo. The grid flows from two to six columns as the window widens, and Edit lets you add, rename, reorder, remove, or restore shortcut tiles; unknown sites use a globe glyph.
- Search from the home screen or address field with the selected engine (Google, Bing, DuckDuckGo, Yandex, Brave Search, or Ecosia; DuckDuckGo by default), or enter a web address.
- Manage tabs in either a collapsible vertical sidebar or a horizontal top tab strip, switchable in Settings and persisted across launches. The sidebar shows favicons, titles, hosts, incognito marks, close controls, and per-tab menus on wide windows; drag a tab by long-pressing to reorder it. Tabs can be grouped with a name, collapsed, renamed, moved between groups, or ungrouped, and rows animate as the list changes. Compact windows keep a favicon rail that opens the expanded list as a scrim-backed overlay. The top strip keeps chips in view and scrolls to the active tab.
- Expand or collapse vertical tabs with the toggle left of Back. The Firefox-style browser sidebar opens from the button in the expanded vertical tab header and is only shown while vertical tabs are expanded. The browser sidebar sits beside the tab rail on wide windows and slides over content on phones, with a compact section rail for Bookmarks, History, Synced tabs, Reading list, and Extensions, a draggable width, and rounded edges. The open state, width, section, and saved reading-list pages persist. Synced tabs show an empty state because tab sync has no account backend yet.
- Use back, forward, reload, stop, new tab, close-tab, reader view, and download controls.
- Reader view extracts the current page into a clean, scrollable overlay with independent light/dark reading controls. Web pages follow the app theme through `prefers-color-scheme`.
- Save and reopen bookmarks, browse recorded history, save pages to a reading list, and manage downloads with live progress. Downloads are stored in the app's external files directory.
- Install, enable, disable, and remove signed Firefox-compatible WebExtensions (`.xpi`) or the bundled sample; extension install prompts are gated by an explicit user action.
- Smooth scroll (`up`, `down`, `top`, `bottom`) and configurable-speed auto-scroll (`Slow`, `Medium`, `Fast`) via toolbar, voice, or `Ctrl+Shift+A`.
- Keyboard shortcuts: `Ctrl+L` focus address, `Ctrl+T` new tab, `Ctrl+Shift+N` new incognito tab, `Ctrl+W` close tab (activates the most recently used tab), `Ctrl+R` reload, `Ctrl+H` history, `Ctrl+Shift+D` bookmarks, `Ctrl+D` toggle the current bookmark, `Ctrl+J` downloads, `Ctrl+B` toggle the tab bar, `Ctrl+Tab`/`Ctrl+Shift+Tab` cycle tabs, `Ctrl+Shift+A` toggle auto-scroll, `Ctrl+Shift+S` toggle AI Assistant, `Ctrl+,` open settings, and `Alt+Left/Right` navigation.
- Browse history recorded per successful page load, with a History panel to reopen or clear entries. Incognito tabs are excluded from history and use GeckoView private sessions.
- Pick an appearance theme in Settings: Midnight, Catppuccin Mocha, Macchiato, Frappé, or Daylight (light), plus the search engine and tab layout. All choices persist across launches.
- Push-to-talk speech input (`SpeechRecognizer`) with `"Hey Alya"` / `"Alya"` wake-phrase stripping and `TextToSpeech` spoken feedback toggle.
- Adaptive AI Assistant pane (side pane on `>= 840.dp`, overlay on compact widths) supporting page summarization, translation, key-point extraction, auto-scroll, and OpenRouter-compatible models using a user-supplied runtime API key (with local preview fallback when unconfigured).
- Adaptive UI without a branded top bar: a compact address toolbar carries a triple-dot menu for a new incognito tab, History, Bookmarks, Downloads, Extensions, Privacy & security, website notifications, Reader view, a desktop-site toggle, Settings, and the light-theme toggle, alongside a tab rail or top tab strip and a forward control on wider windows. Pages and the home surface render inside a rounded, inset frame. Compact windows collapse the sidebar to an icon rail, open the expanded tab list as a scrim-backed overlay, and fold the assistant into a bottom sheet. A single AI entry lives in the address field.
- New tabs render the home surface immediately; GeckoView sessions are created lazily on first navigation. The page surface uses a white canvas while the first paint arrives, and the address field shows a loading spinner plus a progress line, matching standard browser loading behavior. New-tab icons use the dedicated `newtab.png` artwork, and the shortcut grid swaps in dark brand marks for ChatGPT and GitHub on the light theme.
- Play offline chess against a bundled engine from the home surface or the browser menu. Four difficulty levels, white or black, full rules (castling, en passant, promotion, checkmate, stalemate, and draw rules), click/tap and keyboard moves, undo, board flip, captured pieces, move history, draw offers, and resignation work without a network connection or API key. The board uses the Lichess brown theme, `cburnett` piece set, and `lisp` sounds, with move, capture, check, checkmate, castle, draw, victory, and defeat audio; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- Strict Enhanced Tracking Protection, first-party cookie isolation, and GeckoView's built-in disconnector lists block ads and cross-site trackers without a separate blocklist download. Extension installs require an explicit user action, optional permissions are denied, and release builds keep signature enforcement.
- Privacy & security panel with configurable cookie policy, HTTPS-Only Mode (all windows by default), Do Not Track, Secure DNS (Cloudflare fallback), Global Privacy Control, Fission site isolation, and selective clearing of cookies, cache, history, and downloads.
- Site permission manager with per-kind defaults and remembered exceptions for camera, microphone, location, notifications, and clipboard. Camera and microphone requests map to Android runtime permissions, and clipboard access is blocked unless explicitly allowed.
- Split-screen browsing with two independent panes on tablets and larger windows. Choose Split screen from the menu when two or more tabs are open; each pane tracks its own tab, and closing or activating a pane keeps the active tab in sync.
- Picture-in-Picture support (`android:supportsPictureInPicture`) so the active page keeps playing in a floating window when the user switches apps.
- Install installable web apps from a page manifest, open them from a dedicated overlay, and pin them to the launcher as shortcuts. Up to 50 installed web apps are persisted, and launch intents are validated before navigation.
- Capture the visible page area as a PNG and save it to `Pictures/Alya` (Android 10+) with an in-app preview and confirmation.
- Translate the current page into a chosen language through the AI action engine, with the page text sent only when the user starts the translation.
- Website notifications gated by Android `POST_NOTIFICATIONS`, with Ask/Allow/Block per-site defaults, an active-notification management surface, and click routing back to the source page.
- Encrypted password vault and GeckoView login autofill for HTTPS origins, backed by Android Keystore AES/GCM. Users can add, remove, or clear saved logins from the privacy panel.
- Password-protected site blocklist. Add domains in Settings → Blocked sites; blocked hosts and their subdomains are always denied with an in-page "Site blocked" notice. The blocklist is unlocked with a PBKDF2-hashed password stored only in app-private preferences.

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
