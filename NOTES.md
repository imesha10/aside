# Notes

## Where things stand

- Debug and release builds work. Lint: 0 errors.
- All 59 tests pass, and all 32 screenshots were checked against `docs/design-preview.png` and SPEC 13.3.
- The release APK asks for no internet permission.
- The emulator check passes: typing, sending, swipe, undo, dark mode, a draft after a force-stop, menus, back, search.
- The signing key exists and is in the repo secrets. Never replace it. First release: 1.0.7.
- `HANDOFF.md` describes the state before the first build. This file is newer.
- Not checked on a real Galaxy S23: how the swipe and animations feel, Samsung Keyboard, backup through the file picker.

## Changed from the spec

- `compileSdk` is 37.1, not 37. Compose 1.13.1 refuses to build against 37.0.
- Test classes run in two processes, so the suite finishes in about 35 seconds.
- `device_check.py` also force-stops the app and looks for the saved draft.

## Bugs found on the first run

- "Start thread" opened a screen that closed at once. `ThreadViewModel` stored its id under `threadId`, the name
  Navigation uses for the route argument, so every new thread read back id 0. It now has its own key.
- The "Start thread" button had no name for TalkBack while expanded. Material hides the label, so the icon carries it.

## Known differences in screenshots

- Menus show no shadow in the Robolectric pictures. They do on the emulator.
- The status bar is missing from the Robolectric pictures.
