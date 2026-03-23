# VS Droid

Android code editor with a desktop-style workflow, built for developers who want to write, test, and iterate directly on mobile.

## Why VS Droid

- Fast editing workflow with multi-tab support
- Clean, touch-friendly UI inspired by desktop IDEs
- Local-first features (syntax highlight, autocomplete, terminal tools)
- Built-in AI assistant modes (on-device, model-pack, API)
- Open-source and customizable

## What You Can Do

- Create and edit source files in multiple languages
- Browse project files with an integrated explorer
- Use search in open files from the side panel
- Run shell commands in the integrated terminal area
- Ask the AI assistant for coding help
- Configure themes, typography, editor behavior, and AI runtime in Settings

## Languages Supported (Editor)

Kotlin, Java, Python, JavaScript, TypeScript, Dart, C, C++, Go, Rust, HTML, CSS, JSON, XML, YAML, SQL, Markdown, Shell, and pseudocode (`.alg`, `.algo`).

## APK Downloads (Local Build Artifacts)

After building, these APKs are available in the project root:

- [VS_Droid_Debug.apk](VS_Droid_Debug.apk)
- [VS_Droid_Release.apk](VS_Droid_Release.apk)

Checksums are generated to [release_artifacts/VS_Droid_SHA256SUMS.txt](release_artifacts/VS_Droid_SHA256SUMS.txt).

Note: release artifact may be unsigned depending on your signing configuration.

## Quick Start

1. Clone repository
```bash
git clone https://github.com/JosuSM/VS-Droid.git
cd VS-Droid
```

2. Build debug and release
```bash
./gradlew :app:assembleDebug :app:assembleRelease
```

3. Install debug on device
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Requirements

- Android Studio (recent stable)
- JDK 17
- Android SDK 36
- Device/Emulator with Android 8.0+ (API 26+)

## Tech Stack

- Kotlin + Jetpack Compose Material 3
- MVVM + Hilt dependency injection
- Room + DataStore
- Navigation Compose
- Optional native layer (JNI) for model-pack runtime path

## Project Structure

```text
app/src/main/kotlin/com/vsdroid/app/
  data/
  di/
  navigation/
  ui/
  viewmodel/
```

## Roadmap Snapshot

- Stronger AI model-pack runtime quality
- Broader execution integrations
- Git workflow improvements on mobile
- More import/export and collaboration tooling

## Release & Publishing

1. Local release flow (recommended): use [scripts/release.ps1](scripts/release.ps1).
2. CI release flow: push a `vX.Y.Z` tag to trigger [\.github/workflows/android-release.yml](.github/workflows/android-release.yml).
3. The CI workflow uploads APK/AAB artifacts, generates SHA-256 checksums, and creates a GitHub Release on version tags.
4. Full release process: [RELEASE_CHECKLIST.md](RELEASE_CHECKLIST.md).
5. Release notes template (Play Store + GitHub): [RELEASE_CHANGELOG_TEMPLATE.md](RELEASE_CHANGELOG_TEMPLATE.md).
6. Pre-filled release draft: [RELEASE_CHANGELOG_DRAFT.md](RELEASE_CHANGELOG_DRAFT.md).
7. Current release notes: [RELEASE_NOTES_v1.0-Alperce.md](RELEASE_NOTES_v1.0-Alperce.md).
8. Play Console short notes (<=500 chars): [PLAY_CONSOLE_SHORT_NOTES_v1.0-Alperce.txt](PLAY_CONSOLE_SHORT_NOTES_v1.0-Alperce.txt).

## Privacy

Privacy policy: [PRIVACY_POLICY.md](PRIVACY_POLICY.md).

## License

MIT. See [LICENSE](LICENSE).
