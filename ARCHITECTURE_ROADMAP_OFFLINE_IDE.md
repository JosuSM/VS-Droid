# VS Droid Long-Range Architecture Roadmap

This roadmap applies the guidance from the Gemini discussion to the current VS Droid codebase.

## Goals

- Keep a lightweight core app for broad device compatibility.
- Support offline code execution safely and predictably.
- Keep AI optional and modular due to storage and RAM constraints.
- Preserve Play Store compliance.

## Recommended Architecture

### 1) Lightweight Core App

- Keep base app focused on:
- editor UI
- file explorer
- terminal UI shell
- settings and navigation

Rationale:
- Faster install and updates
- Better reach for low-end and mid-range devices

### 2) Modular Runtime Strategy

Current and future runtime modes:

- `termux` (available now): Local execution through Termux binaries.
- `wasm` (planned): Sandbox execution via WebAssembly for safer offline runtimes.
- `cloud` (planned): Remote build/run for heavier tasks and constrained devices.

Implementation notes:
- Route command execution through one abstraction layer (runtime adapter).
- Add per-language capability checks so UI can show exact availability.

### 3) WASM as Long-Range Offline Engine

Recommended first WASM targets:

- Python via Pyodide-like runtime
- JavaScript via embedded JS engine + sandbox modules

Why:
- Better Android policy alignment than arbitrary native binary execution
- Safer sandbox model
- Easier long-term extensibility

### 4) Optional Offline AI Module

- Keep default assistant lightweight.
- Provide optional download for heavier local models.
- Gate downloads to Wi-Fi by default.
- Show storage/RAM requirements before install.

### 5) AI Update Strategy

- Keep a stable base model.
- Deliver smaller update artifacts instead of full model replacement when possible.
- Collect anonymous error->fix telemetry only with explicit opt-in.

## Phased Plan

### Phase A (current)

- Termux runtime reliability
- Setup guide for dependencies
- EN/PT language support

### Phase B

- Runtime adapter interface with selectable strategy (`termux`/`wasm`/`cloud`)
- Capability matrix UI per language

### Phase C

- WASM execution prototype for Python and JavaScript
- Sandboxed stdout/stderr and timeout limits

### Phase D

- Optional AI module download manager
- Background model update checks and rollback

## Risks and Controls

- Risk: Large model downloads
- Control: modular downloads + explicit size warnings

- Risk: Device memory pressure
- Control: low-memory mode + model tier selection

- Risk: Execution security concerns
- Control: prefer sandboxed WASM and strict runtime boundaries

## Success Criteria

- Base app remains small and responsive.
- Users can choose runtime strategy in settings.
- Offline execution is predictable and secure.
- AI remains optional and scalable by device class.
