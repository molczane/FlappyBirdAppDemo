# Implementation Plan

This plan is derived from the Requirements Document and organized into logical groups with explicit links to requirements and assigned priorities.

Legend
- Priority: High (H), Medium (M), Low (L)
- Requirements refer to `docs/requirements.md` as R1, R2, …

## Group A — App Structure & Navigation

### P1. Screen Architecture and Navigation (H) — R1
- Implement a simple state-based navigator (e.g., sealed class `Screen { Start, Game, Score }`).
- Start at `Start` on app launch; transitions: Start→Game, Game→Score, Score→Start.
- Compose UIs for each screen with minimal, readable layout.

### P2. Start Screen UI (H) — R1, R9
- Prominent Play button; keyboard focus and accessibility hints on web/desktop.
- Trigger navigation to Game on click/tap/Enter/Space.

### P3. Score Screen UI & Session State (H) — R6, R1
- Show last run score and session scores list (in-memory only) with latest first.
- Provide Play Again button → Start; clear transient game state on replay.

## Group B — Core Game Mechanics

### P4. Game Loop & Timing (H) — R10
- Establish frame loop using Compose (e.g., `withFrameNanos`) with delta time.
- Time-step based physics and movement for consistent gameplay across platforms.

### P5. Bird Model & Physics (H) — R3, R10
- Bird state: position, velocity; constants: gravity, flap impulse, min/max y.
- Apply gravity each frame; input sets upward velocity (impulse). Clamp to bounds.

### P6. Pipes & Scrolling World (H) — R2
- Represent pipes as moving obstacles; spawn at intervals with randomized vertical gap.
- World scroll speed constant; remove off-screen pipes.

### P7. Collision Detection & Game Over (H) — R4
- Axis-aligned bounding boxes for bird and pipe rectangles; include floor/ground.
- On collision: stop loop and navigate to Score with final score.

### P8. Scoring (H) — R5
- Increment score when bird passes pipe center/gap x-position once per pipe.
- Render score text overlay on Game screen.

## Group C — Cross-Platform & Web First

### P9. Input Mapping (H) — R3, R8
- Map Space/Up, mouse click, and touch to flap; unify via shared abstraction.
- Support keyboard on web/desktop and hardware keyboards on mobile when available.

### P10. Web (wasmJs) Build & Responsive Layout (H) — R7, R13, R9
- Ensure Gradle wasmJs run task works; game canvas scales or letterboxes on resize.
- Verify focus handling; provide visible focus rings for buttons on web.

### P11. Focus/Pause Handling (M) — R7, R12
- Pause simulation when tab is backgrounded or window loses focus.
- Resume on focus gain; ensure no huge delta spikes on resume.

### P12. Optional Audio (L) — R11
- Add short SFX for flap/collision when supported; graceful no-op if unavailable.

## Group D — Quality, Stability, Tooling

### P13. Error Handling & State Reset (M) — R12
- Guard against invalid physics states; clear per-run state on restart.

### P14. Build/Run Workflows (H) — R13
- Document and verify commands for Web, Android, and iOS per README.

### P15. Testing & Verification (M) — R3–R7, R10, R12
- Unit tests for deterministic logic (pipe spawn timing, scoring, collision checks).
- Platform smoke tests: launch on wasmJs, Android debug build, iOS run from Xcode.
