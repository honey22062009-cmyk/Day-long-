# Android build

The GitHub Actions pipeline in `.github/workflows/android-apk.yml` pins Godot 4.7.2 stable and installs OpenJDK 17 and Android SDK build requirements. The debug export preset is `Android Debug`.

The project currently exports only arm64-v8a for modern Android devices. Release signing must be configured separately using private GitHub Actions secrets and must never be committed to this repository.
