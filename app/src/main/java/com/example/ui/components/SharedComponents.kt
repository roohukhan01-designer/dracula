package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Difficulty
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaGlowTop
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DiffBeginner
import com.example.ui.theme.DiffLegendary
import com.example.ui.theme.DiffNormal
import com.example.ui.theme.DiffProfessional
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

fun Difficulty.accentColor(): Color = when (this) {
    Difficulty.BEGINNER -> DiffBeginner
    Difficulty.NORMAL -> DiffNormal
    Difficulty.PROFESSIONAL -> DiffProfessional
    Difficulty.LEGENDARY -> DiffLegendary
}

@Composable
fun ArenaBackgroundContainer(
    modifier: Modifier = Modifier,
    glowIntensity: Float = 0.72f,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArenaBackground)
            .drawBehind {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ArenaGlowTop.copy(alpha = glowIntensity),
                            Color(0xFF0A1B14).copy(alpha = glowIntensity * 0.45f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.04f),
                        radius = size.maxDimension * 0.58f,
                    )
                )
            }
    ) {
        content()
    }
}

@Composable
fun RoohuEmblem(
    size: Dp = 96.dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        // Outer ambient glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                EmeraldPrimary.copy(alpha = 0.36f),
                                EmeraldPrimary.copy(alpha = 0.10f),
                                Color.Transparent,
                            ),
                            radius = this.size.minDimension * 0.56f,
                        )
                    )
                }
        )
        // Ring crest
        Box(
            modifier = Modifier
                .size(size * 0.76f)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0C2A1C), Color(0xFF07120D))
                    )
                )
                .border(
                    width = 2.5.dp,
                    color = EmeraldPrimary,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "R",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.42f).sp,
                color = EmeraldPrimary,
            )
        }
    }
}

@Composable
fun DifficultyGrid(
    onSelect: (Difficulty) -> Unit,
    testTagPrefix: String = "diff",
    selected: Difficulty? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DifficultyPillButton(
                difficulty = Difficulty.BEGINNER,
                isSelected = selected == Difficulty.BEGINNER,
                onClick = { onSelect(Difficulty.BEGINNER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_beginner"),
            )
            DifficultyPillButton(
                difficulty = Difficulty.NORMAL,
                isSelected = selected == Difficulty.NORMAL,
                onClick = { onSelect(Difficulty.NORMAL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_normal"),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DifficultyPillButton(
                difficulty = Difficulty.PROFESSIONAL,
                isSelected = selected == Difficulty.PROFESSIONAL,
                onClick = { onSelect(Difficulty.PROFESSIONAL) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_professional"),
            )
            DifficultyPillButton(
                difficulty = Difficulty.LEGENDARY,
                isSelected = selected == Difficulty.LEGENDARY,
                onClick = { onSelect(Difficulty.LEGENDARY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_legendary"),
            )
        }
    }
}

@Composable
fun DifficultyPillButton(
    difficulty: Difficulty,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
) {
    val accent = difficulty.accentColor()
    Surface(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) accent.copy(alpha = 0.16f) else ArenaSurfaceElevated,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent else ArenaBorder,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(50.dp)
                    .background(accent)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = difficulty.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) accent else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ArenaSectionCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ArenaBorder,
    backgroundColor: Color = ArenaSurface,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Box(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}

@Composable
fun ScreenTitleHeader(
    title: String,
    subtitle: String,
    subtitleColor: Color = TextMuted,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary,
                letterSpacing = 0.8.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = subtitleColor,
                letterSpacing = 1.6.sp,
            )
        }
        if (trailing != null) {
            trailing()
        }
    }
}
