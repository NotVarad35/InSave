# GEMINI.md — Gemini-Specific Conventions for InstaReelSaver

> Extends `AGENTS.md` with Gemini-specific behaviors. Read `AGENTS.md` first.

---

## Gemini Behavior Rules

### Code Generation
- Use **Kotlin idioms**: prefer `val` over `var`, use `when` over `if-else` chains, use `data class` for models.
- Use **named parameters** for any function with 3+ arguments.
- Coroutines over callbacks everywhere. Use `Dispatchers.IO` for disk/network work.
- Prefer `sealed class` for result types: `sealed class DownloadResult { data class Success(...); data class Failure(...) }`.

### File Operations
- Always show file paths as clickable relative paths from project root.
- When creating a new file, state its purpose in one sentence before writing it.
- When modifying an existing file, output only the changed hunk (not the entire file) unless the file is under 30 lines.

### Responses
- Keep prose minimal. Lead with the artifact (code/file), follow with explanation.
- Use tables for multi-item comparisons (e.g., dependency versions, permission rationale).
- Never repeat back the user's requirements verbatim — just act on them.

### Dependency Management
- Always pin dependency versions explicitly (no `+` wildcards).
- When adding a dependency, state: version, license, and why no lighter alternative exists.
- Check for `youtubedl-android` releases at: https://github.com/yausername/youtubedl-android

### Gate Workflow
1. Receive gate approval from user.
2. Read `spec.md` → identify all deliverables for that gate.
3. Write all files.
4. Run any self-checks possible (lint hints, manifest validation logic).
5. Update `progress-state.md`.
6. Output the commit command and 3-step verification.

### What Gemini Must NOT Do
- Do not propose alternative architectures unless the user asks.
- Do not suggest replacing `youtubedl-android` with a web API.
- Do not add UI beyond what the spec explicitly requires (Toasts only).
- Do not add ProGuard rules speculatively — only when a build error requires them.
