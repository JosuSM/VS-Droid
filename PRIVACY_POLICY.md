# VS Droid Privacy Policy

Last updated: 2026-03-23

## 1. Overview

VS Droid is an Android code editor focused on local-first workflows. This policy explains what data may be processed, how it is used, and what choices users have.

## 2. Data We Process

VS Droid can process the following categories of data while you use the app:

1. Local project files you open/edit.
2. App preferences (theme, editor settings, AI mode selections).
3. Optional AI prompts and code context when AI features are used.
4. Optional terminal command output generated on your device.

## 3. Where Data Is Stored

1. Local settings are stored on-device (DataStore/Room).
2. Local files remain under your chosen storage locations.
3. Build/release artifacts are generated locally unless you publish them.

## 4. AI and Network Usage

VS Droid may operate in different AI modes:

1. On-device mode: processing stays on your device.
2. Model-pack mode: model files are stored/used locally on device.
3. API mode: prompts and selected context are sent to the configured endpoint.

If you configure third-party AI/API endpoints, their privacy terms apply to data sent to them.

## 5. Permissions

VS Droid requests only permissions needed for its features, including for example:

1. Storage/media access for file editing workflows.
2. Internet/network for optional online features.
3. Notification permission for setup guidance notifications.
4. Optional Termux integration permission (`com.termux.permission.RUN_COMMAND`) when using Termux execution.

You can deny or revoke permissions from Android Settings at any time.

## 6. Data Sharing

By default, VS Droid does not sell your personal data.

Data may be shared only when you explicitly use integrations, such as:

1. AI/API providers configured by you.
2. Firebase-backed features you intentionally use.
3. GitHub Actions/release distribution workflows you trigger.

## 7. Security Practices

1. Release signing secrets should never be committed to version control.
2. Use environment variables or local ignored files for sensitive values.
3. Review and rotate credentials if accidental exposure occurs.

## 8. Your Controls

You can:

1. Disable AI features.
2. Remove local app data (Android app settings).
3. Revoke permissions anytime.
4. Avoid cloud/API features and use local-only workflows.

## 9. Contact

Project repository: https://github.com/JosuSM/VS-Droid

For privacy/security issues, open a private report via GitHub security advisory flow when possible.
