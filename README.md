# NEON CYCLE

**Version:** 0.1.0  
**Engine:** Godot 4.7.2 stable  
**Platform target:** Android (arm64 debug APK)  
**Phase:** 1 foundation and presentation layer

NEON CYCLE is an original futuristic light-cycle arena game foundation. Phase 1 establishes the entry experience, real-time 3D cinematic, menus, match setup data, persistent preferences, navigation, and Android build pipeline.

## Current Phase 1 systems

- Animated entry page with original vector game mark and START / skip controls.
- Threaded cinematic resource loading with progress based on Godot's actual threaded resource load.
- 13-second, real-time 3D cinematic with 14 procedural light-cycle preview models, emissive wheel rings, neon trails, grid stage, MultiMesh repeated elements, animated multi-shot camera and skip control.
- Main menu with PLAY, LEVELS, SETTINGS, OPTIONS, sound toggle, cinematic replay and exit confirmation.
- Match setup supports Solo Practice selection and total rider slots 2, 4, 6 or 8. AI Battle and Online Multiplayer remain visibly upcoming.
- Four data-driven level entries: NEON GRID, CYBER VAULT, DARK SECTOR and CORE ARENA. All are marked preview-only/upcoming until their scenes exist.
- Settings stored in `user://neon_cycle_settings.cfg`; match configuration stored in `user://neon_cycle_match.cfg`.
- Centralized audio, settings, level catalogue, match configuration and screen navigation.
- GitHub Actions workflow pinned to Godot 4.7.2 stable, Android SDK API 35, OpenJDK 17 and matching export templates.

## Run locally

Open this folder with Godot 4.7.2 stable (standard GDScript edition). The project is configured for landscape and the Compatibility renderer to support a broad range of Android GPUs.

The automated workflow handles engine, Java and Android SDK setup. A developer opening the project locally must install the matching Godot 4.7.2 export templates and configure Android SDK / Java paths in Godot Editor Settings before attempting Android export.

## Android APK

The workflow is `.github/workflows/android-apk.yml`. Pushes to `main` or `neon-cycle/**`, pull requests to `main`, and manual workflow dispatch build a debug APK. On success, download the artifact named **NEON-CYCLE-Android-APK** from the GitHub Actions run.

Package ID: `com.neoncycle.game`  
APK: `build/android/NEON-CYCLE-debug.apk`

The debug APK is for installation and testing. A release APK needs a separately configured private signing key; no release secret or keystore is stored in this repository.

## Current scope boundaries

Phase 1 does **not** include arena gameplay, playable bikes, steering, collision or elimination, AI, networking or matchmaking. The START PREVIEW button validates and confirms the saved match configuration rather than opening a fake arena. Level cards are configuration previews and are not playable.

## Testing

The workflow runs a headless editor import, a configuration smoke test, APK export, archive integrity check, package-ID verification and APK signature verification. A successful CI build still does not replace physical device testing. Verify installation, touch interaction, screen scaling, audio lifecycle and sustained performance on the Samsung Galaxy Tab A9+ (Android 16) before declaring Phase 1 accepted.
