# HumanType: project context

Read this first when continuing the project. It records what exists, why it was built that way, and what is still unverified.
Last updated at the end of **Stage 3** (app version 0.3.0, build 3).

## 1. What HumanType is

An offline Android keyboard (Input Method Editor) that inserts user-prepared text into the focused field of another app one character at a time, using `InputConnection.commitText()`, never a clipboard paste.

- Package / applicationId: `com.humantype.keyboard`
- Native Android, Kotlin, Jetpack Compose (companion app), Material 3, Gradle (Kotlin DSL, version catalog)
- minSdk 26, targetSdk 37, compileSdk 37
- Offline-first. **No** permissions requested, no ads, no analytics, no network use.
- The keyboard UI itself is built with plain Android views (not Compose). The companion app is Compose.

## 2. How the user wants to work (important)

- Development is **staged**. Implement only the current stage. **Never start the next stage automatically.** Finish, report, and wait for feedback.
- Do not recreate the project. Inspect the existing source first. Preserve existing functionality.
- Each stage ends with: what was implemented, folder structure or changes, build result, APK location, how to install and test.
- Restrictions from the original brief: no unnecessary permissions or dependencies, no mock functionality that pretends to type, avoid unnecessary animation, modern minimal design.
- The user tests on a real Android device and reports back. They use Gboard as their other keyboard.

## 3. Stage history

| Stage | Scope | Status |
|---|---|---|
| 1 | Project foundation: themes, Home / Settings / About screens, navigation, placeholder keyboard preview, disabled Start Typing button | Written, **not built here** |
| 2 | Real IME: `InputMethodService`, manifest registration, `method.xml`, basic keyboard (letters, shift, symbols, space, backspace, enter, switch keyboard), real keyboard status in the Compose app | Written, **not built here** |
| 3 | Typing engine: in-keyboard editor, paste, Start / Stop, coroutine typing at a fixed 100 ms, Unicode-safe, safety checks | Written, **not built here** |
| 4+ | Not defined by the user yet. Ask them. Likely candidates they have hinted at: variable / human-like timing ("random typing delays" were explicitly deferred) | Not started |

## 4. THE BIG CAVEAT: nothing has been compiled

The cloud workspace used so far blocks `dl.google.com`, `plugins.gradle.org` and `repo.maven.apache.org` and has no Android SDK, so `gradle assembleDebug` fails at plugin resolution. Consequences:

- No code has been compiled, no unit test has been run, no APK has ever been produced here.
- The user was told this each stage and builds in Android Studio themselves.
- Only static checks were done: XML well-formedness, every `R.string` / `R.drawable` / `R.color` reference exists.
- **First thing to do in any session**: if network and an Android SDK are available, run `gradle testDebugUnitTest assembleDebug` and fix compile errors. If not, ask the user for their Android Studio build errors.
- The Gradle wrapper (`gradlew`, `gradle-wrapper.jar`) was never generated. Open the project in Android Studio, or run `gradle wrapper --gradle-version 9.6.0` once the network works.

### Versions chosen (partly unverified)

| Item | Value | Basis |
|---|---|---|
| Android Gradle Plugin | 9.5.0 | Android docs page (Oct 2026). Needs Gradle >= 9.6.0, JDK 17+ |
| Kotlin | 2.4.21 | kotlinlang release page also lists 2.5.0 (Dec 2, 2026) as latest stable. 2.4.21 was chosen as a conservative choice; bumping is probably fine |
| Compose BOM | 2026.12.00 | Android docs |
| compileSdk / targetSdk | 37 (Android 17) | Android docs API-level table |
| activity-compose 1.10.1, core-ktx 1.16.0, navigation-compose 2.9.0 | **not verified**, from memory | May need bumping if sync fails |
| kotlinx-coroutines-android | 1.10.2 | from memory, not verified |
| JUnit | 4.13.2 | |

AGP 9 has built-in Kotlin support, so `org.jetbrains.kotlin.android` is deliberately **not** applied. Only `org.jetbrains.kotlin.plugin.compose` is. If sync complains about Kotlin, check this first.

## 5. Project layout

```
HumanType/
├── CONTEXT.md                      (this file)
├── settings.gradle.kts, build.gradle.kts, gradle.properties, .gitignore
├── gradle/libs.versions.toml       version catalog (all versions live here)
└── app/
    ├── build.gradle.kts            versionCode 3, versionName 0.3.0
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml  MainActivity + the IME <service>
        │   ├── res/ (values, values-night, drawable, mipmap-anydpi-v26, xml/method.xml)
        │   └── java/com/humantype/keyboard/
        │       ├── MainActivity.kt          Compose host; refreshes keyboard status on resume / focus
        │       ├── core/                    AppInfo, KeyboardStatus, KeyboardSetup
        │       ├── navigation/              Destination, HumanTypeNavHost
        │       ├── ui/                      theme/, components/, home/, settings/, about/  (Compose)
        │       ├── ime/                     the keyboard (see below)
        │       └── typing/                  pure typing logic (see below)
        └── test/java/com/humantype/keyboard/
            ├── core/AppInfoTest, navigation/DestinationTest
            ├── ime/ImeLogicTest
            └── typing/TextUnitsTest, TypingEngineTest, EditorBufferAndSafetyTest
```

### Compose app (Stage 1, extended in 2)
- `HomeScreen`: branding, description, `KeyboardStatusCard` (real status: "Not enabled yet" / "Enabled, not selected" / "Active", with an Enable / Select / Switch button), static `KeyboardPreview`, a placeholder text editor, a **disabled** Start Typing button (typing happens from the keyboard, not the app), a Settings entry.
- `SettingsScreen`: enable keyboard row (opens Android's keyboard settings), choose keyboard row (picker), theme / privacy info, About entry.
- `AboutScreen`: version, build, package, min / target SDK, device Android version, stage note.
- Navigation has no transition animations by design. Theme follows the system light / dark setting, with no dynamic colour.
- `KeyboardSetup.status()` reads `InputMethodManager.enabledInputMethodList` and `Settings.Secure.DEFAULT_INPUT_METHOD`. It needs no permission.

### Keyboard (`ime/`)
- `HumanTypeInputMethodService`: the service. Owns the `EditorBuffer`, `TypingEngine` and a main-thread coroutine scope. Routes keys either to the **target** field (via `currentInputConnection`) or to the **editor buffer** (Edit mode only).
- `HumanTypeKeyboardView`: plain Views. Top: editor panel (status line, scrollable text box, Edit/Done, Paste, Clear, Start Typing / Stop). Bottom: key rows from `KeyboardLayouts`. Compact sizes when `screenHeightDp < 480`.
- `KeyboardLayouts` (pure): letters and symbols layers, row weights sum to 10, `initialLayer(inputType)` starts number / phone fields on symbols.
- `ShiftState` (pure): OFF / ONCE / LOCKED (double-tap locks). Sentence auto-capitalisation.
- `EnterKeyBehavior` (pure): uses the field's IME action unless `IME_FLAG_NO_ENTER_ACTION`, else a newline key event.
- `PanelUiState`: what the panel draws.
- Manifest: service with `android.permission.BIND_INPUT_METHOD` (a permission the *system* must hold to bind, not one the app requests), `android.view.InputMethod` action, `android.view.im` meta-data -> `res/xml/method.xml` (settings activity = `MainActivity`, one `en_US` subtype).
- Fullscreen / extract mode is disabled. The nav-bar inset is applied as bottom padding.

### Typing (`typing/`) (all pure Kotlin except `FieldSafety` constants)
- `TextUnits.split()`: splits into units that must never be broken: code points (surrogate pairs), combining marks, variation selectors, skin tones, ZWJ sequences, flag pairs, keycaps, tag characters. Self-contained, no ICU, so it behaves identically on the JVM and Android. `normalize()` turns CRLF and CR into LF.
- `TypingEngine(scope, intervalMs = 100)`: `start(text, sink)`, `stop(reason)`, `reset()`, `state: StateFlow<TypingState>`. Uses `delay()` (never blocks). First unit is inserted immediately, then 100 ms between units. Stops with `TARGET_LOST` if the sink returns false or throws. Launched with `CoroutineStart.ATOMIC` plus `ensureActive()` so a stop is never lost. `DEFAULT_INTERVAL_MS = 100` is the fixed test pace. **No random delays yet.**
- `TypingState`: `Idle`, `Typing(typed,total)`, `Finished(total)`, `Stopped(typed,total,reason)`. `StopReason`: `USER`, `FIELD_CHANGED`, `TARGET_LOST`.
- `EditorBuffer`: the in-keyboard text, a plain `String` with **no InputConnection**. Append and delete at the end only (no cursor movement). Max 10,000 chars. Backspace removes a whole grapheme.
- `FieldSafety`: `hasEditor(inputType)`, `isSensitive(inputType)` (password variations are refused).

## 6. Key design decisions (and why)

1. **The in-keyboard editor is a fake buffer, not an `EditText`.** An IME cannot give its own views an `InputConnection` the normal way, and doing so risks typing into itself. Keys go to the buffer only in Edit mode, so the keyboard's editor and the external field can never be confused.
2. **The InputConnection is never cached.** `commitToTarget()` reads `currentInputConnection` and `currentInputEditorInfo` on every insertion.
3. **`onFinishInput()` stops typing** (`FIELD_CHANGED`). This is deliberate, because a finished input means the connection is gone. Risk: some apps restart input mid-run and will cause an early stop (see section 8).
4. **Newlines are inserted with `commitText("\n", 1)`**, same as every other unit, to satisfy "commitText for each insertion". Single-line fields may ignore it.
5. **Ordinary keys are ignored while typing**, so user input cannot interleave with the typed text.
6. **Typing continues if the keyboard is hidden** (the connection is still valid), but it stops if the field or app changes.
7. **Password fields are refused**, and there is no attempt to bypass secure fields or app restrictions.
8. HumanType's own app is *not* blocked as a target. The "own editor" in the brief means the keyboard's buffer, which cannot be a target by construction.
9. Only one extra dependency was added beyond Compose / AndroidX: `kotlinx-coroutines-android`.

## 7. Testing guide (what the user does on device)

Enable: open HumanType app -> Enable HumanType -> switch on -> back -> Select HumanType (or use Settings > System > Keyboard).
Stage 3 workflow: open a text field in another app -> switch to HumanType -> tap the editor box (or Edit) -> type `Hello, this is my first HumanType test.` -> Start Typing -> text should appear progressively, about 10 characters per second. Also test a paragraph with punctuation and a newline, Stop mid-run, an emoji, a password field (must refuse), and switching back to Gboard via the globe key (long-press = picker).

Unit tests (should pass once built): shift states, layouts, enter behaviour, keyboard status, text splitting (emoji / ZWJ / flags / combining marks), typing order, stop and target-lost behaviour, editor buffer limits, field safety.

## 8. Known limitations and things to verify on device

- Never compiled (section 4). Expect possible small compile or sync errors.
- Some apps (certain WebViews, Flutter apps) call `restartInput` during typing. HumanType treats that as a field change and stops: "text field changed or closed".
- Keyboard is tall with the editor panel. The compact layout is untested on a real device.
- Bottom nav-bar inset handling may give too much or too little padding depending on the Android version.
- Editor has no cursor movement or selection. Edits happen at the end of the text only.
- The Android system may show the clipboard-access toast on Paste in some versions.
- Single English (`en_US`) layout, no suggestions, no autocorrect, no long-press accents, no haptic/sound settings.
- The Compose Home "Start Typing" button remains disabled on purpose.
- Typing speed is fixed at 100 ms, not user-configurable yet.

## 9. Conventions

- Keep logic that does not need Android types in pure Kotlin so it is unit-testable (`typing/`, `KeyboardLayouts`, `ShiftState`, `EnterKeyBehavior`).
- All user-facing text is in `res/values/strings.xml` (keyboard strings are prefixed `ime_`).
- Colours: Compose palette in `ui/theme/Color.kt`. Keyboard palette in `res/values/colors.xml` and `values-night/colors.xml` (`kb_*`).
- Never log typed text. Never store text on disk. Never add network access.
- Deliverables to the user so far were zips (`HumanType-stage1/2/3.zip`) because the workspace is not reachable by the user. If a build works, deliver the APK at `app/build/outputs/apk/debug/app-debug.apk`.
- Dates in this project are late December 2026.
