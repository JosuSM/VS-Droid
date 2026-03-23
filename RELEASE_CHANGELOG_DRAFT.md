# VS Droid Release Changelog (v1.0-Alperce)

## Metadata

- Version: v1.0-Alperce
- Release date: 2026-03-23
- Build: TBD
- Compatibility: Android 8.0+ (API 26+)

## Play Store (PT)

### Novidades

- Guia de setup Termux totalmente bilingue (PT/EN), incluindo passos de IntelliSense por linguagem.
- Mensagens e passos do fluxo de notificacao de setup alinhados com o idioma selecionado na app.
- Processo de publicacao melhorado com checksums SHA-256 para artefactos de release.

### Correcoes

- Corrigida inconsistência em que alguns passos do guia de setup apareciam focados em PT mesmo em modo EN.
- Melhorada a consistencia dos textos entre notificacao e dialogo de dependencias do Termux.
- Documentacao de publicacao reforcada com links e fluxo recomendado de release.

### Breaking Changes

- Nenhuma.

## Play Store (EN)

### What's New

- Fully bilingual Termux setup guide (PT/EN), including per-language IntelliSense steps.
- Setup notification flow now consistently follows the app-selected language.
- Release publishing flow improved with SHA-256 checksums for release artifacts.

### Fixes

- Fixed inconsistency where some setup-guide steps stayed PT-focused while app language was EN.
- Improved wording consistency between Termux dependency dialog and setup notification.
- Strengthened release documentation with clearer publishing flow and references.

### Breaking Changes

- None.

## GitHub Release Notes (Markdown)

### Highlights

- Completed PT/EN localization for setup guide and setup notification steps.
- Added release artifact integrity flow with SHA-256 checksums.
- Added/updated publication assets: privacy policy, release checklist, and changelog templates.

### Fixes

- Removed remaining PT-only setup instructions from multilingual flows.
- Standardized setup wording across Termux guidance surfaces.
- Improved release-readiness documentation and CI output clarity.

### Breaking Changes

- None.

### Technical Notes

- Build tools: Android Gradle workflow includes checksum generation and GitHub release publishing on version tags.
- Runtime/Editor: Setup guidance now resolves per language and per app locale (PT/EN).
- Docs: Added privacy policy and release changelog template for Play Store/GitHub consistency.

### Verification

1. Download release assets:
   - VS_Droid_Release.apk
   - VS_Droid_Release.aab
   - VS_Droid_SHA256SUMS.txt
2. Verify SHA-256 hashes locally.
3. Smoke test install on at least one physical Android device.

## Copy-ready Snippet (GitHub)

## Highlights
- Completed PT/EN localization for setup guide and setup notification steps.
- Added release artifact integrity flow with SHA-256 checksums.
- Added/updated publication assets: privacy policy, release checklist, and changelog templates.

## Fixes
- Removed remaining PT-only setup instructions from multilingual flows.
- Standardized setup wording across Termux guidance surfaces.
- Improved release-readiness documentation and CI output clarity.

## Breaking Changes
- None.

## Copy-ready Snippet (Play Store PT)

Novidades:
- Guia de setup Termux totalmente bilingue (PT/EN), incluindo passos de IntelliSense por linguagem.
- Mensagens e passos do fluxo de notificacao de setup alinhados com o idioma selecionado na app.
- Processo de publicacao melhorado com checksums SHA-256 para artefactos de release.

Correcoes:
- Corrigida inconsistência em que alguns passos do guia de setup apareciam focados em PT mesmo em modo EN.
- Melhorada a consistencia dos textos entre notificacao e dialogo de dependencias do Termux.
- Documentacao de publicacao reforcada com links e fluxo recomendado de release.

Breaking changes:
- Nenhuma.

## Copy-ready Snippet (Play Store EN)

What's New:
- Fully bilingual Termux setup guide (PT/EN), including per-language IntelliSense steps.
- Setup notification flow now consistently follows the app-selected language.
- Release publishing flow improved with SHA-256 checksums for release artifacts.

Fixes:
- Fixed inconsistency where some setup-guide steps stayed PT-focused while app language was EN.
- Improved wording consistency between Termux dependency dialog and setup notification.
- Strengthened release documentation with clearer publishing flow and references.

Breaking Changes:
- None.
