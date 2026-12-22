package com.example.engine

import com.example.data.model.Difficulty
import com.example.data.model.FootballPlayer
import com.example.data.model.Formation
import com.example.data.model.GameMode
import com.example.data.model.GoalEvent
import com.example.data.model.MatchResult
import com.example.data.model.Mentality
import com.example.data.model.Squad
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

data class MatchActor(
    val id: String,
    val player: FootballPlayer,
    val isHome: Boolean,
    val slotIndex: Int,
    val isGk: Boolean,
    val isCaptain: Boolean,
    var x: Float,
    var y: Float,
    var homeX: Float,
    var homeY: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingAngle: Float = if (isHome) (PI / 2f).toFloat() else (-PI / 2f).toFloat(),
    var stamina: Float = 1f,
    var kickCooldown: Float = 0f,
    var tackleCooldown: Float = 0f,
    var stunnedTimer: Float = 0f,
)

data class BallState(
    var x: Float = 0.5f,
    var y: Float = 0.5f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var height: Float = 0f, // 0 = turf, >0 = lofted
    var vz: Float = 0f,
    var carrierId: String? = null,
    var lastTouchId: String? = null,
    var lastTouchHome: Boolean = true,
    var prevTouchId: String? = null,
    var prevTouchHome: Boolean = true,
    var isShot: Boolean = false,
)

data class MatchSnapshot(
    val actors: List<MatchActor>,
    val ball: BallState,
    val controlledHomeId: String?,
    val controlledAwayId: String?,
    val homeScore: Int,
    val awayScore: Int,
    val matchMinute: Int,
    val stoppageMinute: Int,
    val homeShots: Int,
    val awayShots: Int,
    val homePossessionPct: Int,
    val homePasses: Int,
    val awayPasses: Int,
    val commentary: String,
    val goalBanner: GoalEvent?,
    val goalNetRippleTop: Float, // 0..1
    val goalNetRippleBottom: Float, // 0..1
    val isFinished: Boolean,
    val isPaused: Boolean,
    val autoSimHome: Boolean,
    val homeMentality: Mentality,
    val awayMentality: Mentality,
    val shotCharge: Float, // 0..1
    val kickOffFlash: String?,
    val homeSubsLeft: Int,
    val awaySubsLeft: Int,
    val homeBench: List<FootballPlayer>,
    val awayBench: List<FootballPlayer>,
    val goals: List<GoalEvent>,
    val homeYellowCards: Int = 0,
    val awayYellowCards: Int = 0,
    val lastRippleTime: Float = 0f,
    val version: Long = 0L,
)

class FootballMatchEngine(
    val mode: GameMode,
    val difficulty: Difficulty,
    val homeSquad: Squad,
    val awaySquad: Squad,
    val matchDurationSec: Int,
    val isPassAndPlayLive: Boolean = false,
) {
    companion object {
        const val GOAL_MIN_X = 0.365f
        const val GOAL_MAX_X = 0.635f
        const val PICKUP_RADIUS = 0.036f
        const val GK_CATCH_RADIUS = 0.048f
        const val TACKLE_RADIUS = 0.062f
    }

    private val rng = Random(System.nanoTime())
    private val actors = mutableListOf<MatchActor>()
    private val ball = BallState()
    private val goals = mutableListOf<GoalEvent>()
    private val homeBench = homeSquad.bench.toMutableList()
    private val awayBench = awaySquad.bench.toMutableList()

    private var controlledHomeId: String? = null
    private var controlledAwayId: String? = null
    private var homeScore = 0
    private var awayScore = 0
    private var homeShots = 0
    private var awayShots = 0
    private var homePasses = 0
    private var awayPasses = 0
    private var homePossTicks = 1f
    private var awayPossTicks = 1f
    private var elapsedSec = 0f
    private var stoppageTime = 2
    private var goalCelebrationTimer = 0f
    private var goalBanner: GoalEvent? = null
    private var lastScorerWasHome = true
    private var netRippleTop = 0f
    private var netRippleBottom = 0f
    private var commentary = "Kick-off! Legends ready under the floodlights."
    private var kickOffFlash: String? = "KICK OFF"
    private var kickOffFlashTimer = 1.6f

    private var isPaused = false
    private var isFinished = false
    private var autoSimHome = false
    private var homeMentality = homeSquad.mentality
    private var awayMentality = Mentality.BALANCED
    private var homeSubsLeft = 3
    private var awaySubsLeft = 3
    private var version = 0L

    // Manual input state
    private var joyX = 0f
    private var joyY = 0f
    private var isSprinting = false
    private var isChargingShot = false
    private var shotCharge = 0f

    init {
        spawnTeams()
        resetKickoff(homeStarts = true)
    }

    private fun spawnTeams() {
        actors.clear()
        val homeSlots = homeSquad.formation.homeSlots
        val awaySlots = awaySquad.formation.homeSlots

        homeSquad.starters.forEachIndexed { idx, p ->
            val (sx, sy) = homeSlots.getOrElse(idx) { 0.5f to 0.45f }
            val actor = MatchActor(
                id = "h_${idx}_${p.id}",
                player = p,
                isHome = true,
                slotIndex = idx,
                isGk = idx == 0,
                isCaptain = p.id == homeSquad.captainId,
                x = sx,
                y = sy,
                homeX = sx,
                homeY = sy,
            )
            actors.add(actor)
        }

        awaySquad.starters.forEachIndexed { idx, p ->
            val (sx, sy) = awaySlots.getOrElse(idx) { 0.5f to 0.45f }
            val mx = 1f - sx
            val my = 1f - sy
            val actor = MatchActor(
                id = "a_${idx}_${p.id}",
                player = p,
                isHome = false,
                slotIndex = idx,
                isGk = idx == 0,
                isCaptain = p.id == awaySquad.captainId,
                x = mx,
                y = my,
                homeX = mx,
                homeY = my,
            )
            actors.add(actor)
        }

        controlledHomeId = actors.lastOrNull { it.isHome && !it.isGk }?.id
        controlledAwayId = actors.lastOrNull { !it.isHome && !it.isGk }?.id
    }

    private fun resetKickoff(homeStarts: Boolean) {
        val homeSlots = homeSquad.formation.homeSlots
        val awaySlots = awaySquad.formation.homeSlots
        actors.forEach { a ->
            val (sx, sy) = if (a.isHome) homeSlots.getOrElse(a.slotIndex) { 0.5f to 0.4f }
            else awaySlots.getOrElse(a.slotIndex) { 0.5f to 0.4f }
            a.vx = 0f
            a.vy = 0f
            a.kickCooldown = 0.25f
            a.tackleCooldown = 0f
            a.stunnedTimer = 0f
            if (a.isHome) {
                a.x = sx
                a.y = sy.coerceAtMost(0.47f)
                a.facingAngle = (PI / 2f).toFloat()
            } else {
                a.x = 1f - sx
                a.y = (1f - sy).coerceAtLeast(0.53f)
                a.facingAngle = (-PI / 2f).toFloat()
            }
        }
        ball.x = 0.5f
        ball.y = 0.5f
        ball.vx = 0f
        ball.vy = 0f
        ball.height = 0f
        ball.vz = 0f
        ball.isShot = false
        ball.carrierId = null

        val kicker = if (homeStarts) {
            actors.filter { it.isHome && !it.isGk }.maxByOrNull { it.y }
        } else {
            actors.filter { !it.isHome && !it.isGk }.minByOrNull { it.y }
        }
        if (kicker != null) {
            kicker.x = 0.5f
            kicker.y = if (homeStarts) 0.485f else 0.515f
            ball.carrierId = kicker.id
            ball.lastTouchId = kicker.id
            ball.lastTouchHome = kicker.isHome
            if (homeStarts) controlledHomeId = kicker.id else controlledAwayId = kicker.id
        }
    }

    fun setJoystick(dx: Float, dy: Float) {
        val mag = hypot(dx, dy)
        if (mag > 1f) {
            joyX = dx / mag
            joyY = dy / mag
        } else {
            joyX = dx
            joyY = dy
        }
    }

    fun setSprinting(sprinting: Boolean) {
        isSprinting = sprinting
    }

    fun beginChargeShot() {
        isChargingShot = true
    }

    fun releaseShot() {
        if (!isChargingShot) return
        isChargingShot = false
        val power = (0.35f + shotCharge * 0.65f).coerceIn(0.35f, 1f)
        shotCharge = 0f
        val ctrl = activeHumanActor() ?: return
        if (ball.carrierId == ctrl.id) {
            performShot(ctrl, power)
        } else {
            // If not carrying ball, act as pressing lunge/clearance
            performTackleOrPress(ctrl)
        }
    }

    fun triggerPass() {
        val ctrl = activeHumanActor() ?: return
        if (ball.carrierId == ctrl.id) {
            performSmartPass(ctrl, joyX, joyY)
        } else {
            switchToNearestDefender(isHome = ctrl.isHome)
        }
    }

    fun triggerSwitchOrTackle() {
        val ctrl = activeHumanActor() ?: return
        if (ball.carrierId == ctrl.id) {
            // Skill burst dodge
            performSkillBurst(ctrl)
        } else {
            performTackleOrPress(ctrl)
        }
    }

    fun triggerSwitchPlayer() {
        val isHome = activeHumanIsHome()
        switchToNearestDefender(isHome = isHome)
    }

    fun togglePause() {
        isPaused = !isPaused
    }

    fun setPaused(paused: Boolean) {
        isPaused = paused
    }

    fun toggleAutoSim() {
        autoSimHome = !autoSimHome
        commentary = if (autoSimHome) "Tactical Auto-Sim engaged." else "Manual control restored."
    }

    fun setHomeMentality(m: Mentality) {
        homeMentality = m
        commentary = "Home mentality shifted to ${m.label}."
    }

    fun substitutePlayer(isHome: Boolean, outActorId: String, benchPlayer: FootballPlayer): Boolean {
        if (isHome && homeSubsLeft <= 0) return false
        if (!isHome && awaySubsLeft <= 0) return false
        val idx = actors.indexOfFirst { it.id == outActorId && it.isHome == isHome }
        if (idx < 0) return false
        val old = actors[idx]
        val newActor = old.copy(
            id = "${if (isHome) "h" else "a"}_sub_${benchPlayer.id}_${System.nanoTime()}",
            player = benchPlayer,
            stamina = 1f,
            kickCooldown = 0.2f,
            tackleCooldown = 0f,
            stunnedTimer = 0f,
        )
        actors[idx] = newActor
        if (isHome) {
            homeBench.remove(benchPlayer)
            homeSubsLeft--
            if (controlledHomeId == old.id) controlledHomeId = newActor.id
        } else {
            awayBench.remove(benchPlayer)
            awaySubsLeft--
            if (controlledAwayId == old.id) controlledAwayId = newActor.id
        }
        commentary = "SUB: #${benchPlayer.number} ${benchPlayer.name} replaces #${old.player.number} ${old.player.name}."
        return true
    }

    private fun activeHumanIsHome(): Boolean {
        if (!isPassAndPlayLive) return true
        val carrier = ball.carrierId?.let { id -> actors.find { it.id == id } }
        return carrier?.isHome ?: ball.lastTouchHome
    }

    private fun activeHumanActor(): MatchActor? {
        val isHome = activeHumanIsHome()
        val id = if (isHome) controlledHomeId else controlledAwayId
        return actors.find { it.id == id } ?: actors.firstOrNull { it.isHome == isHome && !it.isGk }
    }

    fun step(rawDt: Float, speedMultiplier: Float = 1f) {
        if (isPaused || isFinished) return
        val dt = (rawDt * speedMultiplier).coerceIn(0f, 0.05f)
        version++

        // Decay visual ripples
        netRippleTop = (netRippleTop - dt * 1.1f).coerceAtLeast(0f)
        netRippleBottom = (netRippleBottom - dt * 1.1f).coerceAtLeast(0f)
        if (kickOffFlashTimer > 0f) {
            kickOffFlashTimer -= dt
            if (kickOffFlashTimer <= 0f) kickOffFlash = null
        }

        // Goal celebration freeze
        if (goalCelebrationTimer > 0f) {
            goalCelebrationTimer -= rawDt
            if (goalCelebrationTimer <= 0f) {
                goalBanner = null
                resetKickoff(homeStarts = !lastScorerWasHome)
            }
            return
        }

        // Match clock
        elapsedSec += dt
        val totalTargetSec = matchDurationSec.toFloat()
        if (elapsedSec >= totalTargetSec + 2.5f) {
            isFinished = true
            commentary = "FULL TIME! Final score ${homeScore} - ${awayScore}."
            return
        }

        // Shot charge
        if (isChargingShot) {
            shotCharge = (shotCharge + rawDt * 1.45f).coerceAtMost(1f)
        }

        // Track possession
        val currentCarrier = ball.carrierId?.let { id -> actors.find { it.id == id } }
        if (currentCarrier != null) {
            if (currentCarrier.isHome) homePossTicks += dt else awayPossTicks += dt
        } else {
            if (ball.lastTouchHome) homePossTicks += dt * 0.4f else awayPossTicks += dt * 0.4f
        }

        // Ensure manual control sticks to ball carrier when own team holds ball
        if (currentCarrier != null) {
            if (currentCarrier.isHome) controlledHomeId = currentCarrier.id
            else controlledAwayId = currentCarrier.id
        } else {
            // Auto-switch off-ball lightly if controlled player is very far
            val ctrl = actors.find { it.id == controlledHomeId }
            if (ctrl != null && hypot(ctrl.x - ball.x, ctrl.y - ball.y) > 0.42f && autoSimHome) {
                switchToNearestDefender(true)
            }
        }

        // Update actors
        for (a in actors) {
            a.kickCooldown = (a.kickCooldown - dt).coerceAtLeast(0f)
            a.tackleCooldown = (a.tackleCooldown - dt).coerceAtLeast(0f)
            a.stunnedTimer = (a.stunnedTimer - dt).coerceAtLeast(0f)

            if (a.stunnedTimer > 0f) {
                a.vx *= 0.85f
                a.vy *= 0.85f
                moveActor(a, dt)
                continue
            }

            val isControlledByHuman = when {
                a.isHome && !autoSimHome && a.id == controlledHomeId && activeHumanIsHome() -> true
                isPassAndPlayLive && !a.isHome && a.id == controlledAwayId && !activeHumanIsHome() -> true
                else -> false
            }

            if (isControlledByHuman) {
                updateHumanActor(a, dt)
            } else if (a.isGk) {
                updateGoalkeeper(a, dt)
            } else {
                updateAiActor(a, dt)
            }
            moveActor(a, dt)
        }

        // Light separation to prevent player stacking
        resolveSeparation()

        // Update ball & collisions
        updateBall(dt)
    }

    private fun effectiveSpeed(a: MatchActor): Float {
        val paceFactor = 0.72f + (a.player.pace / 100f) * 0.56f
        val captainBoost = if (a.isCaptain) 1.04f else 1f
        val staminaFactor = 0.80f + a.stamina * 0.20f
        val diffFactor = if (a.isHome) 1f else difficulty.aiSkillFactor.coerceIn(0.82f, 1.08f)
        val carrierPenalty = if (ball.carrierId == a.id) 0.90f else 1f
        return 0.19f * paceFactor * captainBoost * staminaFactor * diffFactor * carrierPenalty
    }

    private fun updateHumanActor(a: MatchActor, dt: Float) {
        val mag = hypot(joyX, joyY)
        val baseSpeed = effectiveSpeed(a)
        val sprintMul = if (isSprinting && a.stamina > 0.12f) 1.28f else 1.0f
        if (mag > 0.08f) {
            val targetVx = joyX * baseSpeed * sprintMul
            val targetVy = joyY * baseSpeed * sprintMul
            a.vx += (targetVx - a.vx) * (dt * 12f).coerceAtMost(1f)
            a.vy += (targetVy - a.vy) * (dt * 12f).coerceAtMost(1f)
            a.facingAngle = atan2(joyY, joyX)
            a.stamina = (a.stamina - dt * if (isSprinting) 0.055f else 0.014f).coerceAtLeast(0.18f)
        } else {
            a.vx *= 0.78f
            a.vy *= 0.78f
            a.stamina = (a.stamina + dt * 0.025f).coerceAtMost(1f)
        }
    }

    private fun updateGoalkeeper(gk: MatchActor, dt: Float) {
        val goalY = if (gk.isHome) 0.048f else 0.952f
        val desiredX = ball.x.coerceIn(GOAL_MIN_X - 0.02f, GOAL_MAX_X + 0.02f)
        val incomingThreat = ball.isShot && ((gk.isHome && ball.vy < -0.15f) || (!gk.isHome && ball.vy > 0.15f))
        val targetX = if (incomingThreat) {
            // Predict ball X at goal line
            val t = ((goalY - ball.y) / ball.vy).coerceIn(0f, 1.5f)
            (ball.x + ball.vx * t).coerceIn(GOAL_MIN_X - 0.04f, GOAL_MAX_X + 0.04f)
        } else desiredX

        val gkSpeed = 0.24f * (0.75f + gk.player.defending / 320f)
        val dx = targetX - gk.x
        val dy = goalY - gk.y
        gk.vx = (dx * 5.2f).coerceIn(-gkSpeed, gkSpeed)
        gk.vy = (dy * 5.0f).coerceIn(-gkSpeed, gkSpeed)
        gk.facingAngle = atan2(ball.y - gk.y, ball.x - gk.x)

        // GK holding ball: distribute after brief moment
        if (ball.carrierId == gk.id && gk.kickCooldown <= 0f) {
            val teammate = actors.filter { it.isHome == gk.isHome && !it.isGk }
                .minByOrNull { hypot(it.x - gk.x, it.y - gk.y) + if (gk.isHome) -it.y * 0.4f else it.y * 0.4f }
            if (teammate != null) {
                passBallTo(gk, teammate.x, teammate.y, speed = 0.56f)
                commentary = "#${gk.player.number} ${gk.player.name} rolls it out to #${teammate.player.number} ${teammate.player.name}."
            }
        }
    }

    private fun updateAiActor(a: MatchActor, dt: Float) {
        val teamHasBall = ball.carrierId?.let { id -> actors.find { it.id == id }?.isHome == a.isHome } ?: false
        val mentalityBias = if (a.isHome) homeMentality.attackBias else -awayMentality.attackBias
        val speed = effectiveSpeed(a)

        if (ball.carrierId == a.id) {
            // AI with ball: dribble toward goal, pass if pressed, shoot when in range
            val oppGoalY = if (a.isHome) 0.99f else 0.01f
            val distToGoal = hypot(0.5f - a.x, oppGoalY - a.y)
            val nearestOpp = actors.filter { it.isHome != a.isHome && !it.isGk }
                .minByOrNull { hypot(it.x - a.x, it.y - a.y) }
            val oppDist = nearestOpp?.let { hypot(it.x - a.x, it.y - a.y) } ?: 1f

            // Shoot decision
            val shootRange = if (a.player.position.code == "FW") 0.31f else 0.25f
            if (distToGoal < shootRange && a.kickCooldown <= 0f && rng.nextFloat() < dt * (2.6f * if (a.isHome) 1f else difficulty.reactionRate)) {
                performShot(a, power = (0.72f + rng.nextFloat() * 0.28f))
                return
            }

            // Pass decision if pressured or deep
            val passChance = when {
                oppDist < 0.09f -> 3.4f
                distToGoal > 0.55f -> 1.8f
                else -> 0.9f
            }
            if (a.kickCooldown <= 0f && rng.nextFloat() < dt * passChance) {
                val mate = findBestAiPassTarget(a)
                if (mate != null) {
                    passBallTo(a, mate.x, mate.y, speed = 0.54f)
                    return
                }
            }

            // Dribble forward & avoid nearest defender
            var tx = 0.5f - a.x
            var ty = oppGoalY - a.y
            if (nearestOpp != null && oppDist < 0.14f) {
                tx += (a.x - nearestOpp.x) * 2.2f
                ty += (a.y - nearestOpp.y) * 0.6f
            }
            val mag = hypot(tx, ty).coerceAtLeast(0.001f)
            a.vx = (tx / mag) * speed
            a.vy = (ty / mag) * speed
            a.facingAngle = atan2(a.vy, a.vx)
            return
        }

        // Closest defender chases ball
        val teammates = actors.filter { it.isHome == a.isHome && !it.isGk }
        val closestToBall = teammates.minByOrNull { hypot(it.x - ball.x, it.y - ball.y) }
        val shouldChase = closestToBall?.id == a.id && (!teamHasBall || ball.carrierId == null)

        val (targetX, targetY) = if (shouldChase) {
            ball.x to ball.y
        } else {
            // Tactical anchor shifted by ball Y and mentality
            val ballShiftY = (ball.y - 0.5f) * 0.36f
            val ballShiftX = (ball.x - 0.5f) * 0.25f
            val tx = (a.homeX + ballShiftX).coerceIn(0.08f, 0.92f)
            val ty = (a.homeY + ballShiftY + mentalityBias + if (teamHasBall) (if (a.isHome) 0.08f else -0.08f) else 0f)
                .coerceIn(0.08f, 0.92f)
            tx to ty
        }

        val dx = targetX - a.x
        val dy = targetY - a.y
        val dist = hypot(dx, dy)
        if (dist > 0.015f) {
            val factor = if (shouldChase) 1.0f else (dist * 3.5f).coerceAtMost(0.92f)
            a.vx = (dx / dist) * speed * factor
            a.vy = (dy / dist) * speed * factor
            a.facingAngle = atan2(dy, dx)
        } else {
            a.vx *= 0.8f
            a.vy *= 0.8f
        }

        // Opportunistic AI tackle
        if (shouldChase && ball.carrierId != null && !teamHasBall && a.tackleCooldown <= 0f) {
            val distBall = hypot(ball.x - a.x, ball.y - a.y)
            val tackleProb = if (a.isHome) 0.65f else difficulty.reactionRate * 0.8f
            if (distBall < 0.055f && rng.nextFloat() < dt * 2.2f * tackleProb) {
                attemptTackle(a)
            }
        }
    }

    private fun moveActor(a: MatchActor, dt: Float) {
        a.x = (a.x + a.vx * dt).coerceIn(0.03f, 0.97f)
        a.y = (a.y + a.vy * dt).coerceIn(0.025f, 0.975f)
    }

    private fun resolveSeparation() {
        val minDist = 0.044f
        for (i in 0 until actors.size) {
            for (j in i + 1 until actors.size) {
                val a = actors[i]
                val b = actors[j]
                val dx = b.x - a.x
                val dy = b.y - a.y
                val d = hypot(dx, dy)
                if (d in 0.0001f..minDist) {
                    val push = (minDist - d) * 0.45f
                    val nx = dx / d
                    val ny = dy / d
                    a.x = (a.x - nx * push).coerceIn(0.03f, 0.97f)
                    a.y = (a.y - ny * push).coerceIn(0.025f, 0.975f)
                    b.x = (b.x + nx * push).coerceIn(0.03f, 0.97f)
                    b.y = (b.y + ny * push).coerceIn(0.025f, 0.975f)
                }
            }
        }
    }

    private fun updateBall(dt: Float) {
        val carrier = ball.carrierId?.let { id -> actors.find { it.id == id } }
        if (carrier != null) {
            val lead = 0.024f
            ball.x = (carrier.x + cos(carrier.facingAngle) * lead).coerceIn(0.02f, 0.98f)
            ball.y = (carrier.y + sin(carrier.facingAngle) * lead).coerceIn(0.015f, 0.985f)
            ball.vx = carrier.vx
            ball.vy = carrier.vy
            ball.height = 0f
            ball.isShot = false
        } else {
            // Free ball physics
            ball.x += ball.vx * dt
            ball.y += ball.vy * dt
            val friction = if (ball.isShot) 0.988f else 0.968f
            ball.vx *= friction
            ball.vy *= friction

            // Vertical arc
            if (ball.height > 0f || ball.vz > 0f) {
                ball.height += ball.vz * dt
                ball.vz -= 2.6f * dt
                if (ball.height < 0f) {
                    ball.height = 0f
                    ball.vz = -ball.vz * 0.35f
                    if (abs(ball.vz) < 0.08f) ball.vz = 0f
                }
            }

            // Check goals BEFORE wall bounce!
            if (ball.y >= 0.992f && ball.x in GOAL_MIN_X..GOAL_MAX_X) {
                registerGoal(homeScored = true)
                return
            }
            if (ball.y <= 0.008f && ball.x in GOAL_MIN_X..GOAL_MAX_X) {
                registerGoal(homeScored = false)
                return
            }

            // Touchline bounce
            if (ball.x < 0.025f) {
                ball.x = 0.025f
                ball.vx = abs(ball.vx) * 0.72f
            } else if (ball.x > 0.975f) {
                ball.x = 0.975f
                ball.vx = -abs(ball.vx) * 0.72f
            }
            // Endline bounce (outside goal mouth)
            if (ball.y < 0.018f) {
                ball.y = 0.018f
                ball.vy = abs(ball.vy) * 0.65f
                ball.isShot = false
            } else if (ball.y > 0.982f) {
                ball.y = 0.982f
                ball.vy = -abs(ball.vy) * 0.65f
                ball.isShot = false
            }

            // Ball pickup / GK save detection
            for (a in actors) {
                if (a.kickCooldown > 0f || a.stunnedTimer > 0f) continue
                val dist = hypot(a.x - ball.x, a.y - ball.y)
                val radius = if (a.isGk) GK_CATCH_RADIUS else PICKUP_RADIUS
                if (dist < radius && ball.height < if (a.isGk) 0.45f else 0.25f) {
                    if (ball.isShot && a.isGk) {
                        val ballSpeed = hypot(ball.vx, ball.vy)
                        val saveChance = ((a.player.defending / 100f) * 0.78f + 0.14f - ballSpeed * 0.25f)
                            .coerceIn(0.28f, 0.88f)
                        if (rng.nextFloat() < saveChance) {
                            claimBall(a)
                            a.kickCooldown = 0.55f
                            commentary = "SAVE! #${a.player.number} ${a.player.name} stops a fierce strike!"
                        } else {
                            // Parried deflection
                            ball.vx = -ball.vx * 0.45f + (rng.nextFloat() - 0.5f) * 0.25f
                            ball.vy = -ball.vy * 0.42f
                            ball.isShot = false
                            a.kickCooldown = 0.45f
                            commentary = "Parried by #${a.player.number} ${a.player.name}!"
                        }
                    } else {
                        claimBall(a)
                    }
                    break
                }
            }
        }
    }

    private fun claimBall(a: MatchActor) {
        if (ball.lastTouchId != a.id) {
            ball.prevTouchId = ball.lastTouchId
            ball.prevTouchHome = ball.lastTouchHome
        }
        ball.carrierId = a.id
        ball.lastTouchId = a.id
        ball.lastTouchHome = a.isHome
        ball.isShot = false
        ball.height = 0f
        ball.vz = 0f
    }

    private fun performSmartPass(a: MatchActor, aimX: Float, aimY: Float) {
        val candidates = actors.filter { it.isHome == a.isHome && it.id != a.id && !it.isGk }
        if (candidates.isEmpty()) return
        val hasAim = hypot(aimX, aimY) > 0.18f
        val target = candidates.minByOrNull { mate ->
            val dx = mate.x - a.x
            val dy = mate.y - a.y
            val dist = hypot(dx, dy).coerceAtLeast(0.01f)
            if (hasAim) {
                val aimMag = hypot(aimX, aimY)
                val dot = (dx * aimX + dy * aimY) / (dist * aimMag)
                (1f - dot) * 1.4f + dist * 0.45f
            } else {
                val forwardBonus = if (a.isHome) -dy else dy
                dist + forwardBonus * 0.5f
            }
        } ?: return

        passBallTo(a, target.x + target.vx * 0.28f, target.y + target.vy * 0.28f, speed = 0.58f)
        commentary = "#${a.player.number} ${a.player.name} feeds #${target.player.number} ${target.player.name}."
    }

    private fun findBestAiPassTarget(a: MatchActor): MatchActor? {
        val forwardDir = if (a.isHome) 1f else -1f
        return actors.filter { it.isHome == a.isHome && it.id != a.id && !it.isGk }
            .filter { mate -> hypot(mate.x - a.x, mate.y - a.y) in 0.10f..0.46f }
            .maxByOrNull { mate ->
                val advance = (mate.y - a.y) * forwardDir * 2.1f
                val openSpace = actors.filter { it.isHome != a.isHome }
                    .minOfOrNull { hypot(it.x - mate.x, it.y - mate.y) } ?: 0.3f
                advance + openSpace * 1.4f + rng.nextFloat() * 0.15f
            }
    }

    private fun passBallTo(from: MatchActor, tx: Float, ty: Float, speed: Float) {
        val dx = tx - from.x
        val dy = ty - from.y
        val dist = hypot(dx, dy).coerceAtLeast(0.01f)
        val accuracy = 1f - (from.player.passing / 100f)
        val jitter = (rng.nextFloat() - 0.5f) * accuracy * 0.12f
        val angle = atan2(dy, dx) + jitter
        val finalSpeed = (speed * (0.85f + from.player.passing / 250f)).coerceIn(0.45f, 0.72f)
        ball.carrierId = null
        ball.prevTouchId = from.id
        ball.prevTouchHome = from.isHome
        ball.lastTouchId = from.id
        ball.lastTouchHome = from.isHome
        ball.vx = cos(angle) * finalSpeed
        ball.vy = sin(angle) * finalSpeed
        ball.height = 0.02f
        ball.vz = 0.25f
        ball.isShot = false
        from.kickCooldown = 0.38f
        from.facingAngle = angle
        if (from.isHome) homePasses++ else awayPasses++
    }

    private fun performShot(a: MatchActor, power: Float) {
        val targetY = if (a.isHome) 1.02f else -0.02f
        // Aim slightly away from enemy GK
        val oppGk = actors.firstOrNull { it.isHome != a.isHome && it.isGk }
        val aimCornerX = if (oppGk != null && oppGk.x > 0.5f) {
            GOAL_MIN_X + 0.03f + rng.nextFloat() * 0.05f
        } else {
            GOAL_MAX_X - 0.03f - rng.nextFloat() * 0.05f
        }
        val accuracySpread = (1f - a.player.shooting / 100f) * 0.18f + (if (power > 0.92f) 0.06f else 0f)
        val finalX = aimCornerX + (rng.nextFloat() - 0.5f) * accuracySpread
        val angle = atan2(targetY - a.y, finalX - a.x)
        val shotSpeed = (0.72f + power * 0.42f) * (0.82f + a.player.shooting / 260f)

        ball.carrierId = null
        ball.prevTouchId = ball.lastTouchId
        ball.prevTouchHome = ball.lastTouchHome
        ball.lastTouchId = a.id
        ball.lastTouchHome = a.isHome
        ball.vx = cos(angle) * shotSpeed
        ball.vy = sin(angle) * shotSpeed
        ball.height = 0.06f
        ball.vz = 0.38f + power * 0.32f
        ball.isShot = true
        a.kickCooldown = 0.5f
        a.facingAngle = angle
        if (a.isHome) homeShots++ else awayShots++
        commentary = "SHOT! #${a.player.number} ${a.player.name} unleashes a thunderbolt!"
    }

    private fun performSkillBurst(a: MatchActor) {
        if (a.stamina < 0.15f) return
        a.stamina = (a.stamina - 0.12f).coerceAtLeast(0.1f)
        a.vx = cos(a.facingAngle) * effectiveSpeed(a) * 2.1f
        a.vy = sin(a.facingAngle) * effectiveSpeed(a) * 2.1f
        // Stun very close opponent
        actors.filter { it.isHome != a.isHome && !it.isGk }
            .filter { hypot(it.x - a.x, it.y - a.y) < 0.09f }
            .forEach { opp ->
                if (rng.nextFloat() < (a.player.dribbling / 120f)) {
                    opp.stunnedTimer = 0.45f
                }
            }
        commentary = "Skill move by #${a.player.number} ${a.player.name}!"
    }

    private fun performTackleOrPress(a: MatchActor) {
        if (a.tackleCooldown > 0f) return
        a.tackleCooldown = 0.75f
        val angle = atan2(ball.y - a.y, ball.x - a.x)
        a.facingAngle = angle
        a.vx = cos(angle) * 0.44f
        a.vy = sin(angle) * 0.44f
        attemptTackle(a)
    }

    private fun attemptTackle(a: MatchActor) {
        val carrier = ball.carrierId?.let { id -> actors.find { it.id == id } } ?: return
        if (carrier.isHome == a.isHome) return
        val dist = hypot(carrier.x - a.x, carrier.y - a.y)
        val effectiveReach = TACKLE_RADIUS + (a.player.defending / 100f) * 0.025f
        if (dist <= effectiveReach) {
            val winProb = (0.45f + (a.player.defending - carrier.player.dribbling) / 140f).coerceIn(0.28f, 0.88f)
            if (rng.nextFloat() < winProb) {
                carrier.stunnedTimer = 0.55f
                carrier.kickCooldown = 0.55f
                claimBall(a)
                if (a.isHome) controlledHomeId = a.id else controlledAwayId = a.id
                commentary = "Clean tackle! #${a.player.number} ${a.player.name} wins possession."
            }
        }
        a.tackleCooldown = 0.85f
    }

    private fun switchToNearestDefender(isHome: Boolean) {
        val currentId = if (isHome) controlledHomeId else controlledAwayId
        val best = actors.filter { it.isHome == isHome && !it.isGk && it.id != currentId }
            .minByOrNull { hypot(it.x - ball.x, it.y - ball.y) }
            ?: return
        if (isHome) controlledHomeId = best.id else controlledAwayId = best.id
    }

    private fun registerGoal(homeScored: Boolean) {
        if (homeScored) {
            homeScore++
            netRippleTop = 1f
        } else {
            awayScore++
            netRippleBottom = 1f
        }
        lastScorerWasHome = homeScored
        val scorer = actors.find { it.id == ball.lastTouchId && it.isHome == homeScored }
            ?: actors.filter { it.isHome == homeScored && !it.isGk }.maxByOrNull { if (homeScored) it.y else -it.y }
        val assist = actors.find { it.id == ball.prevTouchId && it.isHome == homeScored && it.id != scorer?.id }
        val min = currentMatchMinute()

        val event = GoalEvent(
            minute = min,
            scorerId = scorer?.player?.id ?: "unknown",
            scorerName = scorer?.player?.name ?: "Legend",
            scorerNumber = scorer?.player?.number ?: 10,
            isHome = homeScored,
            assistName = assist?.player?.name,
        )
        goals.add(event)
        goalBanner = event
        goalCelebrationTimer = 1.9f
        ball.isShot = false
        ball.vx = 0f
        ball.vy = 0f
        commentary = "GOAL! ${min}' #${event.scorerNumber} ${event.scorerName} finds the net!"
    }

    private fun currentMatchMinute(): Int {
        val progress = (elapsedSec / matchDurationSec.toFloat()).coerceIn(0f, 1.03f)
        return (progress * 90f).toInt().coerceAtMost(90 + stoppageTime)
    }

    fun getSnapshot(): MatchSnapshot {
        val totalPoss = (homePossTicks + awayPossTicks).coerceAtLeast(1f)
        val possPct = ((homePossTicks / totalPoss) * 100f).toInt().coerceIn(10, 90)
        return MatchSnapshot(
            actors = actors.toList(),
            ball = ball.copy(),
            controlledHomeId = controlledHomeId,
            controlledAwayId = controlledAwayId,
            homeScore = homeScore,
            awayScore = awayScore,
            matchMinute = currentMatchMinute().coerceAtMost(90),
            stoppageMinute = (currentMatchMinute() - 90).coerceAtLeast(0),
            homeShots = homeShots,
            awayShots = awayShots,
            homePossessionPct = possPct,
            homePasses = homePasses,
            awayPasses = awayPasses,
            commentary = commentary,
            goalBanner = goalBanner,
            goalNetRippleTop = netRippleTop,
            goalNetRippleBottom = netRippleBottom,
            isFinished = isFinished,
            isPaused = isPaused,
            autoSimHome = autoSimHome,
            homeMentality = homeMentality,
            awayMentality = awayMentality,
            shotCharge = shotCharge,
            kickOffFlash = kickOffFlash,
            homeSubsLeft = homeSubsLeft,
            awaySubsLeft = awaySubsLeft,
            homeBench = homeBench.toList(),
            awayBench = awayBench.toList(),
            goals = goals.toList(),
            version = version,
        )
    }

    fun buildResult(cupMatchId: String? = null): MatchResult {
        val totalPoss = (homePossTicks + awayPossTicks).coerceAtLeast(1f)
        val possPct = ((homePossTicks / totalPoss) * 100f).toInt().coerceIn(10, 90)
        return MatchResult(
            mode = mode,
            difficulty = difficulty,
            homeTeamName = homeSquad.name,
            awayTeamName = awaySquad.name,
            homeScore = homeScore,
            awayScore = awayScore,
            homePossession = possPct,
            homeShots = homeShots,
            awayShots = awayShots,
            goals = goals.toList(),
            homeWon = homeScore > awayScore,
            isDraw = homeScore == awayScore,
            homeAvgRating = homeSquad.avgRating,
            cupMatchId = cupMatchId,
        )
    }
}
