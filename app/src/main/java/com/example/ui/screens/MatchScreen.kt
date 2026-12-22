package com.example.ui.screens

import android.graphics.Paint
import android.graphics.Typeface
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FootballPlayer
import com.example.data.model.MatchResult
import com.example.data.model.Mentality
import com.example.data.model.PitchTheme
import com.example.data.model.UserSettings
import com.example.engine.FootballMatchEngine
import com.example.engine.MatchActor
import com.example.ui.ActiveMatchConfig
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.KitAwayPrimary
import com.example.ui.theme.KitAwaySecondary
import com.example.ui.theme.KitGkAway
import com.example.ui.theme.KitGkHome
import com.example.ui.theme.KitHomePrimary
import com.example.ui.theme.KitHomeSecondary
import com.example.ui.theme.PitchDaylightDark
import com.example.ui.theme.PitchDaylightLight
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldLight
import com.example.ui.theme.PitchLine
import com.example.ui.theme.PitchMidnightDark
import com.example.ui.theme.PitchMidnightLight
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LiveMatchScreen(
    config: ActiveMatchConfig,
    settings: UserSettings,
    onMatchFinished: (MatchResult) -> Unit,
    onExitMatch: () -> Unit,
) {
    val view = LocalView.current
    val engine = remember(config) {
        FootballMatchEngine(
            mode = config.mode,
            difficulty = config.difficulty,
            homeSquad = config.homeSquad,
            awaySquad = config.awaySquad,
            matchDurationSec = settings.matchDurationSec,
            isPassAndPlayLive = config.isPassAndPlayLive,
        )
    }

    var snapshot by remember { mutableStateOf(engine.getSnapshot()) }
    var showPauseDialog by remember { mutableStateOf(false) }
    var showSubsDialog by remember { mutableStateOf(false) }
    var selectedSubOutId by remember { mutableStateOf<String?>(null) }
    var lastGoalCount by remember { mutableIntStateOf(0) }
    var joyOffsetX by remember { mutableFloatStateOf(0f) }
    var joyOffsetY by remember { mutableFloatStateOf(0f) }
    var isFastForward by remember { mutableStateOf(false) }

    BackHandler {
        engine.setPaused(true)
        showPauseDialog = true
    }

    // 60fps simulation loop
    LaunchedEffect(engine, isFastForward, settings.matchSpeed) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
                    val mul = settings.matchSpeed.multiplier * if (isFastForward) 2.2f else 1f
                    engine.step(dt, mul)
                    val snap = engine.getSnapshot()
                    snapshot = snap
                    if (snap.goals.size > lastGoalCount) {
                        lastGoalCount = snap.goals.size
                        if (settings.hapticsEnabled) {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        }
                    }
                    if (snap.isFinished) {
                        onMatchFinished(engine.buildResult(config.cupMatchId))
                        return@withFrameNanos
                    }
                }
                lastNanos = nanos
            }
            if (snapshot.isFinished) break
        }
    }

    val (pitchLight, pitchDark) = when (settings.pitchTheme) {
        PitchTheme.EMERALD -> PitchEmeraldLight to PitchEmeraldDark
        PitchTheme.DAYLIGHT -> PitchDaylightLight to PitchDaylightDark
        PitchTheme.MIDNIGHT -> PitchMidnightLight to PitchMidnightDark
    }

    val activeCarrier = snapshot.ball.carrierId?.let { id -> snapshot.actors.find { it.id == id } }
    val homeHasBall = activeCarrier?.isHome ?: snapshot.ball.lastTouchHome

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ArenaBackground)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Broadcast Scoreboard Top Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            color = ArenaSurface,
            border = BorderStroke(1.dp, ArenaBorder),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Home team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(KitHomePrimary)
                    )
                    Text(
                        text = config.homeSquad.name.take(10),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Score & Clock
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${snapshot.homeScore} - ${snapshot.awayScore}",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = TextPrimary,
                    )
                    Text(
                        text = if (snapshot.stoppageMinute > 0) "${snapshot.matchMinute}+${snapshot.stoppageMinute}'" else "${snapshot.matchMinute}'",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = EmeraldPrimary,
                    )
                }

                // Away team
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = config.awaySquad.name.take(10),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(KitAwayPrimary)
                    )
                }
            }
        }

        // Quick Tactical Bar (Mentality, Subs, Auto-Sim, Speed, Pause)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(Mentality.DEFEND, Mentality.BALANCED, Mentality.ATTACK).forEach { m ->
                val active = snapshot.homeMentality == m
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { engine.setHomeMentality(m) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) EmeraldPrimary.copy(alpha = 0.22f) else ArenaSurfaceElevated,
                    border = BorderStroke(1.dp, if (active) EmeraldPrimary else ArenaBorder),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = m.short,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) EmeraldPrimary else TextSecondary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Auto-Sim toggle
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { engine.toggleAutoSim() }
                    .testTag("match_auto_toggle"),
                shape = RoundedCornerShape(10.dp),
                color = if (snapshot.autoSimHome) GoldAccent.copy(alpha = 0.22f) else ArenaSurfaceElevated,
                border = BorderStroke(1.dp, if (snapshot.autoSimHome) GoldAccent else ArenaBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        Icons.Rounded.AutoMode,
                        contentDescription = "Auto play",
                        tint = if (snapshot.autoSimHome) GoldAccent else TextSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (snapshot.autoSimHome) "AUTO" else "PLAY",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (snapshot.autoSimHome) GoldAccent else TextSecondary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // 2x Speed toggle
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { isFastForward = !isFastForward },
                shape = RoundedCornerShape(10.dp),
                color = if (isFastForward) SkyAccent.copy(alpha = 0.24f) else ArenaSurfaceElevated,
                border = BorderStroke(1.dp, if (isFastForward) SkyAccent else ArenaBorder),
            ) {
                Box(modifier = Modifier.padding(horizontal = 9.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (isFastForward) "2x" else "1x",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isFastForward) SkyAccent else TextSecondary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Pause button
            IconButton(
                onClick = {
                    engine.setPaused(true)
                    showPauseDialog = true
                },
                modifier = Modifier.testTag("match_pause_button"),
            ) {
                Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = TextPrimary)
            }
        }

        // LIVE 2D PITCH CANVAS
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(2.dp, ArenaBorder, RoundedCornerShape(18.dp)),
        ) {
            PitchCanvas(
                snapshot = snapshot,
                pitchLight = pitchLight,
                pitchDark = pitchDark,
                showPlayerNames = settings.showPlayerNames,
                modifier = Modifier.fillMaxSize(),
            )

            // Kick-off flash pill
            this@Column.AnimatedVisibility(
                visible = snapshot.kickOffFlash != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    border = BorderStroke(1.5.dp, EmeraldPrimary),
                ) {
                    Text(
                        text = snapshot.kickOffFlash ?: "",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                        color = EmeraldPrimary,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    )
                }
            }

            // GOAL! Celebration Banner
            this@Column.AnimatedVisibility(
                visible = snapshot.goalBanner != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.Center),
            ) {
                snapshot.goalBanner?.let { g ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.85f),
                        border = BorderStroke(2.dp, if (g.isHome) EmeraldPrimary else DangerRed),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 26.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "GOAL!",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 40.sp,
                                color = if (g.isHome) EmeraldPrimary else DangerRed,
                            )
                            Text(
                                text = "#${g.scorerNumber} ${g.scorerName} · ${g.minute}'",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            if (g.assistName != null) {
                                Text(
                                    text = "Assist: ${g.assistName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }
            }

            // Pass & Play Turn Pill
            if (config.isPassAndPlayLive) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, if (homeHasBall) KitHomePrimary else KitAwayPrimary),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                ) {
                    Text(
                        text = if (homeHasBall) "P1 CONTROL" else "P2 CONTROL",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (homeHasBall) KitHomePrimary else KitAwayPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // Live Commentary Ticker
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 3.dp),
            shape = RoundedCornerShape(12.dp),
            color = ArenaSurface,
            border = BorderStroke(1.dp, ArenaBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(EmeraldPrimary)
                )
                Text(
                    text = snapshot.commentary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${snapshot.homePossessionPct}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // Manual Touch Controls Deck
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left 360° Virtual Joystick
            VirtualJoystick(
                knobX = joyOffsetX,
                knobY = joyOffsetY,
                onMove = { nx, ny ->
                    joyOffsetX = nx
                    joyOffsetY = ny
                    // Pitch Y is inverted from screen Y (up on stick = attack toward y=1)
                    engine.setJoystick(nx, -ny)
                },
                onRelease = {
                    joyOffsetX = 0f
                    joyOffsetY = 0f
                    engine.setJoystick(0f, 0f)
                },
            )

            // Center mini stats & Sub button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "SHOTS ${snapshot.homeShots}-${snapshot.awayShots}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            engine.setPaused(true)
                            selectedSubOutId = null
                            showSubsDialog = true
                        }
                        .testTag("match_subs_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = ArenaSurfaceElevated,
                    border = BorderStroke(1.dp, ArenaBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Subs", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "SUB (${snapshot.homeSubsLeft})",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            // Right Action Buttons Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    // SKILL / TACKLE
                    ActionCircleButton(
                        label = if (homeHasBall) "SKILL" else "TACKLE",
                        color = if (homeHasBall) GoldAccent else DangerRed,
                        sizeDp = 56,
                        onClick = {
                            if (settings.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            engine.triggerSwitchOrTackle()
                        },
                        modifier = Modifier.testTag("match_action_tackle"),
                    )
                    // PASS / SWITCH
                    ActionCircleButton(
                        label = if (homeHasBall) "PASS" else "SWITCH",
                        color = SkyAccent,
                        sizeDp = 58,
                        onClick = {
                            if (settings.hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                            engine.triggerPass()
                        },
                        modifier = Modifier.testTag("match_action_pass"),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    // SPRINT hold button
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ArenaSurfaceElevated)
                            .border(1.5.dp, TextSecondary.copy(alpha = 0.7f), CircleShape)
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        engine.setSprinting(true)
                                        tryAwaitRelease()
                                        engine.setSprinting(false)
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Bolt, contentDescription = "Sprint", tint = GoldAccent, modifier = Modifier.size(22.dp))
                    }
                    // SHOOT hold-to-charge button
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(EmeraldPrimary, Color(0xFF0B8047))
                                )
                            )
                            .border(
                                width = if (snapshot.shotCharge > 0f) 4.dp else 2.dp,
                                color = if (snapshot.shotCharge > 0f) GoldAccent else Color.White.copy(alpha = 0.65f),
                                shape = CircleShape,
                            )
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        engine.beginChargeShot()
                                        if (settings.hapticsEnabled) {
                                            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                                        }
                                        tryAwaitRelease()
                                        engine.releaseShot()
                                    }
                                )
                            }
                            .testTag("match_action_shoot"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.SportsSoccer, contentDescription = "Shoot", tint = Color.Black, modifier = Modifier.size(22.dp))
                            Text(
                                text = if (snapshot.shotCharge > 0f) "${(snapshot.shotCharge * 100).toInt()}%" else "SHOOT",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }
    }

    // Pause Dialog
    if (showPauseDialog) {
        AlertDialog(
            onDismissRequest = {
                showPauseDialog = false
                engine.setPaused(false)
            },
            containerColor = ArenaSurface,
            title = {
                Text("Match Paused", fontFamily = DisplayFontFamily, fontSize = 28.sp, color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${config.homeSquad.name} ${snapshot.homeScore} - ${snapshot.awayScore} ${config.awaySquad.name}",
                        style = MaterialTheme.typography.titleMedium,
                        color = EmeraldPrimary,
                    )
                    Text(
                        text = "Minute: ${snapshot.matchMinute}' · Possession: ${snapshot.homePossessionPct}% · Shots: ${snapshot.homeShots}-${snapshot.awayShots}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPauseDialog = false
                        engine.setPaused(false)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Resume")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(onClick = {
                        showPauseDialog = false
                        onMatchFinished(engine.buildResult(config.cupMatchId))
                    }) {
                        Text("Finish Now", color = GoldAccent)
                    }
                    TextButton(onClick = {
                        showPauseDialog = false
                        onExitMatch()
                    }) {
                        Text("Quit", color = DangerRed)
                    }
                }
            },
        )
    }

    // Substitutions Dialog
    if (showSubsDialog) {
        val homeActors = snapshot.actors.filter { it.isHome }
        AlertDialog(
            onDismissRequest = {
                showSubsDialog = false
                engine.setPaused(false)
            },
            containerColor = ArenaSurface,
            title = {
                Text("Substitutions (${snapshot.homeSubsLeft} left)", fontFamily = DisplayFontFamily, fontSize = 26.sp, color = TextPrimary)
            },
            text = {
                Column(modifier = Modifier.height(340.dp)) {
                    Text(
                        text = if (selectedSubOutId == null) "1. Pick player on pitch to replace:" else "2. Pick fresh legend from bench:",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldPrimary,
                    )
                    Spacer(Modifier.height(8.dp))
                    if (selectedSubOutId == null) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(homeActors, key = { it.id }) { actor ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedSubOutId = actor.id },
                                    shape = RoundedCornerShape(10.dp),
                                    color = ArenaSurfaceElevated,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "#${actor.player.number} ${actor.player.name} (${actor.player.position.code})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = "${(actor.stamina * 100).toInt()}% STM",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (actor.stamina < 0.5f) DangerRed else EmeraldPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(snapshot.homeBench, key = { it.id }) { benchP: FootballPlayer ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val outId = selectedSubOutId
                                            if (outId != null) {
                                                engine.substitutePlayer(true, outId, benchP)
                                                snapshot = engine.getSnapshot()
                                            }
                                            showSubsDialog = false
                                            engine.setPaused(false)
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = ArenaSurfaceElevated,
                                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "#${benchP.number} ${benchP.name} (${benchP.position.code})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary,
                                        )
                                        Text(
                                            text = "${benchP.rating} OVR",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldAccent,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = {
                    showSubsDialog = false
                    engine.setPaused(false)
                }) {
                    Text("Close", color = TextPrimary)
                }
            },
        )
    }
}

@Composable
private fun ActionCircleButton(
    label: String,
    color: Color,
    sizeDp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.22f))
            .border(2.dp, color, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
private fun VirtualJoystick(
    knobX: Float,
    knobY: Float,
    onMove: (Float, Float) -> Unit,
    onRelease: () -> Unit,
) {
    val maxRadiusPx = 105f
    Box(
        modifier = Modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.5.dp, EmeraldPrimary.copy(alpha = 0.45f), CircleShape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = onRelease,
                    onDragCancel = onRelease,
                ) { change, dragAmount ->
                    change.consume()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val dx = (change.position.x - center.x) / (size.width / 2f)
                    val dy = (change.position.y - center.y) / (size.height / 2f)
                    val mag = hypot(dx, dy)
                    if (mag > 1f) {
                        onMove(dx / mag, dy / mag)
                    } else {
                        onMove(dx, dy)
                    }
                }
            }
            .testTag("match_joystick"),
        contentAlignment = Alignment.Center,
    ) {
        // Crosshairs
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(Color.White.copy(alpha = 0.08f), radius = size.minDimension * 0.28f)
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(size.width * 0.2f, size.height * 0.5f),
                end = Offset(size.width * 0.8f, size.height * 0.5f),
                strokeWidth = 2f,
            )
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(size.width * 0.5f, size.height * 0.2f),
                end = Offset(size.width * 0.5f, size.height * 0.8f),
                strokeWidth = 2f,
            )
        }
        // Thumb knob
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (knobX * maxRadiusPx * 0.52f).roundToInt(),
                        (knobY * maxRadiusPx * 0.52f).roundToInt(),
                    )
                }
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(EmeraldPrimary, Color(0xFF0E7D46))
                    )
                )
                .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
        )
    }
}

@Composable
private fun PitchCanvas(
    snapshot: com.example.engine.MatchSnapshot,
    pitchLight: Color,
    pitchDark: Color,
    showPlayerNames: Boolean,
    modifier: Modifier = Modifier,
) {
    val numberPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val namePaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            color = android.graphics.Color.WHITE
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val nameBgPaint = remember {
        Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.argb(165, 7, 11, 10)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Mowed grass stripes
        val stripeCount = 10
        val stripeH = h / stripeCount
        for (i in 0 until stripeCount) {
            drawRect(
                color = if (i % 2 == 0) pitchLight else pitchDark,
                topLeft = Offset(0f, i * stripeH),
                size = Size(w, stripeH + 1f),
            )
        }

        // Stadium Floodlight subtle vignette
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent, Color.Black.copy(alpha = 0.32f)),
                center = Offset(w / 2f, h / 2f),
                radius = maxOf(w, h) * 0.7f,
            )
        )

        val lineColor = PitchLine.copy(alpha = 0.72f)
        val stroke = Stroke(width = 3f)
        val pad = 12f
        // Outer pitch boundary
        drawRect(
            color = lineColor,
            topLeft = Offset(pad, pad),
            size = Size(w - pad * 2, h - pad * 2),
            style = stroke,
        )
        // Halfway line & center circle
        drawLine(lineColor, Offset(pad, h / 2f), Offset(w - pad, h / 2f), strokeWidth = 3f)
        drawCircle(lineColor, radius = minOf(w, h) * 0.14f, center = Offset(w / 2f, h / 2f), style = stroke)
        drawCircle(lineColor, radius = 6f, center = Offset(w / 2f, h / 2f))

        // Top & Bottom penalty boxes
        val penW = w * 0.56f
        val penH = h * 0.16f
        val sixW = w * 0.28f
        val sixH = h * 0.06f
        drawRect(lineColor, Offset((w - penW) / 2f, pad), Size(penW, penH), style = stroke)
        drawRect(lineColor, Offset((w - sixW) / 2f, pad), Size(sixW, sixH), style = stroke)
        drawRect(lineColor, Offset((w - penW) / 2f, h - pad - penH), Size(penW, penH), style = stroke)
        drawRect(lineColor, Offset((w - sixW) / 2f, h - pad - sixH), Size(sixW, sixH), style = stroke)

        // Penalty spots
        drawCircle(lineColor, 4.5f, Offset(w / 2f, pad + h * 0.115f))
        drawCircle(lineColor, 4.5f, Offset(w / 2f, h - pad - h * 0.115f))

        // Goals with ripple animation
        val goalLeft = FootballMatchEngine.GOAL_MIN_X * w
        val goalRight = FootballMatchEngine.GOAL_MAX_X * w
        val goalW = goalRight - goalLeft
        val goalTopDepth = 16f + snapshot.goalNetRippleTop * 14f
        val goalBotDepth = 16f + snapshot.goalNetRippleBottom * 14f

        // Top Goal (Away)
        drawRect(
            color = if (snapshot.goalNetRippleTop > 0.05f) EmeraldPrimary.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.18f),
            topLeft = Offset(goalLeft, pad - goalTopDepth * 0.5f),
            size = Size(goalW, goalTopDepth),
        )
        drawRect(
            color = Color.White,
            topLeft = Offset(goalLeft, pad - goalTopDepth * 0.5f),
            size = Size(goalW, goalTopDepth),
            style = Stroke(width = 4f),
        )
        // Bottom Goal (Home)
        drawRect(
            color = if (snapshot.goalNetRippleBottom > 0.05f) DangerRed.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.18f),
            topLeft = Offset(goalLeft, h - pad - goalBotDepth * 0.5f),
            size = Size(goalW, goalBotDepth),
        )
        drawRect(
            color = Color.White,
            topLeft = Offset(goalLeft, h - pad - goalBotDepth * 0.5f),
            size = Size(goalW, goalBotDepth),
            style = Stroke(width = 4f),
        )

        // Draw Players (Kit tokens with real jersey numbers)
        val actorRadius = (minOf(w, h) * 0.036f).coerceIn(18f, 30f)
        numberPaint.textSize = actorRadius * 1.12f
        namePaint.textSize = actorRadius * 0.72f

        for (a: MatchActor in snapshot.actors) {
            val px = a.x * w
            val py = (1f - a.y) * h
            val isControlled = a.id == snapshot.controlledHomeId || a.id == snapshot.controlledAwayId
            val hasBall = a.id == snapshot.ball.carrierId

            // Ground shadow
            drawCircle(
                color = Color.Black.copy(alpha = 0.34f),
                radius = actorRadius * 1.02f,
                center = Offset(px + 2f, py + 4f),
            )

            // Controlled highlight halo & facing arrow
            if (isControlled && !snapshot.autoSimHome && a.isHome) {
                drawCircle(
                    color = GoldAccent.copy(alpha = 0.85f),
                    radius = actorRadius + 6f,
                    center = Offset(px, py),
                    style = Stroke(width = 3.5f),
                )
                // Stamina arc around controlled player
                drawArc(
                    color = if (a.stamina > 0.4f) EmeraldPrimary else DangerRed,
                    startAngle = -90f,
                    sweepAngle = 360f * a.stamina,
                    useCenter = false,
                    topLeft = Offset(px - actorRadius - 10f, py - actorRadius - 10f),
                    size = Size((actorRadius + 10f) * 2f, (actorRadius + 10f) * 2f),
                    style = Stroke(width = 2.5f, cap = StrokeCap.Round),
                )
            } else if (hasBall) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.75f),
                    radius = actorRadius + 4.5f,
                    center = Offset(px, py),
                    style = Stroke(width = 2.5f),
                )
            }

            // Facing chevron dot
            val fx = px + cos(a.facingAngle) * (actorRadius + 4f)
            val fy = py - sin(a.facingAngle) * (actorRadius + 4f)
            drawCircle(
                color = Color.White.copy(alpha = 0.8f),
                radius = 3.5f,
                center = Offset(fx, fy),
            )

            // Kit fill & border
            val kitFill = when {
                a.isHome && a.isGk -> KitGkHome
                !a.isHome && a.isGk -> KitGkAway
                a.isHome -> KitHomePrimary
                else -> KitAwayPrimary
            }
            val kitRim = if (a.isHome) KitHomeSecondary else KitAwaySecondary

            drawCircle(color = kitFill, radius = actorRadius, center = Offset(px, py))
            drawCircle(color = kitRim, radius = actorRadius, center = Offset(px, py), style = Stroke(width = 3f))

            // Authentic jersey number
            numberPaint.color = if (a.isHome && !a.isGk) Color.Black.toArgb() else Color.White.toArgb()
            val textY = py - (numberPaint.descent() + numberPaint.ascent()) / 2f
            drawContext.canvas.nativeCanvas.drawText("${a.player.number}", px, textY, numberPaint)

            // Captain armband dot
            if (a.isCaptain) {
                drawCircle(color = GoldAccent, radius = 4.5f, center = Offset(px + actorRadius * 0.72f, py - actorRadius * 0.72f))
            }

            // Player name pill (shown for ball carrier, controlled player, or all if enabled)
            if (showPlayerNames && (isControlled || hasBall || a.isCaptain)) {
                val label = a.player.shortName
                val tw = namePaint.measureText(label)
                val pillTop = py + actorRadius + 5f
                val pillRect = android.graphics.RectF(
                    px - tw / 2f - 7f,
                    pillTop,
                    px + tw / 2f + 7f,
                    pillTop + namePaint.textSize + 8f,
                )
                drawContext.canvas.nativeCanvas.drawRoundRect(pillRect, 8f, 8f, nameBgPaint)
                drawContext.canvas.nativeCanvas.drawText(label, px, pillTop + namePaint.textSize + 2f, namePaint)
            }
        }

        // Draw Football with shadow & height arc
        val bx = snapshot.ball.x * w
        val by = (1f - snapshot.ball.y) * h
        val lift = snapshot.ball.height * 46f
        val ballRadius = (minOf(w, h) * 0.017f).coerceIn(8f, 13f) + lift * 0.14f

        // Ground shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.42f),
            radius = ballRadius * 0.9f,
            center = Offset(bx + lift * 0.25f + 2f, by + lift * 0.3f + 3f),
        )
        // Outer white ball
        drawCircle(
            color = Color.White,
            radius = ballRadius,
            center = Offset(bx, by - lift),
        )
        drawCircle(
            color = Color.Black.copy(alpha = 0.8f),
            radius = ballRadius,
            center = Offset(bx, by - lift),
            style = Stroke(width = 2f),
        )
        // Classic pentagon spot
        drawCircle(
            color = Color(0xFF1A1F21),
            radius = ballRadius * 0.36f,
            center = Offset(bx + sin(snapshot.version * 0.25f) * 2f, by - lift),
        )
    }
}
