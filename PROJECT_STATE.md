# PROJECT STATE — NEON CYCLE

Last updated: 2026-12-02  
Branch: `neon-cycle/phase-1-foundation`  
Project version: `0.1.0`  
Engine pin: Godot `4.7.2.stable`

## Current status

**Phase 1 foundation implementation is in progress. It is not accepted as complete.** Source and build configuration are being established on the development branch. No APK is considered available until GitHub Actions exports, verifies, and uploads it.

## Milestone tracker

| Milestone | Scope | Status |
|---|---|---|
| 1 | Godot project and folder foundation | Implemented in source; engine import validation pending |
| 2 | Entry page, logo and START interaction | Implemented in source; runtime validation pending |
| 3 | Loading screen and real-time 3D bike cinematic | Implemented in source; runtime/performance validation pending |
| 4 | Main menu and navigation | Implemented in source; runtime validation pending |
| 5 | Play, level, settings and options screens | Implemented in source; runtime validation pending |
| 6 | Persistent preferences and match configuration | Implemented in source; smoke test pending |
| 7 | Android settings and automated debug APK workflow | Workflow configured; APK export pending |
| 8 | Full validation, Android device test and handover | Not started |

## Architecture

### Autoload managers

- `AudioManager`: procedural menu ambience and UI tones, separate Music/SFX/UI buses, mute and volume controls.
- `SettingsManager`: validated known setting keys, defaults, ConfigFile persistence, immediate audio / FPS / desktop fullscreen application.
- `LevelCatalog`: centralized list of four non-playable preview level definitions.
- `MatchConfig`: rider count validation, selected mode/level, local / AI / online participant slots, match duration and persistence.

### Entry and screen routing

- Main scene: `scenes/boot/main.tscn`
- Screen router: `scripts/core/game_root.gd`
- Reusable UI components: `scripts/ui/ui_factory.gd`, `base_screen.gd`, `neon_backdrop.gd`
- Screens: entry, loading, main menu, play, levels, settings and options.
- Cinematic: `scenes/intro/cinematic.tscn` + `scripts/cinematic/cinematic_intro.gd`.

### Save data

- `user://neon_cycle_settings.cfg`
- `user://neon_cycle_match.cfg`

## Important scope truth

- Solo Practice is the only mode currently selectable.
- AI Battle and Online Multiplayer are marked upcoming.
- Rider count config supports 2 / 4 / 6 / 8; it does not imply all riders are currently simulated.
- Level entries are selectable previews; no playable level scene exists yet.
- Match preview confirms configuration only.
- The bike models and trails are cinematic-only procedural previews. They are not final player-controlled vehicles or gameplay collision trails.

## Validation and known gaps

Pending until the pinned Godot executable is run:
- GDScript parser and scene import validation.
- Configuration smoke test.
- Android debug export and APK package/signature checks.
- Play-test on a physical Android tablet and phone layouts.

Pending device checks:
- Samsung Galaxy Tab A9+ / Android 16 touch, landscape safe areas, pause/resume, sound, memory and sustained frame rate.
- Additional low/mid-tier Android devices.
- UI scaling and Settings / Options card flow at common phone aspect ratios.

No online services, AI simulation, gameplay arenas, collisions, elimination or release signing have been implemented in Phase 1.

## Next tasks

1. Run GitHub Actions with Godot 4.7.2 stable and fix any reported GDScript/import/export errors.
2. Inspect the exported APK and confirm its package identity, archive validity and signature.
3. Install the debug APK on target Android devices and record actual test results.
4. Optimize cinematic geometry, UI scaling and render settings based on measurements.
5. Update this file with the successful workflow run URL, commit SHA, APK size/hash and device test outcomes.
