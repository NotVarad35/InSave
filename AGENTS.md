# AGENTS.md — Vibe Coding Rules for InSave

> Every AI agent (Gemini, Copilot, Claude, etc.) working on this repo **must** read and follow these rules before generating any code.

---

## 1. Clarify & Plan First

- **Never generate app code for a gate until the user explicitly approves it.**
- Each gate must be presented as a plan summary before any file is written.
- If a requirement is ambiguous, ask one focused clarifying question before proceeding.
- Always reference `spec.md` as the source of truth for scope.

## 2. Simplicity & Hygiene

- Write the most direct, minimal code that satisfies the gate's requirements.
- **No silent overwrites.** If an existing file must change, show a diff first and wait for approval.
- Strip all `Log.d` / `Log.v` / `println` debug statements before marking a gate complete.
- One concern per file: Activities do not contain business logic; Workers do not contain UI code.
- No unused imports, no dead code, no TODO comments left in merged code.

## 3. Security

- **Zero hardcoded secrets** — no API keys, tokens, or credentials anywhere in source.
- Respect tool boundaries: agents may read any file but must not write outside the project root.
- Do not add network permissions beyond what `youtubedl-android` requires.
- All `Intent` extras must be validated and sanitized before use.

## 4. Verification Protocol

- After every gate, provide exactly **3 manual verification steps** the user can run.
- If a gate fails, provide the exact traceback context and a self-contained fix — no guessing.
- Gate completion = code written + committed + verification steps provided.

## 5. Commit Discipline

- Commit message format: `<type>: Gate <N> — <short description>`
  - Types: `feat`, `fix`, `chore`, `docs`, `refactor`
- One commit per gate (squash if needed).
- Always commit `progress-state.md` with every gate commit.
- Never commit commented-out code.

## 6. Architecture Constraints (Do Not Deviate)

| Concern | Required Approach |
|---------|------------------|
| App Name / Package | `InSave` / `com.insave` |
| Trigger | `Intent.ACTION_SEND` / `text/plain` `Activity` (not `AppCompatActivity`) |
| Theme | `@android:style/Theme.NoDisplay` |
| Extraction | `youtubedl-android` (on-device, no cloud) |
| Background | WorkManager `DownloadWorker` via `dataSync` ForegroundService |
| Storage | `MediaStore` → `Movies/InSave` (configurable subfolder) |
| Min SDK | 29 (Android 10) |
| Target SDK | 34 (Android 14) |
| ABI | `arm64-v8a` |
| Language | Kotlin only (no Java files) |
| Format | `-f "bestvideo+bestaudio/best" --merge-output-format mp4` (fallback: `best[ext=mp4]/best`) |
| Glyph | Optional Nothing Phone (2a) progress bar via `glyph-matrix-sdk-2.0.aar` |
