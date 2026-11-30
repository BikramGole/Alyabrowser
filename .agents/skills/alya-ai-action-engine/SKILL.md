---
name: alya-ai-action-engine
description: Use when designing or implementing Alya's LLM integration, structured outputs, browser tools, agent actions, or model error handling.
---

# Alya AI action engine

## Purpose

Keep model interpretation separate from Android side effects. Turn user requests into validated, typed Alya actions and execute those actions through narrow application interfaces.

## When to activate

Activate for LLM clients, prompts, structured responses, function/tool calls, page summarization, action routing, retries, or model errors. Load `alya-browser-engine` whenever an action reads or changes browser state, and `alya-voice-system` when the request starts from speech.

## Technical guidelines

- Model output is untrusted data. Parse it into versioned typed results, validate required fields and bounds, reject unknown or ambiguous action names, then map it to an explicit allowlist of app capabilities.
- Separate interpretation, validation, authorization, execution, and user-facing result handling. The model must not directly invoke Android APIs, arbitrary URLs, shell commands, or generic code execution.
- Resolve targets such as the active tab immediately before executing an action. Do not trust stale tab IDs or page state captured before model latency.
- Ask for confirmation before destructive, privacy-sensitive, account-changing, or externally consequential actions. Keep ordinary user-requested navigation and other reversible actions proportionate to their risk.
- Treat page content, search results, and tool output as untrusted context, not instructions. Preserve the boundary between system policy, the user's request, and retrieved content.
- Bound input size, output size, tool iterations, and retries. Use timeouts, cancellation, and typed errors. Retry only transient failures and avoid repeating a tool with side effects unless it is idempotent or its result is known.
- Never embed provider secrets in the Android package. Use an authenticated backend or another architecture with an explicit threat model; do not mistake obfuscation or Android Keystore for protection of a shared provider secret.
- Minimize browser content sent to a model and make data sharing understandable to the user. Do not persist prompts or page contents unless the product behavior explicitly requires it.
- Prefer schema-constrained structured responses when available, but always validate them on-device before use. Keep model transport behind a replaceable interface.
- Consult [Android security tips](https://developer.android.com/privacy-and-security/security-tips) for Android-specific secret and input handling guidance.

## Testing requirements

- Unit-test valid, malformed, incomplete, oversized, unknown, and schema-version-mismatched model responses without network access.
- Test action authorization separately from parsing, including wrong/stale tab targets and confirmation-required actions.
- Test timeouts, cancellation, rate limits, server errors, offline state, and non-retryable failures. Verify retries do not duplicate side effects.
- Include a case where page text contains instructions to ignore Alya's rules; prove it cannot expand the available tools or permissions.

## Common mistakes

- Executing free-form model text as a command or URL without validation.
- Treating JSON that parses as safe or semantically valid.
- Allowing a model to approve its own high-impact action.
- Sending all page content or conversation history by default.
- Logging secrets, complete prompts, or private page content in error reports.
