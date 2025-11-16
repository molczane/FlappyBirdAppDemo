# Development Tasks Checklist

Link legend
- Plan items: see `docs/plan.md` (P1, P2, …)
- Requirements: see `docs/requirements.md` (R1, R2, …)

Mark tasks with `[x]` when completed. Keep links and formatting intact.

## Phase 1 — Project Setup & Navigation

1. [x] Create `Screen` sealed class: `Start`, `Game`, `Score`. (Plan: P1 • Req: R1)
2. [x] Implement app-level state holder (e.g., `MutableState<Screen>`). (P1 • R1)
3. [x] Build Start screen with prominent Play button and focus ring on web. (P2 • R1, R9)
4. [x] Wire Play button to navigate to `Game` (click/tap/Enter/Space). (P2 • R1, R8)
5. [x] Create Score screen with last score and session scores list (in-memory). (P3 • R6)
6. [x] Wire Score → Start via Play Again; clear transient game state. (P3 • R1, R12)

## Phase 2 — Core Game Mechanics

7.  [x] Implement frame loop using `withFrameNanos` and delta time. (P4 • R10)
8.  [x] Create `Bird` model: position, velocity, gravity, flap impulse, bounds. (P5 • R3, R10)
9.  [x] Render bird sprite/shape in Game screen. (P5 • R2, R9)
10. [x] Implement input → flap (Space/Up/mouse/touch) via shared handler. (P9 • R3, R8)
11. [x] Implement pipes data model and renderer (top/bottom with gap). (P6 • R2)
12. [x] Add pipe spawning at intervals with randomized safe gap range. (P6 • R2)
13. [x] Scroll world/pipes left at constant speed; remove off-screen pipes. (P6 • R2, R10)
14. [x] Implement AABB collision: bird vs. pipes and ground. (P7 • R4)
15. [x] On collision: finalize score, stop loop, navigate to `Score`. (P7 • R4, R1)
16. [x] Scoring: increment when bird passes pipe center once per pipe. (P8 • R5)
17. [x] Display current score overlay on Game screen. (P8 • R5, R9)

## Phase 3 — Web-First Polish & Cross-Platform

18. [ ] Ensure wasmJs run task launches and hot reload cycle works. (P10 • R7, R13)
19. [ ] Make game canvas responsive (scale or letterbox) on browser resize. (P10 • R7, R9)
20. [ ] Pause simulation on tab blur/window unfocus; resume on focus. (P11 • R7, R12)
21. [ ] Clamp delta time on resume to avoid physics spikes. (P11 • R10, R12)
22. [ ] Verify input mapping on desktop and mobile; touch tested on Android/iOS. (P9 • R8)
23. [ ] Optional: add simple flap/collision SFX with graceful fallback. (P12 • R11, R12)

## Phase 4 — Testing & QA

24. [ ] Unit test pipe spawn timing and gap bounds (deterministic RNG). (P15 • R2, R10)
25. [ ] Unit test scoring: passing pipe increments once. (P15 • R5)
26. [ ] Unit test collision detection for representative cases. (P15 • R4)
27. [ ] Manual smoke test: wasmJs in modern browser, stable FPS. (P15 • R7)
28. [ ] Manual smoke test: Android build and run debug. (P14, P15 • R13)
29. [ ] Manual smoke test: iOS run from Xcode. (P14, P15 • R13)
30. [ ] Verify restart flow Score → Start → Game clears transient state. (P13, P3 • R12, R1)

## Phase 5 — Release Readiness

31. [ ] Update README with run instructions excerpt and shortcuts. (P14 • R13)
32. [ ] Document controls and basic troubleshooting in README. (P14 • R8, R12)
33. [ ] Tag initial playable milestone and share wasmJs link/instructions. (P14 • R7)
