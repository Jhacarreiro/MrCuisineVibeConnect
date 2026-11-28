# Named themes implementation plan

Repository progress tracker, maintained with each implementation commit. This
records the work agreed in the conversation; it does not replace the unavailable
original `Toque_Themes_Implementation_Plan.md` attachment.

## Principles

Finish each slice with working, reviewable code. Keep responsibilities simple,
fix confirmed defects before dependent work, document intentional behaviour
changes, preserve supported workflows, and verify each slice before moving on.

## Progress

- [x] Step 1 — Audit the existing appearance system and establish the baseline.
- [x] Step 2 — Centralize Original, Light, Flat Dark and Christmas palettes;
  translate display names in French, English and Spanish (and other bundled languages).
- [x] Step 3 — Persist stable theme IDs; migrate the legacy light/dark preference;
  preserve existing accent and ring overrides; share restoration paths.
- [x] Step 4 — Expose named themes and a screen-colour reset in Settings;
  preserve the settings page across recreation and verify translated layouts.
- [x] Step 5 — Supply decorative ring defaults without changing status colours,
  brightness or explicit overrides; provide a separate opt-in ring-colour reset.
  Implementation and automated verification are complete.
- [ ] Step 6 — Complete companion compatibility review. Existing light/dark and
  accent-only behaviour already has regression coverage; keep older phones working.
- [ ] Step 7 — Complete device acceptance: Android 6/Connect and Smart appearance,
  shadow clipping, responsiveness, process restart/reboot, ring colours and standby.
- [ ] Step 8 — Prepare the upstream contribution after acceptance and scope review.

## Completed evidence

Steps 3 and 4 are on `codex/named-themes`:

- Step 3: `f2f324b1d4fa7d51655351d03945b45bcf985b01` — preference migration.
- Step 4: `de0de78c01aa76a8d6ef1473cea70f2db220aa54` — selector and screen reset.
- Step 4 checks: 571 core tests passed, 2 skipped; 22 focused Android tests passed;
  Connect and Smart release builds passed; FR/EN/ES native settings renders reviewed.

See [THEMES.md](THEMES.md) for behaviour contracts and per-step verification.

## Step 5 acceptance

- [x] Original/Light/Flat Dark retain white decorative defaults; Christmas uses
  warm yellow for awake and standby colours when status colours are disabled.
- [x] Unset tints follow the theme; explicit awake/standby tints and custom mixes survive.
- [x] Ring reset clears only tint overrides; screen reset does not touch the ring.
- [x] Brightness, legacy standby migration, off state and standby brightness clamp remain intact.
- [x] Existing ring driver retains status priority and suppresses redundant writes.
- [x] Ring controls and reset reviewed in French, English and Spanish.
- [x] Core tests, focused Android tests, and both release builds pass.

## Step 5 verification

- Core suite: 573 tests, 571 passed and 2 optional tests skipped.
- Focused Android suite: 29 passed, including ring defaults/overrides, LED write
  priority/deduplication, the existing knob screen, and theme/phone regressions.
- Connect and Smart release builds passed.
- Native FR/EN/ES ring settings renders reviewed at 1024×600 without clipped controls.
- Next: step 6, companion compatibility review. Device acceptance remains open.

## Deferred and pending

Home-screen image backgrounds remain a separate discussion with the creator.
No robot installation, real LED colour calibration, reboot validation or physical
performance measurement has been performed by these implementation steps.
