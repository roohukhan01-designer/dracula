package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FootballPlayer
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.CardIconBorder
import com.example.ui.theme.CardIconBottom
import com.example.ui.theme.CardIconTop
import com.example.ui.theme.CardLegendBorder
import com.example.ui.theme.CardLegendBottom
import com.example.ui.theme.CardLegendTop
import com.example.ui.theme.CardStarBorder
import com.example.ui.theme.CardStarBottom
import com.example.ui.theme.CardStarTop
import com.example.ui.theme.CardWorldBorder
import com.example.ui.theme.CardWorldBottom
import com.example.ui.theme.CardWorldTop
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun playerTierColors(rating: Int): Triple<Color, Color, Color> = when {
    rating >= 96 -> Triple(CardIconTop, CardIconBottom, CardIconBorder)
    rating >= 93 -> Triple(CardLegendTop, CardLegendBottom, CardLegendBorder)
    rating >= 90 -> Triple(CardWorldTop, CardWorldBottom, CardWorldBorder)
    else -> Triple(CardStarTop, CardStarBottom, CardStarBorder)
}

@Composable
fun LegendPlayerCard(
    player: FootballPlayer,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    badgeLabel: String? = null,
    compact: Boolean = false,
) {
    val (top, bottom, border) = playerTierColors(player.rating)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("player_card_${player.id}"),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (isHighlighted) 2.dp else 1.2.dp,
            color = if (isHighlighted) EmeraldPrimary else border.copy(alpha = 0.72f),
        ),
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(top, bottom),
                        start = Offset(0f, 0f),
                        end = Offset(400f, 400f),
                    )
                )
                .padding(if (compact) 11.dp else 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = "${player.rating}",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 32.sp else 38.sp,
                            lineHeight = if (compact) 30.sp else 36.sp,
                            color = TextPrimary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .padding(top = 4.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.35f))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "#${player.number}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = player.position.code,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = player.flag,
                            fontSize = if (compact) 14.sp else 16.sp,
                        )
                    }
                }

                Text(
                    text = player.name,
                    style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${player.countryCode} · b. ${player.birthYear}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary.copy(alpha = 0.78f),
                            maxLines = 1,
                        )
                    }
                    if (badgeLabel != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(EmeraldPrimary)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (!compact) {
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MiniStat("PAC", player.pace)
                        MiniStat("SHO", player.shooting)
                        MiniStat("PAS", player.passing)
                        MiniStat("DRI", player.dribbling)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStat(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "$value",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = TextPrimary,
        )
        Text(
            text = label,
            fontSize = 9.sp,
            color = TextPrimary.copy(alpha = 0.65f),
            letterSpacing = 0.5.sp,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerDetailSheet(
    player: FootballPlayer,
    careerGoals: Int,
    careerMatches: Int,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val (top, bottom, border) = playerTierColors(player.rating)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ArenaSurface,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Hero card header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(top, bottom)))
                    .padding(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${player.rating}",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 54.sp,
                                lineHeight = 50.sp,
                                color = TextPrimary,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.35f),
                                ) {
                                    Text(
                                        text = "${player.position.code} · #${player.number}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "${player.flag} ${player.country}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary.copy(alpha = 0.9f),
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = player.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = "${player.trait} · Born ${player.birthYear} · ${player.foot.label} foot",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary.copy(alpha = 0.78f),
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextPrimary)
                    }
                }
            }

            // Your career stats strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CareerMiniBox("YOUR GOALS", "$careerGoals", EmeraldPrimary, Modifier.weight(1f))
                CareerMiniBox("APPEARANCES", "$careerMatches", TextPrimary, Modifier.weight(1f))
                CareerMiniBox("ERA", player.era.uppercase(), GoldAccent, Modifier.weight(1f))
            }

            // Radar + Stat Bars
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ArenaSurfaceElevated)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AttributeRadarChart(
                    values = listOf(
                        player.pace,
                        player.shooting,
                        player.passing,
                        player.dribbling,
                        player.defending,
                        player.physical,
                    ),
                    accentColor = border.copy(alpha = 1f),
                    modifier = Modifier.size(120.dp),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    StatBarRow("PAC", player.pace, EmeraldPrimary)
                    StatBarRow("SHO", player.shooting, Color(0xFFF5A623))
                    StatBarRow("PAS", player.passing, Color(0xFF3B9EFF))
                    StatBarRow("DRI", player.dribbling, Color(0xFFA855F7))
                    StatBarRow("DEF", player.defending, Color(0xFF2BC48A))
                    StatBarRow("PHY", player.physical, Color(0xFFEF4E4E))
                }
            }

            // Jersey badge preview row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ArenaSurfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(top),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${player.number}",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Color.White,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Authentic Kit #${player.number}",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Displayed live on the 2D pitch during matches",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.SportsSoccer,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                )
            }
        }
    }
}

@Composable
private fun CareerMiniBox(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ArenaSurfaceElevated,
        border = BorderStroke(1.dp, ArenaBorder),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = value,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = valueColor,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun StatBarRow(label: String, value: Int, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            modifier = Modifier.width(30.dp),
        )
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = Color(0xFF202A2E),
        )
        Text(
            text = "$value",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = TextPrimary,
            modifier = Modifier
                .width(28.dp)
                .padding(start = 6.dp),
        )
    }
}

@Composable
private fun AttributeRadarChart(
    values: List<Int>,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.44f
        val count = values.size

        // Grid rings
        listOf(0.35f, 0.68f, 1f).forEach { scale ->
            val path = Path()
            for (i in 0 until count) {
                val angle = (-PI / 2.0) + (2.0 * PI * i / count)
                val x = center.x + (cos(angle) * radius * scale).toFloat()
                val y = center.y + (sin(angle) * radius * scale).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = Color.White.copy(alpha = 0.14f), style = Stroke(width = 1.5f))
        }

        // Axes
        for (i in 0 until count) {
            val angle = (-PI / 2.0) + (2.0 * PI * i / count)
            drawLine(
                color = Color.White.copy(alpha = 0.1f),
                start = center,
                end = Offset(
                    center.x + (cos(angle) * radius).toFloat(),
                    center.y + (sin(angle) * radius).toFloat(),
                ),
                strokeWidth = 1f,
            )
        }

        // Data polygon
        val dataPath = Path()
        values.forEachIndexed { i, v ->
            val angle = (-PI / 2.0) + (2.0 * PI * i / count)
            val norm = (v / 100f).coerceIn(0.2f, 1f)
            val x = center.x + (cos(angle) * radius * norm).toFloat()
            val y = center.y + (sin(angle) * radius * norm).toFloat()
            if (i == 0) dataPath.moveTo(x, y) else dataPath.lineTo(x, y)
        }
        dataPath.close()
        drawPath(dataPath, color = EmeraldPrimary.copy(alpha = 0.34f))
        drawPath(dataPath, color = accentColor.copy(alpha = 0.95f), style = Stroke(width = 3f))
    }
}
