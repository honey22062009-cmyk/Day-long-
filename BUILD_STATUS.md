# UBS build status — v0.9.2

## Implemented in source

- App version 0.9.2, versionCode 9002.
- Pitch-black graphite interface with moss-green accents, consistent sans-serif typography, refined chat bubbles, animated sidebar selection and animated tab transitions.
- Animated cold-start identity screen: UBS mark scales in, a ring draws around it, the UBS name and subtitle fade upward, then the workspace fades into view.
- Default local model upgraded from SmolLM2 1.7B to Qwen3-4B, a 4-billion-parameter mixed-INT4 LiteRT-LM artifact of about 2.12 GiB.
- Automatic Wi-Fi model setup checks for about 3 GB of free internal storage, downloads to a temporary file, checks the completed size and preserves the previous file if replacement fails.
- LiteRT-LM 0.21.0 streaming inference, GPU-first initialisation with CPU fallback, CPU-only setting and a 3,072-token context ceiling to reduce KV-cache pressure.
- Normal chat mode disables extra thinking; Deep Think remains an explicit option.
- New conversations start with a neutral user/model seed exchange instead of an empty message list. The optional calculator-tool schema is not sent into the native model template, avoiding the tool/template type-mismatch path that caused message-send failures.
- Template failures receive a clearer model-compatibility explanation. Failed turns preserve the transcript and rebuild the native conversation.
- Chat history, saved memory and imported documents remain in app-private storage.
- Device actions remain explicit-tap app-launch and Android Settings shortcuts.

## Build verification

- GitHub Actions workflow: Build UBS Android app.
- Run: #49 (run ID 51227990877).
- Source commit used for APK: 90f794e49f650a5c2e5dbbb7e5c6c708516703a4.
- Result: SUCCESS. Gradle task :app:assembleDebug completed and the ubs-debug-apk artifact uploaded.
- APK artifact: app-debug.apk, 78,373,545 bytes (about 74.8 MiB).

## Not verified on the physical tablet

- The APK compiled and packaged successfully, but it has not been installed or run on the Galaxy Tab A9+ in this session.
- Qwen3-4B model download, first load, GPU stability, CPU fallback, generation speed, battery use and thermal behaviour still need an on-device test.
- The 4B model is a larger model, not a speed guarantee. The tablet has 8 GB RAM; the model card reports memory pressure on some other 8 GB Android devices. Actual behaviour on the Tab A9+ may be slower or may require closing background apps.
- The 4B model is not bundled in the APK. UBS downloads it over Wi-Fi on first setup and needs approximately 2.12 GiB for the model file plus working storage.
- The current APK is a debug test build with the .debug application ID suffix, not a permanent signed production update. A future in-place production update needs the same permanent release keystore and package ID.

## Remaining constraints

- No foundation model was trained from scratch. UBS uses published Qwen3-4B weights with local assistant instructions, memory and document retrieval.
- No cloud LLM integration or native speech-to-speech model.
- Public Web Context is limited to optional Wikipedia reference retrieval, not a general web search engine.
- Physical tablet testing is still required before treating the model upgrade as stable or fast.
