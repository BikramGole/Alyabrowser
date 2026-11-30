# Alya agent rules

- Before changing Alya files, load the project skill that matches the work and the personal `one-file-one-commit` skill from `~/.agents/skills/one-file-one-commit/SKILL.md` (or `~/.codex/skills/one-file-one-commit/SKILL.md`). Do not copy, edit, or replace that personal skill. Follow its complete commit and push procedure; see [docs/DEVELOPMENT_WORKFLOW.md](docs/DEVELOPMENT_WORKFLOW.md).
- Keep Android code in Kotlin and follow the module boundaries and state ownership documented in [docs/DEVELOPMENT_WORKFLOW.md](docs/DEVELOPMENT_WORKFLOW.md). Keep platform work behind narrow interfaces and keep browser, AI, and voice lifecycles separately owned.
- Design tablet, laptop, Chromebook, foldable, and smart-board layouts first. Support mouse, keyboard, touch, stylus, resizing, and adaptive navigation; phone layouts remain supported.
- Treat web pages, page text, model output, and external intents as untrusted. Do not expose privileged native bridges to arbitrary web origins. Keep API secrets out of the app and repository. Request only permissions needed for a user-visible action.
- Add or update focused unit, Compose UI, integration, and device tests for changed behavior. Use Android emulator or Waydroid evidence for platform behavior and report unavailable device coverage honestly.
- Review and stage one file at a time. Never use force-push or rewrite history. Do not commit secrets, generated binaries, or local environment files.
- Read [docs/SKILLS_INVENTORY.md](docs/SKILLS_INVENTORY.md), [docs/DEVELOPMENT_ENVIRONMENT.md](docs/DEVELOPMENT_ENVIRONMENT.md), and [docs/TOOLING.md](docs/TOOLING.md) when setting up the environment or selecting tools.
