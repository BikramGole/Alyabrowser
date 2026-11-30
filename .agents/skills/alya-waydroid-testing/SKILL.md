---
name: alya-waydroid-testing
description: Use when preparing or running Alya Android builds, UI checks, or instrumentation tests on a Waydroid container.
---

# Alya Waydroid testing

## Purpose

Make Waydroid a useful Android validation target while recording exactly what the host can and cannot verify.

## When to activate

Activate for building, installing, launching, capturing, or diagnosing Alya on Waydroid. Load the official `android-cli` skill for Android CLI device commands and `android-profiler` for profiling.

## Technical guidelines

- Begin with `waydroid status`, `adb devices -l`, Android release, and display-size checks. A running container does not imply an authorized ADB device.
- Use an ADB serial only after it appears as `device`. Stop on `unauthorized` or `offline`; do not claim an install, test, screenshot, or device result succeeded.
- Resolve ADB authorization through the visible device prompt or the user's normal Waydroid setup. Do not use root, disable security, or change container configuration as a shortcut.
- Record Android release, density, resolution, host display/window size, and Waydroid/ADB state alongside visual results. If a property cannot be queried without elevated access, mark it unavailable rather than guessing.
- Use Waydroid for iterative UI and lifecycle checks, then retain emulator or physical-device coverage for platform services or hardware features Waydroid does not model.
- For Alya, exercise a large window first: resize, keyboard focus/navigation, pointer hover/click, touch, and foldable-like size changes where available. Do not infer physical tablet performance from a container.
- Store screenshots, traces, and logs outside the repository unless a reviewed fixture is intentionally added.

## Testing requirements

- Verify ADB readiness before every device run and capture the selected serial in the run notes.
- For a UI change, capture before/after screenshots at a recorded window size and inspect keyboard/pointer behavior as well as touch.
- For WebView, microphone, or permission behavior, keep a separate test of the Android service/dialog boundary; report Waydroid limitations explicitly.
- Report the exact commands and observations. Distinguish host setup, build result, app install/launch, and feature result.

## Common mistakes

- Treating `Session: RUNNING` or `Container: RUNNING` as proof ADB is usable.
- Ignoring an `unauthorized` ADB state or accepting it as a passing test.
- Inventing a display resolution from host monitor dimensions.
- Using root or dangerous container capabilities without a need.
- Reporting Waydroid results as equivalent to physical Android hardware.
