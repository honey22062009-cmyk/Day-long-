# UBS build status — 0.7.0

## Implemented in source

- Updated the project to Android Gradle Plugin 9.6.0, built-in Kotlin 2.5.0, Gradle 9.9.3, Android compile SDK 37 and stable Compose BOM 2026.12.00; target SDK remains 36 for Android 16 compatibility.
- Public Web Context is now disabled by default. Model imports check free storage and are capped at 2.5 GB.

- Tablet-first Compose interface with UBS branding, a left navigation sidebar, New chat, chat search, separate conversation history and dark visual styling.
- Local persistence for conversations, memory, and imported text documents.
- LiteRT-LM Android dependency updated to the published `0.21.0` release and current `sendMessageStream` Kotlin API.
- GPU initialization with CPU fallback for local inference.
- Private Knowledge Vault retrieval and assistant system instructions that explicitly state model limitations and treat retrieved documents as untrusted reference material.
- Optional Wikipedia public-reference retrieval. Only the current prompt text is used as a query; returned extracts are added to local inference context. This is limited retrieval, not a full search engine or a hosted LLM.
- Removed hosted Gemini API, API-key storage, and cloud Live Voice code from this build. The Voice page explains that native audio-to-audio is not available; no basic TTS substitute is presented.
- Removed microphone permission because no audio model is included.
- GitHub Releases updater: version check, APK + checksum download, SHA-256 verification, Android package installer handoff.
- GitHub Actions workflow for debug builds and a signed release workflow for tagged versions.
- Pinned Guava to `33.7.2-android` to override the affected older transitive version noted in the LiteRT-LM 0.21.0 dependency report.

## Static checks performed

- Android manifest and resource XML files parsed successfully.
- Both GitHub Actions workflow YAML files parsed successfully.
- Kotlin sources passed a syntax/parser scan. A full Kotlin/Android type-check was not possible without the Android/Gradle dependency classpath.

## Not implemented / not verified

- No large LLM was trained from scratch. The app requires a separately imported compatible `.litertlm` model.
- No native speech-to-speech voice model yet.
- No general internet search engine or current news retrieval; the optional public reference source is Wikipedia only.
- No app-level automated device control beyond explicit user-tapped app launches and Settings shortcuts.
- A debug APK has not yet been produced by GitHub Actions. The source repository is being populated and the first CI build must pass before there is a downloadable APK.
- Android SDK and Gradle are unavailable in the build workspace. No Gradle compile, APK packaging, emulator test, or physical-tablet test has run.
- In-place updates still require a GitHub repository, a permanent signing keystore, Actions secrets, and all future releases using the same package ID and signing certificate.

## Known first-run requirements

1. Open the project in Android Studio and sync dependencies.
2. Build the debug APK via `:app:assembleDebug` or run the GitHub Actions debug workflow after pushing the source.
3. Import a compatible `.litertlm` model file in Settings and load it.
4. Validate memory use, GPU/CPU behavior, generation quality, and thermal performance on the Galaxy Tab A9+ itself.
5. Configure the permanent release signing key and GitHub Actions secrets before making the first production release.
