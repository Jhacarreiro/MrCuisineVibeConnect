# Themes: palette foundation and preferences (steps 2–3)

`Ui` owns the active `ThemePalette` and exposes the existing colour accessors.
The static definitions live alongside it in `ui/ThemePalette.kt`; there is no
second preference store, hardware writer or companion protocol change.

## Behaviour

- Original and Light keep their existing base colours, gradients, placeholder
  colours, warning washes and zero card elevation.
- `Ui.setTheme(Boolean)` remains the compatibility entry point and preserves
  the chosen accent. Preference-backed callers now restore through `Ui.applyPreferences`.
- `Ui.setTheme(String)` resolves a stable ID, applies its palette and selects its
  default accent. Unknown IDs select Original. This low-level API only changes memory; persisted selection uses
  `Prefs.selectTheme`, followed by `Ui.applyPreferences`.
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
- Selection controls remain step 4. Ring theme defaults and home-screen images
  are not implemented by this slice.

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

### Step 2 verification

With Gradle 8.13, JDK 17 and Android SDK/build-tools 34:

- `:core:test`: 573 tests, 571 passed, 2 skipped (opt-in benchmark and SDK twin).
- `:app:testDebugUnitTest` filtered to `ThemeCatalogTest`, `ThemePaletteTest`,
  `PhoneSetsAppearanceTest`: all 12 passed.
- `:app:assembleRelease`: Connect release build passed.

Those checks cover the palette foundation, not the preferences/selector
or real-device visual/performance acceptance. No app was installed on a robot.

## Step 3: saved preferences and migration

- `themeId` stores stable IDs, independent of translated labels. On first read,
  the old `lightTheme` Boolean becomes Light or Original. Unknown IDs are repaired
  to Original. Migration leaves accent, ring and all unrelated preferences intact.
- `Prefs.selectTheme` resets the screen accent to zero (the palette default) only
  when the resolved theme changes. Reselecting the same theme keeps the override.
  `resetThemeColours` clears only that accent override, never knob settings.
- Startup, local settings and both phone paths restore palette then accent through
  `Ui.applyPreferences`. Invalid accents resolve to the selected palette default.
- The legacy Boolean setter still keeps custom accents. A phone accent-only command
  retains named themes. Actual light/dark transitions map to Light/Original.
  The wire protocol is unchanged: named dark palettes report `dark`, and a redundant
  `dark` request remains a no-op, as required by the existing companion contract.
- `ThemePreferencesTest` covers migration, fallback, override ownership and reopening
  preferences; `PhoneSetsAppearanceTest` covers named-theme retention across activity
  recreation and an existing phone switching back to Light. A real process restart
  and robot reboot still require device acceptance; Robolectric is not that evidence.

### Step 3 verification

- `:core:test`: 573 tests, 571 passed, 2 skipped (opt-in benchmark and SDK twin).
- `:app:testDebugUnitTest` filtered to `ThemeCatalogTest`, `ThemePaletteTest`,
  `ThemePreferencesTest`, `PhoneSetsAppearanceTest`: all 19 passed.
- `:app:assembleRelease`: Connect release build passed.
- `:app:assembleRelease -PtoqueSmart=true`: Smart release build passed.

Step 3 implementation is complete. Next: step 4, the translated named-theme
selector and screen-colour reset control. Hardware acceptance remains pending.
