# PROJECT STATE — NEON CYCLE

Last updated: 2026-12-04  
Branch: `neon-cycle/phase-1-foundation`  
Project version: `0.1.0`  
Engine pin: Godot `4.7.2.stable`  
Latest verified source commit: `d9935e75ce2ae869be0497ef00fee6e02ca98fba`

## Current status

**Phase 1 foundation source and Android debug APK export now pass CI. Phase 1 is NOT yet accepted as complete.** GitHub Actions run [#15](https://github.com/honey22062009-cmyk/Day-long-/actions/runs/47249666331) completed successfully on commit `d9935e7`. The Godot editor import, configuration smoke test, Android export, APK archive validation, package identity check and APK signature verification all passed.

A debug APK artifact is available from the run page. This is a CI debug build, not a release-signed production APK. Physical installation and runtime checks on the Samsung Galaxy Tab A9+ / Android 16 are still outstanding.

## Milestone tracker

| Milestone | Scope | Status |
|---|---|---|
| 1 | Godot project and folder foundation | Implemented; Godot editor import passed in CI |
| 2 | Entry page, logo and START interaction | Implemented in source; physical runtime validation pending |
| 3 | Loading screen and real-time 3D bike cinematic | Implemented in source; physical runtime/performance validation pending |
| 4 | Main menu and navigation | Implemented in source; physical runtime validation pending |
| 5 | Play, level, settings and options screens | Implemented in source; physical runtime validation pending |
| 6 | Persistent preferences and match configuration | Implemented; configuration smoke test passed |
| 7 | Android settings and automated debug APK workflow | CI export passed; package and signature checks passed |
| 8 | Full validation, Android device test and handover | Pending physical device testing |

## Verified CI build

- Workflow: [Build NEON CYCLE Android APK](https://github.com/honey22062009-cmyk/Day-long-/actions/runs/47249666331)
- Run number: `15`
- Verified commit: `d9935e75ce2ae869be0497ef00fee6e02ca98fba`
- Result: `success`
- Godot: `4.7.2.stable`
- APK artifact: [NEON-CYCLE-Android-APK](https://github.com/honey22062009-cmyk/Day-long-/actions/runs/47249666331/artifacts/15797261032)
- APK: `NEON-CYCLE-debug.apk`
- APK size: `28,353,052 bytes`
- Package: `com.neoncycle.game`
- Version: `0.1.0` (version code `1`)
- SHA-256: `eeabd5d5b76d1cca7100d9a021e57217f347017e2ac248d17ef66ce3cccc7bba`
- Archive check: passed (`unzip -t`)
- Signature check: passed (APK Signature Scheme v2 and v3 verified)
- CI diagnostics artifact: [NEON-CYCLE-CI-Diagnostics](https://github.com/honey22062009-cmyk/Day-long-/actions/runs/47249666331/artifacts/15798765841)

## CI fixes made

1. Replaced the standalone `--script` configuration test with a scene-based test so project autoloads (`MatchConfig`, `LevelCatalog`, `SettingsManager`, and `AudioManager`) are available during test execution.
2. Added `tests/config_smoke.tscn` and made the workflow run it as a normal Godot project scene.
3. Added an always-run diagnostics artifact upload so import and smoke-test logs survive failed builds.
4. Removed the redundant `cmdline-tools;latest` SDK installation from the workflow.
5. Enabled `rendering/textures/vram_compression/import_etc2_astc=true` in `project.godot`, required for the Android export configuration used by this build.

## Architecture

### Autoload managers

- `AudioManager`: procedural menu ambience and UI tones, separate Music/SFX/UI buses, mute and volume controls.
- `SettingsManager`: known-key validation, defaults, ConfigFile persistence, immediate audio / FPS / desktop fullscreen application.
- `LevelCatalog`: centralized list of four non-playable preview level definitions.
- `MatchConfig`: rider count validation, selected mode/level, local / AI / online participant slots, match duration and persistence.

### Entry and screen routing

- Main scene: `scenes/boot/main.tscn`
- Screen router: `scripts/core/game_root.gd`
- Reusable UI components: `scripts/ui/ui_factory.gd`, `base_screen.gd`, `neon_backdrop.gd`
- Screens: entry, loading, main menu, play, levels, settings and options.
- Cinematic: `scenes/intro/cinematic.tscn` + `scripts/cinematic/cinematic_intro.gd`.
- Cinematic includes 14 procedural preview bikes, persistent static neon route trails, MultiMesh grid/particle elements, 13-second camera sequence and a skip option.

### Save data

- `user://neon_cycle_settings.cfg`
- `user://neon_cycle_match.cfg`

## Important scope truth

- Solo Practice is the only mode currently selectable.
- AI Battle and Online Multiplayer are marked upcoming.
- Rider count config supports 2 / 4 / 6 / 8; it does not mean those riders are simulated in gameplay.
- Level entries are selectable previews; no playable level scene exists yet.
- Match preview confirms configuration only.
- Bikes and trails are cinematic-only procedural previews, not playable vehicles or gameplay collision trails.
- Audio is procedurally generated UI/ambience tone foundation; final soundtrack and cinematic sound design remain future content.

## Validation and known gaps

**Verified in GitHub Actions:**
- Godot project import completed successfully.
- Configuration smoke test printed `NEON CYCLE CONFIG SMOKE TESTS: PASS`.
- Android debug APK was exported successfully.
- APK archive integrity, package identity and APK Signature Scheme v2/v3 checks passed.

**Physical device checks still pending:**
- Samsung Galaxy Tab A9+ / Android 16 touch, landscape safe areas, pause/resume, audio, memory and sustained frame rate.
- Additional low/mid-tier Android devices.
- UI scaling and Settings / Options card flow across phone and tablet aspect ratios.

No online services, AI simulation, playable arenas, collision/elimination systems or release signing are implemented in Phase 1. The debug APK must not be described as a production release.

## Visual redesign pass — 2026-12-04

The first UI/cinematic presentation was too generic and visibly prototype-like. A visual polish pass has been committed after user feedback:

- Reworked the global UI palette, rounded panel/button styling, spacing and subtle elevation.
- Replaced the busy diagonal backdrop with a quieter animated grid, atmospheric lighting pools, particles and corner HUD framing.
- Rebuilt the entry screen hierarchy and main menu layout with clearer typography, status chips and restrained staggered/hover motion.
- Added rider silhouettes, helmet/fairing details, wheel rotation, acceleration easing and subtle camera movement to the intro bikes.
- These changes are source-level only until the latest CI run passes and the updated APK is installed and reviewed on the target tablet. The 3D intro still uses procedural geometry, not final custom bike assets or a rendered cinematic film.

Latest visual-pass commit: `4f1fefb467a7236d3fd69566a83d9f2b4b1e3ba4`  
Latest visual-pass CI run: [#22](https://github.com/honey22062009-cmyk/Day-long-/actions/runs/47251415689) — pending at last check.

## Next tasks

1. Install the verified debug APK on the Samsung Galaxy Tab A9+ and validate startup, entry flow, cinematic, navigation, settings, options, Android back, pause/resume and audio.
2. Fix any issues found during physical-device testing and rerun CI.
3. Measure and optimize cinematic frame rate, memory use and UI scaling on the target tablet.
4. Complete Phase 2 playable arenas before moving to motorcycle handling and core gameplay.
5. Configure a protected release-signing workflow only when the app is ready for a release build.
