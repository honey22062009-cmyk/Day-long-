# UBS — Unified Brain System

**Current source/build:** v0.9.2 · versionCode 9002 · Android debug APK build passed in GitHub Actions run #49.

## Download the application

[**Open the latest UBS Android build on GitHub Actions**](https://github.com/honey22062009-cmyk/Day-long-/actions/workflows/android-build.yml). After the first successful build, open the newest green run and download the **`ubs-debug-apk`** artifact from its Artifacts section. The artifact ZIP contains `app-debug.apk`. This debug APK is for first-install testing; it is not the permanent signed update channel.

For future in-place production updates, configure the permanent signing secrets described below and use the signed GitHub Releases workflow.

UBS is a native Android assistant project for a Samsung Galaxy Tab A9+ with 8 GB RAM. This build is **local-model first**. It does not contain a cloud LLM account integration, and it does not pretend that internet retrieval is model training.

## What the app currently does

- Tablet-first pitch-black graphite workspace with moss-green accents, a persistent left sidebar, searchable chat history, and dedicated Voice, Knowledge, Memory, Device Actions, Settings and Profile sections. The launch screen animates the UBS mark and name before the workspace fades in; tab changes use short slide-and-fade transitions. The local profile supports a display name and a user-selected photo.
- Stores separate conversations locally and migrates an older single-chat history on first launch.
- On first launch, UBS automatically downloads the public Apache-2.0 `Qwen3-4B` LiteRT-LM model over Wi-Fi (about 2.12 GiB), stores it in app-private storage and loads it. Users do not need to find or manually import an LLM file. A compatible model can still be imported manually from Settings.
- Uses one Kotlin `LocalLlm` entry point for local streaming inference.
- Uses a consistent sans-serif type system, animated sidebar selection, refined chat bubbles, animated tab transitions, and a model setup panel with live byte count, percentage, transfer speed and estimated remaining time.
- Shows the difference between GitHub Actions debug artifacts and signed GitHub Release updates; the updater explains when no signed release is published instead of presenting an opaque HTTP error. It supports a user-visible Stop button, a Deep think request toggle, GPU-to-CPU fallback, a CPU-only setting, engine timing diagnostics. New chats receive a neutral seed exchange and the optional tool schema is omitted from native prompt templates to avoid model-specific type mismatches. Failed turns preserve the visible transcript and rebuild the native conversation.
- Keeps chat history, saved memory, and imported documents in app-private storage.
- Imports `.txt`, `.md` and `.json` text files into a private Knowledge Vault. UBS retrieves relevant passages locally and supplies them to the on-device model.
- Optional **Public Web Context** retrieves short article extracts from Wikipedia's public MediaWiki API. Only the current prompt text is sent as a search query; the local model still generates the answer on the tablet. This is not general web search, not live-news coverage, and not a cloud AI model. It is **off by default** and can be switched on in Settings when you choose to use external reference lookup.
- Provides explicit-tap shortcuts for launching installed apps and opening Android Settings.
- Includes a GitHub Releases updater that downloads an APK, verifies its SHA-256 checksum, and opens Android's package installer. Android still asks the user to approve the update.

## What is not included

- **UBS is not a newly pre-trained foundation model.** It uses the published Qwen3-4B (4 billion parameters) weights as its starting model, with UBS assistant instructions, personal memory and local document retrieval layered on top. The app does not claim that retrieval or web lookups retrain model weights.
- **No continuous online training.** Reading pages or importing documents does not alter model weights. Personal documents are handled through retrieval and prompt context (RAG), not fine-tuning.
- **No cloud LLM integration.** This build does not include an AI-provider API key field or send chat transcripts to a hosted model. Gemini Developer API is intentionally excluded: its current terms require API users to be 18+ and prohibit API clients likely to be accessed by under-18 users. No age-gate workaround is included.
- **No native audio-to-audio voice model yet.** The Voice page clearly marks this as unavailable. It does not substitute ordinary Android text-to-speech for the requested realistic voice model.
- Device Actions are limited to user-tapped launch and Settings shortcuts. UBS does not silently install/uninstall apps, grant permissions, or operate the tablet in the background.

## Model runtime

The project uses the current published LiteRT-LM Android artifact:

```kotlin
implementation("com.google.ai.edge.litertlm:litertlm-android:0.21.0")
```

The current Kotlin streaming API is `sendMessageStream`. LiteRT-LM documents `.litertlm` models and CPU/GPU backends. UBS provisions the 2.12 GiB mixed-INT4 Qwen3-4B model (4 billion parameters) over Wi-Fi, then stores it in app-private storage. Its model context is 4,096 tokens; UBS caps the active context at 3,072 tokens to reduce memory pressure. The downloader checks for about 3 GB of free storage and validates the downloaded file size before loading. Manual import remains available. Actual load success, speed, battery use and thermals still require physical testing on the Galaxy Tab A9+.

Useful references:

- [LiteRT-LM Android guide](https://developers.google.com/edge/litert-lm/android)
- [LiteRT-LM Kotlin API source](https://github.com/google-ai-edge/LiteRT-LM)
- [Android app update rules](https://developer.android.com/google/play/app-updates)

## Build prerequisites

- Android Studio with Android SDK Platform 37.2 and Build Tools 36.0.0
- JDK 17
- Gradle 9.9.3 (used with Android Gradle Plugin 9.5.3)
- Internet for initial Gradle dependency resolution and optional Wikipedia/update requests

Open the repository root in a current Android Studio release that supports AGP 9.5.3 and sync the Gradle project. Or use the included GitHub Actions build workflow after pushing the project. When Gradle 9.9.3 is installed locally, build a debug APK with:

```bash
gradle :app:assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

The debug variant has the `.debug` application ID suffix and a debug signing key. Do not use that debug variant as the permanent updateable installation. Use the signed release workflow for the production package ID. The CI workflow uses Gradle 9.9.3, Android SDK 37.2 and Build Tools 36.0.0 with the selected AGP/Compose releases.

## Build workflows

- `.github/workflows/android-build.yml` builds a debug APK on pushes, pull requests and manual workflow runs. The artifact is retained for 30 days.
- `.github/workflows/release-android.yml` builds a signed APK and publishes GitHub Release assets when a semantic version tag such as `v0.9.2` is pushed (or manually dispatched with a version).

The source is published in the selected GitHub repository. The first successful debug build is downloadable from the Actions link above; a signed production release still requires the permanent keystore secrets described below.

## Setting up repeatable in-place updates

Android accepts an APK update only when the application ID is the same, the signing certificate is the same (or has a valid key-rotation proof), and the incoming version code is high enough. A different signing key or package ID means uninstall/reinstall and can lose local data. See [Android's update requirements](https://developer.android.com/google/play/app-updates).

1. Create one permanent release keystore on your own computer with JDK `keytool`:

   ```bash
   keytool -genkeypair -v -keystore ubs-release.jks -alias ubs -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Keep the keystore and its passwords backed up privately. Never commit the keystore to GitHub or share it in chat.

3. In the GitHub repository, add Actions secrets:
   - `UBS_SIGNING_KEYSTORE_BASE64`
   - `UBS_SIGNING_STORE_PASSWORD`
   - `UBS_SIGNING_KEY_ALIAS`
   - `UBS_SIGNING_KEY_PASSWORD`

   Produce the base64 secret locally with `base64 -w 0 ubs-release.jks` (or the equivalent command on your OS).

4. Push the source, then create and push the first release tag:

   ```bash
   git tag v0.9.2
   git push origin v0.9.2
   ```

5. Install the signed `ubs-release.apk` from that GitHub Release. Future versions use the same keystore, application ID (`dev.ubs.assistant`) and higher numeric version tags, such as `v0.7.1` or `v0.9.2`.

6. In UBS → Settings & Updates, enter the repository as `owner/repository`, select **Check Updates**, and then **Update Now** when an update is found. UBS verifies the SHA-256 file and opens Android's installer. Android requires user confirmation; the app cannot silently bypass it.

The first production release must be signed with your permanent key. Losing that key prevents normal in-place updates to installations signed with it.

## Network and privacy behavior

- Chat inference is local. Chat history, saved memory and the original Knowledge Vault files remain in the app's local storage.
- Public Web Context is off by default. When enabled, only the current prompt text is sent to Wikipedia as a search query and short public extracts are returned to the local model. Turn it off to keep chat prompts off this reference service.
- Internet access is also used for GitHub release metadata and APK/checksum downloads when the user checks for updates.
- No third-party AI API key is stored in the app and no hosted model receives full chat history in this build.

## Device expectations

The tablet's 8 GB figure refers to RAM, not storage. Android and other applications consume part of the RAM. A small quantized model is the sensible starting point; the app reads the device's total RAM for display but has not been physically benchmarked on this tablet. A compact model will not match a giant hosted reasoning model in broad capability or knowledge.

## Project configuration

- Application ID: `dev.ubs.assistant`
- App label: `UBS`
- Version: `0.9.2` / versionCode `9002`
- Minimum Android: API 26
- Compile SDK: 37 / target SDK: 36
- Android Gradle Plugin: 9.5.3
- Kotlin: 2.5.0 (AGP built-in Kotlin)
- LiteRT-LM: 0.21.0

## Honest build status

This ZIP contains Android Studio source code and GitHub Actions workflows, **not a verified APK**. The current execution environment does not have the Android SDK or Gradle installed, so the source could not be compiled or installed here. XML and workflow configuration can be inspected, but a real CI build and a physical-device test remain necessary. The local model file is not bundled. Native audio-to-audio voice is not included.
