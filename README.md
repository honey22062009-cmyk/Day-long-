# UBS — Unified Brain System

The UBS Android project is being bootstrapped into this repository.

## Download the application

Open the [latest Android build workflow](https://github.com/honey22062009-cmyk/Day-long-/actions/workflows/android-build.yml), select the newest successful run, and download the **ubs-debug-apk** artifact. The artifact ZIP contains `app-debug.apk`.

This first debug build is for installation and testing. It is not the permanent signed update channel. Future in-place releases require a permanent signing keystore and the four GitHub Actions secrets documented in the full project README after bootstrap.

## Project status

The first workflow run restores the complete UBS Android Studio source archive, builds the debug APK, uploads the artifact, and commits the normal source tree to `main`. Subsequent pushes use the regular build workflow.

The app uses a local LiteRT-LM model runner. A compatible model file must be imported separately. Native audio-to-audio voice and cloud LLM service are not included in this build.
