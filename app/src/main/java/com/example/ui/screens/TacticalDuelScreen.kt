package com.example.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEvent
import com.example.data.model.MatchResult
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
import kotlin.random.Random

private enum class AttackCard(val title: String, val subtitle: String, val countersDefense: Int) {
    THROUGH_BALL("Through Ball", "Splits central defenders", 0), // Beats High Press
    WING_CROSS("Wing Cross", "Aerial header inside the box", 1), // Beats Low Block
    LONG_SHOT("Power Strike", "Thunderbolt from outside box", 2), // Beats Slide Tackle
    TIKI_TAKA("Tiki-Taka", "Quick triangles into 6-yard", 3), // Beats Man Mark
}

private enum class DefenseCard(val title: String, val subtitle: String, val id: Int) {
    HIGH_PRESS("High Press", "Swarm the midfield", 2),
    LOW_BLOCK("Low Block", "Pack the penalty box", 0),
    SLIDE_TACKLE("Aggressive Tackle", "Win duels aggressively", 3),
    MAN_MARK("Tight Marking", "Deny runs & crosses", 1),
}

/**
 * Offline 2-Player Pass & Play Tactical Duel:
 * Players alternate secretly picking Attack & Defense tactics on one device,
 * resolved by real player ratings + tactical rock-paper-scissors bonus!
 */
@Composable
fun TacticalDuelScreen(
    config: ActiveMatchConfig,
    hapticsEnabled: Boolean,
    onMatchFinished: (MatchResult) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val view = LocalView.current
    val rng = remember { Random(System.nanoTime()) }
    val maxRounds = 10 // 5 attacking phases each (90 mins!)

    var round by remember { mutableIntStateOf(0) }
    var homeScore by remember { mutableIntStateOf(0) }
    var awayScore by remember { mutableIntStateOf(0) }
    val goals = remember { mutableStateListOf<GoalEvent>() }

    // 0 = Attacker choosing, 1 = Defender choosing, 2 = Reveal outcome
    var phase by remember { mutableIntStateOf(0) }
    var pickedAttack by remember { mutableStateOf<AttackCard?>(null) }
    var pickedDefense by remember { mutableStateOf<DefenseCard?>(null) }
    var lastOutcome by remember { mutableStateOf("Ready for kick-off! Pass the device for turn-based legend tactics.") }
    var lastWasGoal by remember { mutableStateOf(false) }

    val homeAttacking = round % 2 == 0
    val attackerTeam = if (homeAttacking) config.homeSquad else config.awaySquad
    val defenderTeam = if (homeAttacking) config.awaySquad else config.homeSquad
    val attackerColor = if (homeAttacking) EmeraldPrimary else SkyAccent
    val defenderColor = if (homeAttacking) SkyAccent else EmeraldPrimary
    val matchMinute = ((round / maxRounds.toFloat()) * 90f).toInt().coerceAtMost(90)

    fun resolvePhase() {
        val atk = pickedAttack ?: return
        val def = pickedDefense ?: return
        val striker = attackerTeam.starters.filter { it.position.code == "FW" || it.position.code == "MF" }.random(rng)
        val gk = defenderTeam.starters.first()
        val atkRating = (striker.shooting * 0.6f + striker.dribbling * 0.4f) +
            if (atk.countersDefense == def.id) 18f else 0f
        val defRating = (gk.defending * 0.55f + defenderTeam.avgRating * 0.45f) +
            if (def.id == atk.ordinal) 14f else 0f
        val scoreProb = (0.34f + (atkRating - defRating) / 90f).coerceIn(0.14f, 0.78f)
        val scored = rng.nextFloat() < scoreProb
        val minute = ((round + 1) * 9).coerceAtMost(90)

        lastWasGoal = scored
        if (scored) {
            if (homeAttacking) homeScore++ else awayScore++
            val event = GoalEvent(
                minute = minute,
                scorerId = striker.id,
                scorerName = striker.name,
                scorerNumber = striker.number,
                isHome = homeAttacking,
            )
            goals.add(event)
            lastOutcome = "GOAL! ${minute}' #${striker.number} ${striker.name}'s ${atk.title} beats ${def.title}!"
        } else {
            lastOutcome = "DENIED! ${minute}' #${gk.number} ${gk.name} & ${def.title} stop ${striker.name}'s ${atk.title}!"
        }
        if (hapticsEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
        }
        phase = 2
    }

    ArenaBackgroundContainer(glowIntensity = 0.55f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("PASS & PLAY DUEL", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text("Offline 2P Tactical Showdown", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ArenaSurfaceElevated,
                ) {
                    Text(
                        text = "$matchMinute'",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = GoldAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }

            // Scoreboard
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = ArenaSurface,
                border = BorderStroke(1.dp, ArenaBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("P1 · ${config.homeSquad.name}", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                        Text("${config.homeSquad.avgRating} OVR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Text(
                        text = "$homeScore - $awayScore",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 40.sp,
                        color = TextPrimary,
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text("P2 · ${config.awaySquad.name}", style = MaterialTheme.typography.labelMedium, color = SkyAccent)
                        Text("${config.awaySquad.avgRating} OVR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
            }

            // Mini tactical pitch visualizer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(PitchEmeraldDark),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    for (i in 0 until 6) {
                        if (i % 2 == 0) {
                            drawRect(PitchEmeraldLight, Offset(i * w / 6f, 0f), androidx.compose.ui.geometry.Size(w / 6f, h))
                        }
                    }
                    drawLine(Color.White.copy(alpha = 0.55f), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 3f)
                    drawCircle(Color.White.copy(alpha = 0.55f), radius = h * 0.25f, center = Offset(w / 2f, h / 2f), style = Stroke(3f))

                    val fromX = if (homeAttacking) w * 0.22f else w * 0.78f
                    val toX = if (homeAttacking) w * 0.85f else w * 0.15f
                    drawLine(
                        color = attackerColor,
                        start = Offset(fromX, h * 0.5f),
                        end = Offset(toX, h * (if (phase == 2 && !lastWasGoal) 0.35f else 0.5f)),
                        strokeWidth = 6f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f)),
                    )
                    drawCircle(attackerColor, radius = 16f, center = Offset(fromX, h * 0.5f))
                    drawCircle(defenderColor, radius = 16f, center = Offset(toX, h * 0.5f))
                    drawCircle(Color.White, radius = 9f, center = Offset(if (phase == 2) toX else (fromX + toX) / 2f, h * 0.5f))
                }
            }

            // Phase Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (phase == 2 && lastWasGoal) EmeraldPrimary.copy(alpha = 0.16f) else ArenaSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    when (phase) {
                        0 -> attackerColor
                        1 -> defenderColor
                        else -> if (lastWasGoal) EmeraldPrimary else ArenaBorder
                    }
                ),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = when (phase) {
                            0 -> "TURN ${round + 1}/$maxRounds · ${attackerTeam.name.uppercase()} ATTACKS"
                            1 -> "PASS DEVICE TO ${defenderTeam.name.uppercase()} TO DEFEND"
                            else -> if (lastWasGoal) "GOAL!" else "GREAT DEFENSE!"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = when (phase) {
                            0 -> attackerColor
                            1 -> defenderColor
                            else -> if (lastWasGoal) EmeraldPrimary else GoldAccent
                        },
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when (phase) {
                            0 -> "Secretly pick an attacking play — defender won't see your choice!"
                            1 -> "Attack play locked! Pick your defensive counter:"
                            else -> lastOutcome
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                    )
                }
            }

            // Tactical Cards Grid
            if (phase == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    AttackCard.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { card ->
                                TacticCardButton(
                                    title = card.title,
                                    subtitle = card.subtitle,
                                    accent = attackerColor,
                                    onClick = {
                                        pickedAttack = card
                                        phase = 1
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            } else if (phase == 1) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    DefenseCard.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            pair.forEach { card ->
                                TacticCardButton(
                                    title = card.title,
                                    subtitle = card.subtitle,
                                    accent = defenderColor,
                                    onClick = {
                                        pickedDefense = card
                                        resolvePhase()
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (round + 1 >= maxRounds) {
                            onMatchFinished(
                                MatchResult(
                                    mode = config.mode,
                                    difficulty = config.difficulty,
                                    homeTeamName = config.homeSquad.name,
                                    awayTeamName = config.awaySquad.name,
                                    homeScore = homeScore,
                                    awayScore = awayScore,
                                    goals = goals.toList(),
                                    homeWon = homeScore > awayScore,
                                    isDraw = homeScore == awayScore,
                                    homeAvgRating = config.homeSquad.avgRating,
                                )
                            )
                        } else {
                            round++
                            pickedAttack = null
                            pickedDefense = null
                            phase = 0
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
                ) {
                    Text(
                        text = if (round + 1 >= maxRounds) "Full Time Summary" else "Next Possession →",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun TacticCardButton(
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(98.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = ArenaSurfaceElevated,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 2)
            }
        }
    }
}
