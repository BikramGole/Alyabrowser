# Development workflow

## Project conventions

- Keep Android application code in Kotlin. Use clear boundaries between Compose UI, browser/session behavior, AI orchestration, and Android speech/platform services. UI renders immutable state and sends explicit events; lifecycle-bound work belongs to a lifecycle owner.
- No app architecture or library has been selected yet. Before introducing modules, persistence, a backend, or a model provider, check the task scope and document consequential choices rather than assuming them.
- Design for tablets, laptops, Chromebooks, foldables, and smart boards first. Test compact phone layouts as a supported size class. Include pointer, keyboard/focus, touch, and resizing behavior where the surface supports them. Load the official `adaptive` skill for adaptive Compose layout work and Chris Banes's `compose-focus-navigation` for keyboard/focus work.
- Web content, page text, links, external intents, and model responses are untrusted. Keep privileged browser actions behind typed, validated interfaces. Keep provider secrets out of the client and source control. Request permissions at the user action that needs them and explain their purpose.
- Keep browser tabs as independent state owners. Keep voice recognition and TTS resources lifecycle-bound. Separate model output validation from authorization and execution.

## Skill selection

Before implementation or review, load only the skills that directly match the task. Start with the project's Alya-specific skills for browser engine, AI actions, voice, and Waydroid. Add official Android and Compose skills as mapped in [SKILLS_INVENTORY.md](SKILLS_INVENTORY.md). Always load the personal one-file-one-commit skill before changing this repository.

## Testing expectations

- Run focused unit tests for parsing, navigation policy, action validation, and state machines.
- Run Compose UI tests for rendering, interaction, focus, pointer, and adaptive layout contracts.
- Run instrumentation or device checks for WebView, Android permission dialogs, recognizer/TTS services, and other OS boundaries.
- Use emulator or Waydroid for Android-specific behavior when available. Record the target, Android version, display/window size, commands, and actual result. Do not describe an unauthorized ADB target as tested.
- Run relevant checks before each commit as required by the personal workflow. Do not add tests that merely restate implementation details.

## Required Git workflow

The maintainer's complete `one-file-one-commit` skill is authoritative and lives in the user's skill directory; it is deliberately not copied into this repository. Read it before every Alya repository change. It requires repository/status inspection, protection of unrelated work, diff and secret review, one explicit file staged per commit, review of each staged patch, truthful descriptive messages, safe push checks, and an accurate final report. Never replace its instructions with this summary.

Practical consequences:

- Make exactly one commit per changed file, with one clear purpose. Stage each path explicitly and verify `git diff --cached --name-only` has exactly that path before committing.
- For multi-file changes, commit files in a logical order. Do not stage the whole worktree, manufacture empty commits, or bundle unrelated changes.
- Review `git diff`, `git diff --check`, and each staged diff. Check for credentials, local configuration, generated artifacts, and unrelated changes. Do not commit secrets or temporary environment output.
- Run relevant checks before committing. Never amend or rewrite existing history, force-push, or push to a protected/default branch where the project requires a pull request.
- Push only when the skill's branch/remote safety conditions are met. Report skipped/failed pushes and check results accurately.

## Preparation scope

Environment-preparation tasks should not start browser feature implementation. A separate user request authorizes implementation; follow the requested product slice and keep the work bounded to it.
