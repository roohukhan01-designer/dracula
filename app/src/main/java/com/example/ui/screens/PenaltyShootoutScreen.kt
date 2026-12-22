package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.ui.ActiveMatchConfig
import com.example.ui.components.ArenaBackgroundContainer
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldLight
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun PenaltyShootoutScreen(
    config: ActiveMatchConfig,
    hapticsEnabled: Boolean,
    onShootoutFinished: (homePen: Int, awayPen: Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val rng = remember { Random(System.nanoTime()) }

    val homeResults = remember { mutableStateListOf<Boolean>() }
    val awayResults = remember { mutableStateListOf<Boolean>() }
    var isHomeTurn by remember { mutableStateOf(true) }
    var isPlayerShooting by remember { mutableStateOf(true) } // In Pass & Play, always human shooting/diving!
    var targetX by remember { mutableFloatStateOf(0.5f) }
    var targetY by remember { mutableFloatStateOf(0.35f) }
    var shotPower by remember { mutableFloatStateOf(0.72f) }
    var isAnimating by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Tap the goal corner to aim, then strike!") }

    val ballProgress = remember { Animatable(0f) }
    var ballEndX by remember { mutableFloatStateOf(0.5f) }
    var ballEndY by remember { mutableFloatStateOf(0.35f) }
    val gkDiveX = remember { Animatable(0.5f) }
    val gkDiveY = remember { Animatable(0.72f) }

    val homeScore = homeResults.count { it }
    val awayScore = awayResults.count { it }
    val homeTakers = remember(config) { config.homeSquad.starters.sortedByDescending { it.shooting } }
    val awayTakers = remember(config) { config.awaySquad.starters.sortedByDescending { it.shooting } }
    var homeIdx by remember { mutableIntStateOf(0) }
    var awayIdx by remember { mutableIntStateOf(0) }

    val currentTaker = if (isHomeTurn) homeTakers[homeIdx % homeTakers.size] else awayTakers[awayIdx % awayTakers.size]
    val currentGk = if (isHomeTurn) config.awaySquad.starters.first() else config.homeSquad.starters.first()
    val isPnp = config.mode == GameMode.PASS_AND_PLAY

    fun checkWinnerOrContinue() {
        val hc = homeResults.size
        val ac = awayResults.size
        val hs = homeResults.count { it }
        val as_ = awayResults.count { it }

        if (hc <= 5 && ac <= 5) {
            val hRem = 5 - hc
            val aRem = 5 - ac
            if (hs > as_ + aRem || as_ > hs + hRem) {
                onShootoutFinished(hs, as_)
                return
            }
            if (hc == 5 && ac == 5 && hs != as_) {
                onShootoutFinished(hs, as_)
                return
            }
        } else if (hc == ac && hs != as_) {
            onShootoutFinished(hs, as_)
            return
        }

        // Flip turn
        val nextHomeTurn = !isHomeTurn
        val nextTaker = if (nextHomeTurn) homeTakers[homeIdx % homeTakers.size] else awayTakers[awayIdx % awayTakers.size]
        val nextGk = if (nextHomeTurn) config.awaySquad.starters.first() else config.homeSquad.starters.first()
        isHomeTurn = nextHomeTurn
        isPlayerShooting = nextHomeTurn || isPnp
        statusText = when {
            isPnp && nextHomeTurn -> "${config.homeSquad.name}: Pass device & aim shot!"
            isPnp && !nextHomeTurn -> "${config.awaySquad.name}: Pass device & aim shot!"
            nextHomeTurn -> "#${nextTaker.number} ${nextTaker.shortName} steps up — aim your corner!"
            else -> "Defend! Tap where #${nextGk.number} ${nextGk.shortName} should dive!"
        }
    }

    fun executeKick() {
        if (isAnimating) return
        isAnimating = true
        scope.launch {
            ballProgress.snapTo(0f)
            gkDiveX.snapTo(0.5f)
            gkDiveY.snapTo(0.72f)

            val kickX: Float
            val kickY: Float
            val diveX: Float
            val diveY: Float

            if (isHomeTurn || isPnp) {
                // Human aims kick, CPU GK guesses dive
                val err = (1f - currentTaker.shooting / 100f) * 0.14f + (if (shotPower > 0.92f) 0.09f else 0f)
                kickX = (targetX + (rng.nextFloat() - 0.5f) * err).coerceIn(0.06f, 0.94f)
                kickY = (targetY + (rng.nextFloat() - 0.5f) * err).coerceIn(0.08f, 0.85f)
                diveX = listOf(0.20f, 0.50f, 0.80f).random(rng)
                diveY = 0.42f + rng.nextFloat() * 0.25f
            } else {
                // Human aims GK dive, CPU shoots
                diveX = targetX.coerceIn(0.14f, 0.86f)
                diveY = targetY.coerceIn(0.25f, 0.78f)
                kickX = listOf(0.18f, 0.25f, 0.50f, 0.75f, 0.82f).random(rng)
                kickY = 0.22f + rng.nextFloat() * 0.50f
            }

            ballEndX = kickX
            ballEndY = kickY

            launch {
                gkDiveX.animateTo(diveX, spring(stiffness = Spring.StiffnessMediumLow))
            }
            launch {
                gkDiveY.animateTo(diveY, spring(stiffness = Spring.StiffnessMediumLow))
            }
            ballProgress.animateTo(1f, spring(stiffness = Spring.StiffnessLow))

            val savedByGk = abs(kickX - diveX) < 0.16f && abs(kickY - diveY) < 0.28f
            val hitBar = shotPower > 0.96f && kickY < 0.12f
            val scored = !savedByGk && !hitBar

            if (isHomeTurn) {
                homeResults.add(scored)
                homeIdx++
            } else {
                awayResults.add(scored)
                awayIdx++
            }

            if (hapticsEnabled) {
                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }

            statusText = when {
                scored -> "GOAL! #${currentTaker.number} ${currentTaker.name} buries it!"
                hitBar -> "OFF THE CROSSBAR! So close!"
                else -> "SAVED by #${currentGk.number} ${currentGk.name}!"
            }

            delay(1050)
            ballProgress.snapTo(0f)
            gkDiveX.snapTo(0.5f)
            gkDiveY.snapTo(0.72f)
            isAnimating = false
            checkWinnerOrContinue()
        }
    }

    ArenaBackgroundContainer(glowIntensity = 0.6f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("PENALTY SHOOTOUT", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text(
                        text = if (isPnp) "2P Pass & Play Showdown" else "Best of 5 · Sudden Death",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                    )
                }
            }

            // Scoreboard with round dots
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = ArenaSurface,
                border = BorderStroke(1.dp, ArenaBorder),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(config.homeSquad.name, style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                            PenaltyDots(homeResults)
                        }
                        Text(
                            text = "$homeScore - $awayScore",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            color = TextPrimary,
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(config.awaySquad.name, style = MaterialTheme.typography.labelMedium, color = SkyAccent)
                            PenaltyDots(awayResults)
                        }
                    }
                }
            }

            // Active kicker vs GK badge
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = ArenaSurfaceElevated,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Taker: #${currentTaker.number} ${currentTaker.name} (${currentTaker.shooting} SHO)",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHomeTurn) EmeraldPrimary else SkyAccent,
                    )
                    Text(
                        text = "GK: #${currentGk.number} ${currentGk.shortName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldAccent,
                    )
                }
            }

            // Interactive Goal Frame Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0A1612), PitchEmeraldDark, PitchEmeraldLight)
                        )
                    )
                    .pointerInput(isAnimating) {
                        detectTapGestures { offset ->
                            if (!isAnimating) {
                                targetX = (offset.x / size.width).coerceIn(0.08f, 0.92f)
                                targetY = (offset.y / (size.height * 0.68f)).coerceIn(0.14f, 0.85f)
                            }
                        }
                    }
                    .testTag("penalty_goal_canvas"),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val goalL = w * 0.08f
                    val goalR = w * 0.92f
                    val goalT = h * 0.14f
                    val goalB = h * 0.64f
                    val goalW = goalR - goalL
                    val goalH = goalB - goalT

                    // Net grid
                    val cols = 10
                    val rows = 5
                    for (c in 0..cols) {
                        val x = goalL + goalW * c / cols
                        drawLine(Color.White.copy(alpha = 0.2f), Offset(x, goalT), Offset(x, goalB), strokeWidth = 1.5f)
                    }
                    for (r in 0..rows) {
                        val y = goalT + goalH * r / rows
                        drawLine(Color.White.copy(alpha = 0.2f), Offset(goalL, y), Offset(goalR, y), strokeWidth = 1.5f)
                    }

                    // White goal posts
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(goalL, goalT),
                        size = Size(goalW, goalH),
                        style = Stroke(width = 8f),
                    )

                    // Goal line & penalty spot
                    drawLine(Color.White.copy(alpha = 0.85f), Offset(0f, goalB), Offset(w, goalB), strokeWidth = 4f)
                    drawCircle(Color.White, radius = 6f, center = Offset(w / 2f, h * 0.87f))

                    // Animated GK silhouette
                    val gx = goalL + goalW * gkDiveX.value
                    val gy = goalT + goalH * gkDiveY.value
                    drawCircle(color = if (isHomeTurn) DangerRed else GoldAccent, radius = 22f, center = Offset(gx, gy))
                    drawLine(
                        color = Color.White,
                        start = Offset(gx - 34f, gy - 4f),
                        end = Offset(gx + 34f, gy - 4f),
                        strokeWidth = 10f,
                    )

                    // Target reticle
                    if (!isAnimating) {
                        val rx = goalL + goalW * targetX
                        val ry = goalT + goalH * targetY
                        val reticleColor = if (isPlayerShooting) EmeraldPrimary else GoldAccent
                        drawCircle(reticleColor.copy(alpha = 0.25f), radius = 26f, center = Offset(rx, ry))
                        drawCircle(reticleColor, radius = 26f, center = Offset(rx, ry), style = Stroke(width = 3.5f))
                        drawCircle(reticleColor, radius = 5f, center = Offset(rx, ry))
                    }

                    // Animated Football
                    val startX = w / 2f
                    val startY = h * 0.87f
                    val endX = goalL + goalW * ballEndX
                    val endY = goalT + goalH * ballEndY
                    val t = ballProgress.value
                    val curX = startX + (endX - startX) * t
                    val curY = startY + (endY - startY) * t - kotlin.math.sin(t * Math.PI).toFloat() * 48f
                    val radius = 18f * (1f - t * 0.35f)

                    drawCircle(Color.Black.copy(alpha = 0.35f), radius = radius, center = Offset(curX + 4f, curY + 6f))
                    drawCircle(Color.White, radius = radius, center = Offset(curX, curY))
                    drawCircle(Color.Black, radius = radius, center = Offset(curX, curY), style = Stroke(width = 2.5f))
                }
            }

            // Status commentary
            Text(
                text = statusText,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )

            // Power slider (only when shooting)
            if (isPlayerShooting) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("SHOT POWER", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "${(shotPower * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (shotPower > 0.92f) DangerRed else EmeraldPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Slider(
                        value = shotPower,
                        onValueChange = { shotPower = it },
                        valueRange = 0.35f..1.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = EmeraldPrimary,
                            activeTrackColor = EmeraldPrimary,
                        ),
                    )
                }
            }

            // Kick / Dive CTA
            Button(
                onClick = { executeKick() },
                enabled = !isAnimating,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .height(54.dp)
                    .testTag("penalty_shoot_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPlayerShooting) EmeraldPrimary else GoldAccent,
                    contentColor = Color.Black,
                ),
            ) {
                Icon(Icons.Rounded.SportsSoccer, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isPlayerShooting) "STRIKE PENALTY" else "DIVE & SAVE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun PenaltyDots(results: List<Boolean>) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 4.dp)) {
        for (i in 0 until maxOf(5, results.size)) {
            val c = when (results.getOrNull(i)) {
                true -> EmeraldPrimary
                false -> DangerRed
                null -> Color.White.copy(alpha = 0.18f)
            }
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(c)
            )
        }
    }
}
