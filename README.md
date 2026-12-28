# Alya Browser

Alya is an AI-powered, voice-controlled Android browser designed first for tablets, foldables, Chromebooks, laptops, and smart displays.

![Alya Browser home screen](docs/screenshots/home.png)

## Highlights

- **GeckoView engine.** Browse HTTP and HTTPS pages in isolated GeckoView sessions, with desktop mode enabled by default.
- **Custom home screen.** A responsive shortcut grid, engine-aware search, and the Alya logo on every new tab.
- **Adaptive layout.** Vertical tab sidebar or horizontal tab strip, a Firefox-style browser sidebar, and split-screen browsing for tablet and larger windows.
- **AI assistant and voice control.** Summarize, translate, extract key points, trigger scrolls, or browse by voice with `"Hey Alya"` / `"Alya"`.
- **Privacy first.** Strict Enhanced Tracking Protection, cookie isolation, HTTPS-Only Mode, Secure DNS, an encrypted password vault, and a password-protected site blocklist.
- **Offline extras.** A bundled chess engine, reader view, downloads, reading list, bookmarks, history, and WebExtension support.

## Browsing

- **Desktop mode.** Pages request desktop layouts through GeckoView's desktop user agent and viewport. Toggle it from the triple-dot menu or Settings → General; the choice persists and reloads the active page when changed.
- **Search.** Search from the home screen or address field with the selected engine (Google, Bing, DuckDuckGo, Yandex, Brave Search, or Ecosia; DuckDuckGo by default), or enter a web address.
- **Reader view.** Extracts the current page into a clean, scrollable overlay with independent light/dark reading controls. Web pages follow the app theme through `prefers-color-scheme`.
- **Auto-scroll.** Smooth scroll (`up`, `down`, `top`, `bottom`) and configurable-speed auto-scroll (`Slow`, `Medium`, `Fast`) via toolbar, voice, or `Ctrl+Shift+A`.
- **Navigation controls.** Back, forward, reload, stop, new tab, close tab, reader view, and download controls.
- **Loading behavior.** New tabs render the home surface immediately and GeckoView sessions are created lazily on first navigation. The page surface uses a white canvas while the first paint arrives, and the address field shows a loading spinner plus a progress line.

## Tabs and adaptive layout

- **Tab sidebar or top strip.** Choose a collapsible vertical sidebar or a horizontal top tab strip in Settings; the choice persists across launches.
  - The sidebar shows favicons, titles, hosts, incognito marks, close controls, and per-tab menus on wide windows. Long-press a tab to drag and reorder it.
  - Tabs can be grouped with a name, collapsed, renamed, moved between groups, or ungrouped, and rows animate as the list changes.
  - Compact windows keep a favicon rail that opens the expanded list as a scrim-backed overlay. The top strip keeps chips in view and scrolls to the active tab.
- **Browser sidebar.** Toggle vertical tabs with the button left of Back. The Firefox-style browser sidebar opens from the expanded vertical tab header and is only shown while vertical tabs are expanded. It sits beside the tab rail on wide windows and slides over content on phones, with a compact section rail for Bookmarks, History, Synced tabs, Reading list, and Extensions, a draggable width, and rounded edges. The open state, width, section, and saved reading-list pages persist. Synced tabs show an empty state because tab sync has no account backend yet.
- **Split screen.** Two independent panes on tablets and larger windows. Choose Split screen from the menu when two or more tabs are open; each pane tracks its own tab, and closing or activating a pane keeps the active tab in sync.
- **Adaptive chrome.** There is no branded top bar. A compact address toolbar carries a triple-dot menu for a new incognito tab, History, Bookmarks, Downloads, Extensions, Privacy & security, website notifications, Reader view, a desktop-site toggle, Settings, and the light-theme toggle, alongside a tab rail or top tab strip and a forward control on wider windows. Pages and the home surface render inside a rounded, inset frame. Compact windows collapse the sidebar to an icon rail, open the expanded tab list as a scrim-backed overlay, and fold the assistant into a bottom sheet. A single AI entry lives in the address field.
- **Picture-in-Picture.** `android:supportsPictureInPicture` keeps the active page playing in a floating window when switching apps.

## Home screen

- **Shortcut grid.** The grid flows from two to six columns as the window widens. Edit lets you add, rename, reorder, remove, or restore shortcut tiles; unknown sites use a globe glyph. New-tab icons use the dedicated `newtab.png` artwork, and the grid swaps in dark brand marks for ChatGPT and GitHub on the light theme.
- **Offline chess.** Play against a bundled engine from the home surface or browser menu with four difficulty levels, white or black, full rules (castling, en passant, promotion, checkmate, stalemate, and draw rules), click/tap and keyboard moves, undo, board flip, captured pieces, move history, draw offers, and resignation. No network connection or API key is required. The board uses the Lichess brown theme, `cburnett` piece set, and `lisp` sounds, with move, capture, check, checkmate, castle, draw, victory, and defeat audio; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## AI and voice

- **AI Assistant.** An adaptive pane (side pane on `>= 840.dp`, overlay on compact widths) supports page summarization, translation, key-point extraction, auto-scroll, and OpenRouter-compatible models using a user-supplied runtime API key (with local preview fallback when unconfigured).
- **Translation.** Translate the current page into a chosen language through the AI action engine, with page text sent only when the user starts the translation.
- **Push-to-talk.** Speech input via `SpeechRecognizer` with `"Hey Alya"` / `"Alya"` wake-phrase stripping, plus a `TextToSpeech` spoken feedback toggle.

## Data and extensions

- **Bookmarks, history, reading list, downloads.** Save and reopen bookmarks, browse history recorded per successful page load (with a History panel to reopen or clear entries), save pages to a reading list, and manage downloads with live progress. Downloads are stored in the app's external files directory. Incognito tabs are excluded from history and use GeckoView private sessions.
- **Extensions.** Install, enable, disable, and remove signed Firefox-compatible WebExtensions (`.xpi`) or the bundled sample; extension install prompts are gated by an explicit user action.
- **Installable web apps.** Install from a page manifest, open them from a dedicated overlay, and pin them to the launcher as shortcuts. Up to 50 installed web apps are persisted, and launch intents are validated before navigation.
- **Screenshots.** Capture the visible page area as a PNG and save it to `Pictures/Alya` (Android 10+) with an in-app preview and confirmation.
- **Notifications.** Website notifications are gated by Android `POST_NOTIFICATIONS`, with Ask/Allow/Block per-site defaults, an active-notification management surface, and click routing back to the source page.

## Privacy and security

- **Tracking protection.** Strict Enhanced Tracking Protection, first-party cookie isolation, and GeckoView's built-in disconnector lists block ads and cross-site trackers without a separate blocklist download. Extension installs require an explicit user action, optional permissions are denied, and release builds keep signature enforcement.
- **Privacy & security panel.** Configurable cookie policy, HTTPS-Only Mode (all windows by default), Do Not Track, Secure DNS (Cloudflare fallback), Global Privacy Control, Fission site isolation, and selective clearing of cookies, cache, history, and downloads.
- **Site permissions.** Per-kind defaults and remembered exceptions for camera, microphone, location, notifications, and clipboard. Camera and microphone requests map to Android runtime permissions, and clipboard access is blocked unless explicitly allowed.
- **Password vault.** An encrypted vault and GeckoView login autofill for HTTPS origins, backed by Android Keystore AES/GCM. Add, remove, or clear saved logins from the privacy panel.
- **Blocked sites.** Add domains in Settings → Blocked sites; blocked hosts and their subdomains are always denied with an in-page "Site blocked" notice. The blocklist is unlocked with a PBKDF2-hashed password stored only in app-private preferences.

## Appearance

Pick a theme in Settings: Midnight, Catppuccin Mocha, Macchiato, Frappé, or Daylight (light), plus the search engine and tab layout. All choices persist across launches.

## Keyboard shortcuts

| Shortcut | Action |
| --- | --- |
| `Ctrl+L` | Focus address field |
| `Ctrl+T` | New tab |
| `Ctrl+Shift+N` | New incognito tab |
| `Ctrl+W` | Close tab (activates the most recently used tab) |
| `Ctrl+R` | Reload |
| `Ctrl+H` | History |
| `Ctrl+Shift+D` | Bookmarks |
| `Ctrl+D` | Toggle bookmark for current page |
| `Ctrl+J` | Downloads |
| `Ctrl+B` | Toggle tab bar |
| `Ctrl+Tab` / `Ctrl+Shift+Tab` | Cycle tabs |
| `Ctrl+Shift+A` | Toggle auto-scroll |
| `Ctrl+Shift+S` | Toggle AI Assistant |
| `Ctrl+,` | Open settings |
| `Alt+Left` / `Alt+Right` | Back / forward |

## Build and test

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
