---
name: alya-voice-system
description: Use when implementing or reviewing Alya speech input, SpeechRecognizer, voice command state, microphone permissions, text-to-speech, or audio lifecycle behavior.
---

# Alya voice system

## Purpose

Keep speech input and speech output predictable, user-controlled, and correctly tied to Android lifecycle and permission state.

## When to activate

Activate for push-to-talk, speech recognition, voice command parsing, wake-word proposals, spoken responses, microphone permission, or audio lifecycle work. Load `alya-ai-action-engine` when recognized speech can invoke an AI or browser action.

## Technical guidelines

- Make listening an explicit user-visible state with a clear way to stop. Ask for `RECORD_AUDIO` only when the user starts a microphone feature and explain the reason in product language.
- Keep recognition state explicit (idle, requesting permission, listening, processing, error/cancelled). Do not treat an interim hypothesis as a confirmed command.
- Create and call `SpeechRecognizer` on the main thread, register its listener before starting, wait for a final result or error before starting another request, and call `destroy()` when its owner is disposed.
- The platform recognizer may send audio to a remote service and is not designed for continuous recognition. Check on-device availability before offering it; describe limitations honestly. Do not add always-on wake-word behavior without a separately approved privacy, power, and lifecycle design.
- Handle permission denial, revocation, missing recognition service, network failure, no-match, cancellation, and API-level differences as normal states.
- Own `TextToSpeech` initialization and cleanup explicitly. Wait for successful initialization before speaking, stop when the owning session ends, and call `shutdown()` when the engine is no longer needed.
- Keep speech APIs behind a small interface so command parsing and UI state can be tested without a microphone or network service.
- Refer to the current [SpeechRecognizer API](https://developer.android.com/reference/android/speech/SpeechRecognizer) and [TextToSpeech API](https://developer.android.com/reference/android/speech/tts/TextToSpeech) when implementing platform calls.

## Testing requirements

- Unit-test the voice state machine for start, stop, final result, no-match, error, permission denial, and cancellation.
- Test that permission is requested at the user action, denial leaves the browser usable, and a second request cannot overlap an active recognizer.
- Verify activity recreation or window changes do not leave the microphone session orphaned or resume listening without user action.
- Keep an Android device/emulator smoke test for permission dialogs and recognizer/TTS service integration; state clearly when no authorized Android target is available.

## Common mistakes

- Starting recognition repeatedly without waiting for the prior final/error callback.
- Leaving recognizer or TTS resources alive after their owner is gone.
- Treating partial speech as final, or running a command before the user can review or correct it where the action needs confirmation.
- Assuming recognition is offline or continuously available on every device.
- Hiding microphone activity or retrying after a user has stopped listening.
