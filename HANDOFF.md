# Handoff: Aside

You are picking up a finished first draft of an Android app that **has never been built or run**. The previous session could not reach the Android build servers. Your job is to make it build, prove it works, fix what does not, then publish it to GitHub with a signed APK.

Read this file first. Then use `docs/SPEC.md` for any detail about looks or behavior. The design is in `docs/design-preview.png`.

---

## 1. What the user wants

- A texting app for their own thoughts. A new "message" asks for a **topic** where a phone number would go. Each topic is a thread they text themselves in, leave, and resume later.
- Swipe a thread away to archive it, as in Outlook.
- **It must look and feel like Google Messages.** They sent a screenshot, rejected an earlier, louder design, and liked the current one. Do not restyle it or "improve" it. Names are regular weight, previews are one line, rows are all 72 dp, the top band is gray.
- The only target is their Samsung Galaxy S23 (360 x 780 dp, Android 13 to 17).
- A **public** GitHub repo with a workflow that builds an APK and publishes it as a release they can download on the phone.
- They want a working result, not questions about design. Every design decision is already made in the spec.

They use Windows. Their PowerShell has `gh`, which they say is already logged in. This has not been confirmed: run `gh auth status`.

## 2. State right now

| Part | State |
|---|---|
| App code (all screens, about 3,500 lines) | Written. Never built by Gradle, never run |
| Tests | Written. Never run |
| Icons, font, app icon | Done and committed |
| Workflows | Pass `actionlint`. Never run on GitHub |
| Gradle wrapper | Committed, files taken from Gradle's own repo at tag v9.6.0 |
| GitHub repo, signing key, release | Not started |

**What was actually checked**

- Time, naming, search-preview, link and share logic (`domain/`): compiled and run, all checks passed.
- All 22 SQL queries were run against SQLite.
- All app and test code was type-checked with the real Kotlin 2.2.20 compiler against stand-ins generated from AndroidX's published API lists (main branch, so slightly newer than the pinned versions). A planted mistake was caught, so the check is real.

**What that check cannot see**

- Whether the pinned library versions resolve and work together
- `@Composable` rules, such as calling a composable from an ordinary lambda
- Resource linking, KSP and Room code generation, serialization code generation
- Anything about how it looks, moves or behaves

## 3. Do this, in order

1. **Look around.** `git log`, this file, `docs/design-preview.png`, then skim `docs/SPEC.md` sections 6 to 10 and 12.
2. **Tools.** You need JDK 21 and an Android SDK with `platforms;android-37.0`, `build-tools;36.0.0` and `platform-tools`. The user may already have an SDK in `%LOCALAPPDATA%\Android\Sdk`. Put its path in `local.properties` as `sdk.dir=C\:\\Users\\...` (this file is ignored by Git).
3. **Build:** `.\gradlew.bat assembleDebug`. Fix what breaks with the smallest change that works. Section 5 lists the likely spots.
4. **Test:** `.\gradlew.bat testDebugUnitTest`. When a test fails, decide whether the app or the test is wrong before changing either. The flow tests describe behavior the user asked for.
5. **Look.** The tests write pictures to `app/build/shots`. Open every one and compare it with `docs/design-preview.png` and the checklist in SPEC 13.3.
6. **Run it.** If an emulator or the user's phone is available over USB, install the debug build and use it. `scripts/device_check.py` drives an emulator and saves screenshots. The keyboard, the swipe and the back gesture can only be judged this way.
7. **Publish.** Section 6.
8. **Verify the published APK** with SPEC section 16. Copy `app/build/shots/home-light.png` to `docs/home.png` and show it in the README.

Commit in small steps. Keep a `NOTES.md` with what you changed from the spec and why.

## 4. How the code is laid out

```
app/src/main/java/app/aside/
  AsideApp.kt        AppContainer: database, settings, clock, appScope. No Hilt, on purpose
  MainActivity.kt    Theme, navigation, launcher shortcut
  data/              Data.kt (Room), ThreadRepository, SettingsRepository, Backup
  domain/            Timeline.kt (timestamps, grouping, names), TextTools.kt (search preview, links, share)
  ui/AsideNav.kt     Routes, screen transitions, the undo bar's position
  ui/home/           Main list. SwipeRow, ThreadRow, ThreadList. Its ViewModel also serves Archived
  ui/thread/         Thread and New thread are ONE screen (ThreadScreen, ThreadViewModel, Composer, Bubble)
  ui/search, ui/settings, ui/archive, ui/common, ui/theme
```

Decisions that look odd but are deliberate:

- **New thread and Thread are the same screen.** A thread with no texts shows the "To" header. Splitting them would close and reopen the keyboard on the first send.
- **`SwipeRow` replaces Material's `SwipeToDismissBox`**, which saves its state and leaves a blank row after Undo.
- **Anything that must not be lost runs in `container.appScope`**, not `viewModelScope`, which is cancelled as a screen closes.
- **`ensureThread()` holds a lock**, so a send and a save arriving together cannot create two threads.
- **The database is the only truth.** Archive writes at once, and Undo writes again.
- **Shrinking (R8) is off**, so that a release-only crash cannot reach the user's phone.
- **Links are matched by a strict pattern**, not Android's own, so "ok.now" in a casual text is not a link.
- **No permissions at all.** Never add `INTERNET`.

Small departures from the spec: the row menu and thread menu are at least 192 dp wide rather than exactly 192; Home and Archived share a ViewModel; the restore picker shows all files, because some file apps mislabel `.json`.

## 5. Where the first build may break

- **AGP 9 has Kotlin built in.** Do not add `org.jetbrains.kotlin.android`, `kotlinOptions` or `kapt`. Stay on AGP 9.5.x with Gradle 9.6.0. AGP 9.6 needs a newer Gradle.
- **Versions** in `gradle/libs.versions.toml` were read from release pages on December 25, 2026, but never resolved together. `androidx.test:core` 1.7.0 was from memory, so check it first if it fails.
- **`compileSdk = 37`**: if AGP cannot find the platform, install `platforms;android-37.0`.
- **`google_sans.ttf`** is a cut-down variable font. If weights 500 and 700 look the same as 400 in screenshots, the variation settings are not being applied.
- **Nested nullable composable lambda** in `AsideMenuItem` (`leadingIcon = icon?.let { { Icon(...) } }`). If type inference complains, write it as an `if`.
- **Text field with an existing draft:** `ThreadFlowTest` edits text with `performTextInput`, which inserts at the cursor.
- **`ScreenshotTest`** uses Roborazzi without its Gradle plugin. Recording is switched on by a system property in `app/build.gradle.kts`.
- **`TestApp` settings file:** each test makes a fresh DataStore file. If DataStore reports two stores on one file, that is where to look.

Things to check by hand, because no test covers them well: the bubble arrival animation plays once; the newest text stays visible above the keyboard; the row follows the finger without lag; no white flash when opening in dark mode; there is no double gap above the keyboard.

## 6. Publishing

**Do not push to `main` until the app builds and the signing key is set.** Every push to `main` publishes a release.

1. `gh auth status`. The token scopes must include `workflow`. If not, ask the user to run `gh auth refresh -h github.com -s workflow`.
2. Create the repo without pushing: `gh repo create aside --public --source=. --remote=origin`. If they already have an `aside`, use `aside-app`.
3. Push a branch first, so only the Check workflow runs: `git switch -c build`, `git push -u origin build`, then `gh run watch --exit-status`.
4. **Signing key. Once, ever.** Run `gh secret list` first. If `ASIDE_KEYSTORE_BASE64` exists, stop and never replace it. Android refuses an update signed with a different key, and the only way out is uninstalling, which **deletes everything the user has written**.

   PowerShell, from the repo root (not yet run by anyone):

   ```powershell
   $dir = "$HOME\aside-signing-key"
   if (Test-Path "$dir\aside.p12") { throw "Key already exists. Stop." }
   New-Item -ItemType Directory -Force $dir | Out-Null
   $bytes = New-Object byte[] 24
   [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
   $pw = -join ($bytes | ForEach-Object { $_.ToString('x2') })
   Set-Content "$dir\password.txt" $pw -NoNewline
   keytool -genkeypair -storetype PKCS12 -keystore "$dir\aside.p12" -alias aside -keyalg RSA -keysize 4096 -validity 20000 -storepass $pw -keypass $pw -dname "CN=Aside"
   gh secret set ASIDE_KEYSTORE_BASE64 --body ([Convert]::ToBase64String([IO.File]::ReadAllBytes("$dir\aside.p12")))
   gh secret set ASIDE_KEYSTORE_PASSWORD --body $pw
   keytool -exportcert -keystore "$dir\aside.p12" -storepass $pw -alias aside -file "$dir\cert.der"
   $print = (Get-FileHash "$dir\cert.der" -Algorithm SHA256).Hash.ToLower()
   [IO.File]::WriteAllText("$PWD\signing-cert-sha256.txt", "$print`n")
   ```

   Never print the password, and never commit anything from that folder. Do commit `signing-cert-sha256.txt`: the release workflow refuses to publish an APK that does not match it.
5. Merge `build` into `main` and push. Watch the Release workflow.
6. Download the published APK and check its signature and version. Then make a second small push and confirm the second release has a higher version code and the same signature.

Never force-push `main`: the version number is its commit count.

## 7. Tell the user at the end

- The link to the release, and that Auto Blocker must be off on the S23 to install it (Settings, Security and privacy, Auto Blocker)
- That `aside-signing-key` in their home folder must be copied somewhere safe, and why
- Anything you could not check
- That the repo has no license yet, which is their choice
