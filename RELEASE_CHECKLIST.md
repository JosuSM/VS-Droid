# VS Droid Release Checklist

Use this checklist before publishing a new release.

## 1. Versioning

1. Update `versionCode` and `versionName` in [app/build.gradle.kts](app/build.gradle.kts).
2. Commit version changes.
3. Create a release tag (example: `v1.0.1`).

## 2. Signing Material (Local)

1. Ensure keystore exists: `vs_droid_release.keystore`.
2. Ensure local signing config exists (not committed):
   - Copy [keystore.properties.example](keystore.properties.example) to `keystore.properties`.
   - Fill real values.
3. Keep keystore backups in secure storage (encrypted + offline backup).

## 3. Build Validation (Local)

1. Run debug/release build:
   - `./gradlew :app:assembleDebug :app:assembleRelease :app:bundleRelease`
2. Validate signing:
   - `./gradlew :app:signingReport`
3. Optional install smoke test:
   - `adb install -r app/build/outputs/apk/debug/app-debug.apk`

### One-command option

Use [scripts/release.ps1](scripts/release.ps1) to run the full local release flow.

Required environment variables before running:

1. `VSDROID_RELEASE_STORE_PASSWORD`
2. `VSDROID_RELEASE_KEY_PASSWORD`

Optional environment variables:

1. `VSDROID_RELEASE_STORE_FILE` (default: `vs_droid_release.keystore`)
2. `VSDROID_RELEASE_KEY_ALIAS` (default: `vsdroid`)

Example:

```powershell
$env:VSDROID_RELEASE_STORE_PASSWORD="<your-password>"
$env:VSDROID_RELEASE_KEY_PASSWORD="<your-password>"
./scripts/release.ps1
```

To create and push a release tag in the same command (which triggers CI):

```powershell
$env:VSDROID_RELEASE_STORE_PASSWORD="<your-password>"
$env:VSDROID_RELEASE_KEY_PASSWORD="<your-password>"
./scripts/release.ps1 -CreateTag v1.0.1 -PushTag -SkipInstall
```

## 4. CI/CD Secrets (GitHub)

Set these repository secrets:

1. `ANDROID_KEYSTORE_BASE64`
2. `ANDROID_KEYSTORE_PASSWORD`
3. `ANDROID_KEY_ALIAS`
4. `ANDROID_KEY_PASSWORD`

Use the helper script [scripts/prepare_release_secrets.ps1](scripts/prepare_release_secrets.ps1) to generate values.

## 5. GitHub Actions Release

1. Push tag manually: `git push origin vX.Y.Z`.
2. Or use script automation: `./scripts/release.ps1 -CreateTag vX.Y.Z -PushTag`.
3. Workflow [\.github/workflows/android-release.yml](.github/workflows/android-release.yml) runs automatically.
4. Download artifacts from workflow run:
   - `app-release.apk`
   - `app-release.aab`
   - `VS_Droid_SHA256SUMS.txt`
5. Confirm GitHub Release entry was created for the tag and includes APK/AAB/checksums.

## 6. Final Release Package (Root)

For local distribution, keep these files updated in root:

1. [VS_Droid_Debug.apk](VS_Droid_Debug.apk)
2. [VS_Droid_Release.apk](VS_Droid_Release.apk)
3. [VS_Droid_Release.aab](VS_Droid_Release.aab)

## 7. Security Check

1. Confirm no secrets are in tracked files:
   - [gradle.properties](gradle.properties) should not contain real passwords.
2. Confirm local secret files are ignored:
   - [.gitignore](.gitignore) includes `keystore.properties` and keystore patterns.

## 8. Release Notes

1. Summarize user-visible changes.
2. Include bug fixes, known limitations, and upgrade notes.
3. Attach APK/AAB hashes if needed for verification.

## 9. Privacy & Compliance

1. Confirm [PRIVACY_POLICY.md](PRIVACY_POLICY.md) reflects current app behavior and integrations.
2. Verify permissions listed in `AndroidManifest.xml` match feature requirements.
