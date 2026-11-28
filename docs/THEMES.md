# Theme foundation (step 2)

`Ui` owns the active `ThemePalette` and exposes the existing colour accessors.
The static definitions live alongside it in `ui/ThemePalette.kt`; there is no
second preference store, hardware writer or companion protocol change.

## Behaviour

- Original and Light keep their existing base colours, gradients, placeholder
  colours, warning washes and zero card elevation.
- `Ui.setTheme(Boolean)` remains the compatibility entry point and preserves
  the chosen accent. Existing screens and phone commands still use this path.
- `Ui.setTheme(String)` resolves a stable ID, applies its palette and selects its
  default accent. Unknown IDs select Original. This is an in-memory foundation;
  named selection/persistence and migration are planned for steps 3 and 4.
- `Ui.setAccent` retains colour-wheel validation. Invalid values use the active
  theme default. New dark palettes use readable text colour when an accent is
  too faint on their surfaces, gradients or translucent accent chips. Legacy
  light/dark accent rendering is intentionally preserved.
- Display names are translated at read time using French source keys and the
  existing `tr` system. English and Spanish are covered, as are the other bundled
  languages. IDs never depend on the current language.
- Christmas uses a vertical green background gradient and an optional card
  gradient/highlight with 2 reference pixels of native elevation. Flat Dark has
  no gradient variation or elevation. Only `Ui.card` opts into card effects;
  bespoke screen cards are not silently restyled. No geometry changes.
- Ring settings, persistence, selection controls and home-screen images are not
  implemented by this slice.

## Colour audit

Warning chips and the fault panel now read centralized Ui tokens. Remaining
fixed colours were inspected and retained deliberately: photo scrims and photo
initials, QR contrast, low-brightness standby, physical LED swatches, accent-wheel
selection marks, icon cutout paints, the pressed Turbo icon, and return-bubble
border. The scale's translucent warning wash retains its legacy tint. These
are not a claimed visual defect fix; any later changes need a concrete visual
reproduction and review. Existing muted text contrast is also not silently
changed. New palettes have separate normal/muted text contrast checks.

## Verification

- `ThemeCatalogTest`: pure JVM IDs/fallback, FR/EN/ES names, all bundled language
  key coverage, sampled gradient contrast, legacy rendering defaults.
- `ThemePaletteTest`: Robolectric compatibility API, named selection/fallback,
  actual Ui colour resolution, language switching and native card effects.
- Run the existing core I18n tests and appearance/companion tests as regressions.
- Device validation remains required for Android 6 shadow clipping, screen
  contrast and switching performance; this foundation does not claim it.

Exact source-to-palette comparison was also used during extraction to check
Original/Light base colours. The implementation intentionally does not expose
new themes in Settings until preference migration is ready.

### Verified for this slice

With Gradle 8.13, JDK 17 and Android SDK/build-tools 34:

- `:core:test`: 573 tests, 571 passed, 2 skipped (opt-in benchmark and SDK twin).
- `:app:testDebugUnitTest` filtered to `ThemeCatalogTest`, `ThemePaletteTest`,
  `PhoneSetsAppearanceTest`: all 12 passed.
- `:app:assembleRelease`: Connect release build passed.

These checks cover the palette foundation, not the future preferences/selector
or real-device visual/performance acceptance. No app was installed on a robot.
