# PROJECT STATE — NEON CYCLE

Last updated: 2026-12-03  
Branch: `neon-cycle/phase-1-foundation`  
Project version: `0.1.0`  
Engine pin: Godot `4.7.2.stable`  
Latest implementation commit before this handover update: `20d87f0933495095b2aaf313a9477bc6df506ece`

## Current status

**Phase 1 foundation source is implemented, but Phase 1 is NOT accepted as complete.** The Android build workflow is committed. An initial GitHub Actions run (`47152498032`) failed before creating a job: GitHub reported zero jobs and zero artifacts. The workflow was then corrected and pushed in commit `20d87f0`; a new runner result is still required. No APK is currently verified or available.

## Milestone tracker

| Milestone | Scope | Status |
|---|---|---|
| 1 | Godot project and folder foundation | Implemented in source; engine import validation pending |
| 2 | Entry page, logo and START interaction | Implemented in source; runtime validation pending |
| 3 | Loading screen and real-time 3D bike cinematic | Implemented in source; runtime/performance validation pending |
| 4 | Main menu and navigation | Implemented in source; runtime validation pending |
| 5 | Play, level, settings and options screens | Implemented in source; runtime validation pending |
| 6 | Persistent preferences and match configuration | Implemented in source; automated smoke test pending |
| 7 | Android settings and automated debug APK workflow | Workflow corrected; successful export pending |
| 8 | Full validation, Android device test and handover | Not started |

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

**Not yet run successfully in Godot:**
- GDScript parser and scene import validation.
- Configuration smoke test.
- Android debug export and APK package/signature checks.

**GitHub Actions history:**
- Run `47152498032`: failed before job creation; 0 jobs, 0 artifacts.
- Workflow was revised in commit `20d87f0` to move Android SDK path setup into a step and fix license pipeline handling.
- New successful run is still required. Do not mark CI/build as passed until verified.

**Physical device checks still pending:**
- Samsung Galaxy Tab A9+ / Android 16 touch, landscape safe areas, pause/resume, audio, memory and sustained frame rate.
- Additional low/mid-tier Android devices.
- UI scaling and Settings / Options card flow across phone and tablet aspect ratios.

No online services, AI simulation, playable arenas, collision/elimination systems or release signing are implemented in Phase 1.

## Next tasks

1. Get a successful GitHub Actions run with Godot 4.7.2 stable; repair any reported GDScript, import or export errors.
2. Verify APK archive integrity, package identity and debug signature; record size and SHA-256.
3. Install and test the debug APK on target Android devices.
4. Optimize cinematic geometry, UI scaling and rendering based on measurements.
5. Update this file with verified run URL, commit SHA, APK size/hash and device test outcomes.
