# Agent skills inventory

Inventory checked on 2026-11-30. Skill availability depends on the coding agent and whether a plugin is enabled. Project skills under `.agents/skills/` are the workspace-level skills for Alya. Personal skills remain in the user's directories; none were changed.

## Mandatory personal workflow

The maintainer's full workflow is at `~/.agents/skills/one-file-one-commit/SKILL.md` and is mirrored at `~/.codex/skills/one-file-one-commit/SKILL.md`. Both copies were inspected and are identical. Load this skill before every Alya repository change and follow its complete rules for status inspection, preserving existing work, tests, diff/secret review, one-file staging and commits, safe pushing, and reporting. Do not copy, modify, overwrite, or replace it. Project summary: [Development workflow](DEVELOPMENT_WORKFLOW.md).

## Existing user-level skills

`~/.agents/skills/` contains 27 skills. `~/.codex/skills/` contains the same general-purpose set plus Codex system skills and `project-structure`; overlapping skills are mirrored copies. The following are useful in Alya work:

| Skill | Location | Purpose and Alya use |
|---|---|---|
| `one-file-one-commit` | Both user skill roots | **Mandatory** for all Alya repo changes; see above. |
| `accessibility` | Both | WCAG 2.2 audits; use for accessible browser controls, voice alternatives, and Compose UI review. |
| `api-design-principles` | Both | REST/GraphQL API contracts; use if Alya establishes a backend API. |
| `best-practices` | Both | General web security/quality; secondary for browser frontend or web code, not native Android architecture. |
| `security-review` | Both | Vulnerability reviews; load for an explicit or risk-driven Android/WebView/AI security review. |
| `tdd` | Both | Test-first implementation; load when requested or when the task is explicitly test-driven. |
| `design-mobile-apps` | Both | Mobile screen design; use as a design reference when planning Android UI, alongside Alya's large-screen priorities. |
| `design-taste-frontend`, `frontend-design`, `minimalist-ui`, `design-md` | Both | Web/visual design systems; use only for a browser-facing web UI or visual-design task. They do not replace adaptive Android guidance. |
| `web-design-guidelines` | Both | Web interface and UX review; use for web surfaces, not as a substitute for native Android accessibility checks. |
| `web-search` | Both | Search workflow; use for online research when needed. |
| `performance` | Both | Web performance optimization; use for web UI only. The Android profiler skill is more appropriate for native app performance. |
| `playwright-cli` | Both | Browser automation; use for Alya's web service/admin UI or web content tests, not Android WebView device coverage. |
| `improve-codebase-architecture` | Both | Architecture report workflow; optional only after meaningful code exists. |
| `Project Structure` / `project-structure` | `.agents` and `.codex` roots | Repository scaffolding; relevant only if repository structure or metadata is being reorganized. |

Other duplicated user skills are `database-design`, `neon`, `deploy-to-vercel`, `sentry-cli`, `docx`, `pdf`, `pptx`, `hyprland`, `find-skills`, and `vercel-react-best-practices`. Use only if Alya's chosen backend, deployment, monitoring, document, or web stack makes them relevant. Hyprland is host setup only. Document skills are unrelated to app implementation.

Codex-only system skills include `create-statusline`, `imagegen`, `openai-docs`, `review-agent`, `skill-creator`, and `skill-installer`. For Alya, use `skill-creator` only when changing skill instructions, `review-agent` only for authorized independent change reviews, and `imagegen` only when a raster asset is explicitly useful. The other system skills are not routine Android development tools.

## Installed project skills

These skills are installed in `.agents/skills/` and should be loaded by task, not all at once.

| Skill | Source | Load for |
|---|---|---|
| `adaptive` | Google Android | Compose layouts that adapt across tablet, foldable, desktop, and window sizes; large-screen-first Alya UI. |
| `navigation-3` | Google Android | Navigation, back stack, scenes, list-detail, and multi-pane browser/app navigation. |
| `android-cli` | Google Android | Android CLI install, SDK, emulator/device, build/run, preview, and official Android skill workflows. |
| `android-permissions-security` | Google Android | Manifest permissions and runtime permission flows, IPC boundaries. |
| `android-intent-security` | Google Android | Exported components, inbound intents, and intent redirection. |
| `testing-setup` | Google Android | Android testing strategy and test infrastructure setup. |
| `android-profiler` | Google Android | Perfetto, CPU, memory, startup, jank, or energy profiling. |
| `compose-focus-navigation` | Chris Banes | Keyboard, D-pad, TV/desktop focus, key handling and focus tests. |
| `compose-ui-testing-patterns` | Chris Banes | Compose semantics, interaction, screenshot, focus, and UI test shape. |
| `alya-browser-engine` | Alya | Browser sessions, WebView, tabs, navigation, browser-specific security. |
| `alya-ai-action-engine` | Alya | Structured model results, validation, authorization, tool execution and errors. |
| `alya-voice-system` | Alya | Speech recognition, microphone permissions, voice state and TTS lifecycle. |
| `alya-waydroid-testing` | Alya | Waydroid readiness, authorized ADB checks, large-window and device evidence. |

The official Android skills use Markdown and references. The selected Chris Banes skills are Markdown with focused reference files. No selected third-party skill includes executable scripts. Other upstream skills do include scripts; those were not installed or executed. Both skill repositories use Apache-2.0; the license text is included in [docs/licenses/APACHE-2.0.txt](licenses/APACHE-2.0.txt).

Android CLI formats the official `android-cli` skill for the selected agent during installation, so that file differs in formatting from the raw GitHub copy. The installed `navigation-3` bundle had one sample-code comment pointing at a missing relative `README.md`; it now links to the upstream recipe. Three upstream reference files also had trailing whitespace removed so staged patches pass `git diff --check`.

## Online candidates evaluated

| Repository | Maintainer/reputation | License and update | Contents and assessment |
|---|---|---|---|
| [android/skills](https://github.com/android/skills) | Official Android organization; 10.8k stars when checked | Apache-2.0; latest inspected commit `7f7b217` on 2026-11-23 | Modular Android guidance grounded in developer.android.com. Inspected all 40 skill entrypoints. Selected the seven listed above using `android skills add <id> --project=. --agent=codex`. Other skills cover unrelated credentials, Wear OS, Auto, XR, CameraX, Play billing, and Android-specific libraries. Upstream includes scripts for some unselected analysis/audit skills; none were executed. |
| [chrisbanes/skills](https://github.com/chrisbanes/skills) | Chris Banes, established Android/Compose maintainer; 1.2k stars | Apache-2.0; last repository commit observed 2026-11-28 | 22 Kotlin, Compose, concurrency, testing, and workflow skills. Installed the self-contained Compose focus-navigation and UI-testing pair using the documented `npx skills add` method, copied into the project for Codex. State/effects and coroutine/Flow skills were evaluated then removed because their companion links pull in additional workflow skills and scripts that are not needed in this setup. The upstream repo's `gradle-run` wrapper was not installed. |
| [yang1ming/android-harness](https://github.com/yang1ming/android-harness) | Community ADB testing harness | License/update not established in this review | ADB screenshots, UI inspection, and device automation; useful in concept but adds an executable harness and dependencies and cannot help while Waydroid ADB is unauthorized. Rejected for now; reconsider after an authorized emulator is available. |
| [bernaferrari/kmpwright](https://github.com/bernaferrari/kmpwright) | Community Kotlin browser automation library | Alpha; not yet on Maven Central per its skill | Targets WebView automation and agent browser control, but is a library-specific skill rather than general browser security/navigation guidance. Rejected until the project chooses that dependency. |
| [Calvaryyy/Ava](https://github.com/Calvaryyy/Ava) | Community Android AI agent application | License/reputation not established in this review | A project demonstrating speech, WebView and AI architecture rather than a focused reusable skill. Not used as architecture authority. |

The online search did not identify a maintained, reputable general-purpose Android WebView-security or SpeechRecognizer skill that improves on the official docs. The Alya-specific skills cover those recurring boundaries and link to Android primary references. OpenAI's cached `test-android-apps` plugin is also a candidate for future emulator QA if enabled; it is not currently an active plugin and assumes an authorized ADB target.

## Plugin and agent locations

| Location | Observed state | Alya relevance / loading guidance |
|---|---|---|
| Project `.agents/skills/` | 13 project skills after this setup; Android and Chris Banes installs plus Alya skills | Workspace-level discovery. Select by task using the table above. |
| `~/.agents/skills/` | 27 user skills | Personal agent skills; one-file workflow is mandatory. |
| `~/.codex/skills/` | 33 skills including mirrors and Codex system skills | Codex skill root; overlapping copies may duplicate the same instruction. Prefer one copy. |
| `~/.codex/vendor_imports/skills/` | 39 curated imported entrypoints | Includes security (`security-best-practices`, `security-threat-model`, ownership mapping), GitHub/CI, Figma, Playwright, deployment, Notion, and document skills. `speech` generates OpenAI API audio and `transcribe` handles audio transcription; neither is Android SpeechRecognizer guidance. Not all are installed as active workspace skills. Prefer Alya voice/security skills and primary Android docs for native app work. |
| `~/.codex/plugins/cache/` | Cached plugins: `plugin-management` 0.1.0, `visualize` 1.0.89, `work-pets` 0.1.6, bundled `codex-app-tools` 0.1.4, bundled `visualize` 1.0.37, and WakaTime 1.0.0 | `visualize` appears twice at different versions; choose the current curated plugin if a visualization task calls for it. Other plugins are not relevant to Alya implementation. |
| `~/.codex/.tmp/plugins/plugins/` | Cached marketplace source with 540 skill files across 45 plugin folders; not equivalent to all being enabled | Cached areas include Adobe, Airtable, Android QA, iOS/macOS/web, visualization, cloud providers, design, science, finance, office, CRM, and monitoring. Relevant candidate: OpenAI `test-android-apps` (MIT), with `android-emulator-qa` and `android-performance`. It has device automation and executable helpers; inspect before use and load only for authorized ADB testing. |
| OpenCode | 1.18.29; no `~/.opencode/skills` directory and no repo-level OpenCode config | User config JSON parses and package directories for `goal-opencode` and WakaTime are present; runtime plugin activation was not exercised. GitHub/Vercel MCP entries are configured. No Alya-specific OpenCode skills are installed. The config also contains an inline credential-bearing GitHub Authorization header; never copy it into project files and rotate it. |
| Repo instruction files | No root `AGENTS.md` existed before this setup; only nested instructions inside an unrelated Vercel React skill | The new root [AGENTS.md](../AGENTS.md) is the concise Alya instruction source. The nested Vercel guidance does not apply globally. |

## Overlaps and conflicts

- User-level `.agents` and Codex skill roots duplicate many skills; load one copy only. `Project Structure` and `project-structure` are similar names and can be confused.
- `vercel-react-best-practices` exists in both user roots and as plugin-cache `react-best-practices`; these instructions overlap, but Alya is not a React/Next.js project.
- `visualize` is cached in two versions. Plugin management and ordinary skills serve different tasks; do not load either for standard implementation.
- Android adaptive guidance and Alya's large-screen rule complement each other. Chris Banes focus and Compose testing skills add focused Compose detail; they do not supersede official Android APIs or Alya security decisions.
- Android's `appfunctions` skill is not installed: Alya's voice commands and internal browser tools are not automatically Android AppFunctions. Revisit only if the product exposes OS-integrated app functions.
- No conflict changes the mandatory personal one-file workflow. If a future skill conflicts with it or the project's security rules, follow the personal workflow and root `AGENTS.md`, then document the conflict.
