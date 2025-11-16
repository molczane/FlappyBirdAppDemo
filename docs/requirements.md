# Requirements Document

## Introduction

A simple, fun Flappy Bird–style game built with Compose Multiplatform. The app must run on iOS, Android, and Web (wasmJs), with primary emphasis on the Web (wasmJs) target for quick sharing and play in modern browsers. The user flow consists of three screens: a Start screen with a Play button, a Game screen with a bird and at least one pipe obstacle, and a Score screen showing the current session scores and a Play Again button that returns to the Start screen.

Notes
- Target platforms: iOS, Android, Web (wasmJs). Web (wasmJs) is the priority target.
- Scope: local session only (no backend). Persist scores in-memory for the current run of the app/tab; persistence across restarts is optional and out of scope unless noted.
- Input methods: keyboard (space/arrow), mouse/touch (tap/click) where available.

## Requirements

1. Navigation: Start → Game → Score → Start
   - User Story
     > As a user, I want a simple Start screen with a Play button so that I can begin the game immediately.
   - Acceptance Criteria
     > WHEN the app launches THEN the Start screen SHALL display a prominent Play button.
     > WHEN the user taps/clicks/presses Enter/Space on Play THEN the system SHALL navigate to the Game screen.
     > WHEN the user taps/clicks Play Again on the Score screen THEN the system SHALL navigate to the Start screen.

2. Game Screen: Bird, Pipes, Scrolling
   - User Story
     > As a user, I want to control a bird that avoids pipes so that I can enjoy a skill-based challenge.
   - Acceptance Criteria
     > WHEN the Game screen appears THEN the system SHALL render a bird sprite and at least one pipe obstacle with a gap.
     > WHEN the game loop runs THEN the background and pipes SHALL scroll/move to the left at a constant base speed.
     > WHEN a new pipe is needed THEN the system SHALL spawn a new pipe with a randomized vertical gap within bounds.

3. Controls and Physics (Tap/Click/Key → Flap)
   - User Story
     > As a user, I want responsive controls so that tapping/clicking/pressing a key makes the bird flap upward.
   - Acceptance Criteria
     > WHEN the user provides input (tap, click, Space/Up) THEN the bird’s vertical velocity SHALL be set to produce an upward impulse.
     > WHEN no input is provided THEN gravity SHALL be applied each frame, causing the bird to fall.
     > WHEN the bird reaches the top or bottom bounds THEN the system SHALL clamp position within the visible play area.

4. Collision Detection and Game Over
   - User Story
     > As a user, I want the game to end when I hit a pipe or the ground so that the challenge feels fair and clear.
   - Acceptance Criteria
     > WHEN the bird’s hitbox overlaps a pipe or the ground THEN the system SHALL end the run and transition to the Score screen.
     > WHEN a collision occurs THEN the final score for that run SHALL be calculated and passed to the Score screen.

5. Scoring
   - User Story
     > As a user, I want my score to increase as I pass pipes so that I can track my progress.
   - Acceptance Criteria
     > WHEN the bird crosses the x-position of a pipe’s gap safely THEN the system SHALL increment the score by 1.
     > WHEN on the Game screen THEN the current score SHALL be visible in the UI.

6. Score Screen and Session Scores
   - User Story
     > As a user, I want to see my last run’s score and a history for the current session so that I can compare attempts.
   - Acceptance Criteria
     > WHEN the Score screen appears THEN it SHALL display the last run’s score.
     > WHEN multiple runs have occurred in the current app session THEN the Score screen SHALL list the scores from this session (latest first).
     > WHEN the user taps/clicks the Play Again button THEN the system SHALL navigate to the Start screen and reset transient game state.

7. Web (wasmJs) First-Class Support
   - User Story
     > As a user, I want the game to run smoothly in a modern browser so that I can easily share and play it with friends.
   - Acceptance Criteria
     > WHEN building for wasmJs THEN the app SHALL launch via the provided Gradle task and run at a stable, playable frame rate on modern browsers.
     > WHEN the browser window is resized THEN the game canvas/layout SHALL adapt without layout breakage (letterbox or scale-to-fit acceptable).
     > WHEN the tab loses focus THEN the game SHALL pause or stop simulation to avoid unintended input loss.

8. Cross-Platform Input Mapping
   - User Story
     > As a user, I want consistent controls across devices so that the game feels familiar whether on phone or desktop.
   - Acceptance Criteria
     > WHEN on desktop/web THEN Space/Up, mouse click, or touch SHALL trigger a flap.
     > WHEN on mobile (iOS/Android) THEN tapping the screen SHALL trigger a flap.
     > WHEN a hardware keyboard is available on mobile THEN Space/Up SHALL also trigger a flap.

9. Visuals and UI/UX
   - User Story
     > As a user, I want a clean, readable UI so that I can focus on playing.
   - Acceptance Criteria
     > WHEN on any screen THEN UI text and buttons SHALL have sufficient contrast and size.
     > WHEN in game THEN the score text SHALL be readable and not obstruct gameplay.
     > WHEN on Start/Score screens THEN buttons SHALL have accessible hit areas and focus indicators on web/desktop.

10. Performance and Frame Loop
   - User Story
     > As a user, I want smooth gameplay so that the game feels responsive.
   - Acceptance Criteria
     > WHEN the game is running THEN updates SHALL be tied to a frame loop suitable for Compose Multiplatform (e.g., `LaunchedEffect` with frame time or `withFrameNanos`).
     > WHEN frame time varies THEN movement and physics SHALL be time-step based to keep gameplay consistent across platforms.

11. Audio Feedback (Optional nice-to-have)
   - User Story
     > As a user, I want simple sound effects so that flaps and collisions feel satisfying.
   - Acceptance Criteria
     > WHEN the bird flaps or collides THEN a short sound effect MAY play if the platform allows and it doesn’t degrade performance.

12. Error Handling and Stability
   - User Story
     > As a user, I want the game to be stable so that I can play without crashes.
   - Acceptance Criteria
     > WHEN an unsupported action or platform condition occurs (e.g., unavailable audio) THEN the app SHALL degrade gracefully without crashing.
     > WHEN the game restarts from Score → Start → Game THEN prior transient state SHALL be cleared to avoid glitches.

13. Build and Run Tooling
   - User Story
     > As a developer, I want simple commands to run the game on each platform so that I can iterate quickly.
   - Acceptance Criteria
     > WHEN developing for Web (wasmJs) THEN the Gradle task `:composeApp:wasmJsBrowserDevelopmentRun` SHALL start the game in the browser.
     > WHEN developing for Android THEN the Gradle task `:composeApp:assembleDebug` SHALL build the app.
     > WHEN developing for iOS THEN the Xcode project in `iosApp` SHALL run the app.
