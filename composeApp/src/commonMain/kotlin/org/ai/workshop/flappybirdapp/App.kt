package org.ai.workshop.flappybirdapp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.random.Random

// Phase 1 — Screen architecture and basic navigation/state
sealed class Screen {
    data object Start : Screen()
    data object Game : Screen()
    data object Score : Screen()
}

@Composable
@Preview
fun App() {
    MaterialTheme {
        // App-level state holder
        var screen by remember { mutableStateOf<Screen>(Screen.Start) } // (P1 • R1)

        // Session scoring state (in-memory only)
        val sessionScores = remember { mutableStateListOf<Int>() } // latest first (P3 • R6)
        var lastScore by remember { mutableStateOf<Int?>(null) }

        // Transient game state placeholder for Phase 1; will be expanded in Phase 2
        var currentRunScore by remember { mutableStateOf(0) }

        when (screen) {
            Screen.Start -> StartScreen(
                onPlay = {
                    // reset transient state for a fresh run
                    currentRunScore = 0
                    screen = Screen.Game // (P2 • R1)
                }
            )

            Screen.Game -> GameScreen(
                // For Phase 1 we provide a minimal way to proceed to Score to verify flow
                onFinishRun = { finalScore ->
                    lastScore = finalScore
                    sessionScores.add(0, finalScore)
                    screen = Screen.Score
                }
            )

            Screen.Score -> ScoreScreen(
                lastScore = lastScore,
                sessionScores = sessionScores,
                onPlayAgain = {
                    // Clear transient game state before restarting (P3 • R12)
                    currentRunScore = 0
                    screen = Screen.Start // (P3 • R1)
                }
            )
        }
    }
}

@Composable
private fun StartScreen(onPlay: () -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Request initial focus so Enter/Space works immediately on web/desktop (P2 • R9)
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .background(MaterialTheme.colorScheme.surface),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Flappy Bird",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(
            onClick = {
                // Clear any current focus to avoid accidental re-activation
                focusManager.clearFocus(force = true)
                onPlay()
            },
            modifier = Modifier
                .focusRequester(focusRequester)
                .focusable()
                .height(56.dp)
                .padding(horizontal = 16.dp)
        ) {
            Text("Play")
        }
        Text(
            text = "Tip: Press Enter or Space",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
private fun GameScreen(onFinishRun: (Int) -> Unit) {
    // --- Phase 2: Core Game Mechanics (P4–P8) ---
    // Simple Flappy clone implementation kept in this file for clarity/scope of workshop
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .safeContentPadding()
    ) {
        val worldWidth = constraints.maxWidth.toFloat()
        val worldHeight = constraints.maxHeight.toFloat()

        // Bird model (P5 • R3, R10)
        data class Bird(
            var x: Float,
            var y: Float,
            var vy: Float,
            val radius: Float,
        )

        // Pipe model (P6 • R2)
        data class Pipe(
            var x: Float,
            val gapCenterY: Float,
            val gapSize: Float,
            val width: Float,
            var scored: Boolean = false,
        )

        // Game constants
        val gravity = 1800f      // px/s^2
        val flapImpulse = -600f  // px/s upward
        val worldSpeed = 220f    // px/s to the left
        val groundY = worldHeight // ground at bottom
        val birdRadius = (worldHeight * 0.03f).coerceAtLeast(14f)
        val pipeWidth = (worldWidth * 0.08f).coerceAtLeast(40f)
        // Make the game easier per feedback: slightly larger vertical gaps and fewer pipes on screen
        val minGap = (worldHeight * 0.26f).coerceAtLeast(150f)
        val maxGap = (worldHeight * 0.34f).coerceAtLeast(minGap + 30f)
        val spawnEvery = 2.2f // seconds — increase horizontal distance between pipes

        fun randomIn(min: Float, max: Float): Float =
            if (max <= min) min else min + Random.nextFloat() * (max - min)

        // Mutable game state
        var bird by remember(worldWidth, worldHeight) {
            mutableStateOf(
                Bird(
                    x = worldWidth * 0.3f,
                    y = worldHeight * 0.5f,
                    vy = 0f,
                    radius = birdRadius
                )
            )
        }

        val pipes = remember { mutableStateListOf<Pipe>() }
        var spawnTimer by remember { mutableStateOf(0f) }
        var score by remember { mutableStateOf(0) }
        var running by remember { mutableStateOf(true) }
        var lastFrameNanos by remember { mutableStateOf<Long?>(null) }

        // Input handler shared: keyboard + click/tap (P9 • R3, R8)
        fun flap() {
            if (!running) return
            bird = bird.copy(vy = flapImpulse)
        }

        // Frame loop using withFrameNanos (P4 • R10)
        LaunchedEffect(running) {
            while (running) {
                withFrameNanos { now ->
                    val prev = lastFrameNanos
                    lastFrameNanos = now
                    if (prev == null) return@withFrameNanos
                    var dt = (now - prev) / 1_000_000_000f
                    // Clamp dt to avoid spikes on resume (P11 idea used early)
                    if (dt > 0.05f) dt = 0.05f

                    // Update bird physics
                    val newVy = bird.vy + gravity * dt
                    var newY = bird.y + newVy * dt
                    // Clamp to screen bounds
                    if (newY < bird.radius) {
                        newY = bird.radius
                    }
                    bird = bird.copy(y = newY, vy = newVy)

                    // Spawn pipes (P6)
                    spawnTimer += dt
                    if (spawnTimer >= spawnEvery) {
                        spawnTimer = 0f
                        val gap = randomIn(minGap, maxGap)
                        val safeMargin = bird.radius * 1.8f
                        val minCenter = safeMargin + gap / 2f
                        val maxCenter = worldHeight - safeMargin - gap / 2f
                        val center = randomIn(minCenter, maxCenter)
                        pipes.add(
                            Pipe(
                                x = worldWidth + pipeWidth,
                                gapCenterY = center,
                                gapSize = gap,
                                width = pipeWidth
                            )
                        )
                    }

                    // Move pipes and remove off-screen (P6 • R2, R10)
                    val iterator = pipes.listIterator()
                    while (iterator.hasNext()) {
                        val p = iterator.next()
                        p.x -= worldSpeed * dt
                        if (p.x + p.width < 0f) {
                            iterator.remove()
                        }
                    }

                    // Scoring when passing pipe center (P8)
                    for (p in pipes) {
                        val centerX = p.x + p.width / 2f
                        if (!p.scored && bird.x > centerX) {
                            p.scored = true
                            score += 1
                        }
                    }

                    // Collision detection (AABB vs circle approximation) (P7)
                    fun collidesWithPipe(p: Pipe): Boolean {
                        // Top pipe rect: (p.x, 0) to (p.x + p.width, p.gapCenterY - p.gapSize/2)
                        // Bottom pipe rect: (p.x, p.gapCenterY + gap/2) to bottom
                        val gapTop = p.gapCenterY - p.gapSize / 2f
                        val gapBottom = p.gapCenterY + p.gapSize / 2f

                        // Check horizontal overlap first
                        val withinX = bird.x + bird.radius > p.x && bird.x - bird.radius < p.x + p.width
                        if (!withinX) return false

                        // If bird center is above gapTop - radius or below gapBottom + radius -> collide
                        if (bird.y - bird.radius < gapTop || bird.y + bird.radius > gapBottom) return true
                        return false
                    }

                    val hitGround = bird.y + bird.radius >= groundY
                    val hitPipe = pipes.any { collidesWithPipe(it) }
                    if (hitGround || hitPipe) {
                        running = false
                    }
                }
            }
            // When loop stops, finish run and navigate (P7)
            onFinishRun(score)
        }

        // Render (P5, P6, P8)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { flap() })
                }
                .onPreviewKeyEvent {
                    // Treat any key press as flap to ensure Space/Up work across targets
                    flap(); true
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background
                drawRect(color = Color(0xFFACE7FF))

                // Pipes
                val pipeColor = Color(0xFF3CB043)
                for (p in pipes) {
                    val gapTop = p.gapCenterY - p.gapSize / 2
                    val gapBottom = p.gapCenterY + p.gapSize / 2
                    // Top
                    drawRect(
                        color = pipeColor,
                        topLeft = Offset(p.x, 0f),
                        size = androidx.compose.ui.geometry.Size(p.width, gapTop.coerceAtLeast(0f))
                    )
                    // Bottom
                    drawRect(
                        color = pipeColor,
                        topLeft = Offset(p.x, gapBottom),
                        size = androidx.compose.ui.geometry.Size(p.width, (worldHeight - gapBottom).coerceAtLeast(0f))
                    )
                }

                // Bird
                drawCircle(
                    color = Color(0xFFFFC107),
                    radius = bird.radius,
                    center = Offset(bird.x, bird.y)
                )
            }

            // Score overlay (P8 • R5, R9)
            Text(
                text = score.toString(),
                color = Color.White,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun ScoreScreen(
    lastScore: Int?,
    sessionScores: List<Int>,
    onPlayAgain: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Score",
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        Text(
            text = lastScore?.let { "Last run: $it" } ?: "No runs yet",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            itemsIndexed(sessionScores) { index, score ->
                Text(
                    text = "${index + 1}. $score",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        Button(
            onClick = onPlayAgain,
            modifier = Modifier
                .padding(vertical = 16.dp)
                .height(48.dp)
        ) {
            Text("Play Again")
        }
    }
}