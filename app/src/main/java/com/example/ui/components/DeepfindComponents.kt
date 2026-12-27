package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.Department
import com.example.ui.AiRunState
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.DeptAi
import com.example.ui.theme.DeptEng
import com.example.ui.theme.DeptExam
import com.example.ui.theme.DeptExec
import com.example.ui.theme.DeptMath
import com.example.ui.theme.DeptProd
import com.example.ui.theme.DeptResearch
import com.example.ui.theme.DeptSec
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.PrecisionBlue

fun Department.accentColor(): Color = when (this) {
    Department.LEADERSHIP -> DeptExec
    Department.RESEARCH -> DeptResearch
    Department.MATHEMATICS -> DeptMath
    Department.CODING -> DeptEng
    Department.EDUCATION -> DeptExam
    Department.ANALYTICS -> DeptAi
    Department.CREATIVE -> DeptProd
    Department.SECURITY -> DeptSec
    Department.COMPANION -> PrecisionBlue
}

@Composable
fun DeepfindCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable ColumnScope.() -> Unit
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            border = null,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                content = content
            )
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = containerColor,
            border = null,
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                content = content
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50.dp),
        color = color.copy(alpha = 0.14f),
        border = null
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DetailBlock(title: String, text: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@DrawableRes
fun agentBodyRes(number: Int): Int? = when (number) {
    1 -> R.drawable.agent_01_ceo_body
    2 -> R.drawable.agent_02_research_body
    3 -> R.drawable.agent_03_math_body
    4 -> R.drawable.agent_04_coding_body
    5 -> R.drawable.agent_05_exam_body
    6 -> R.drawable.agent_06_analyst_body
    7 -> R.drawable.agent_07_creative_body
    8 -> R.drawable.agent_08_security_body
    9 -> R.drawable.agent_09_assistant_body
    else -> null
}

@DrawableRes
fun agentEyesRes(number: Int): Int? = when (number) {
    1 -> R.drawable.agent_01_ceo_eyes
    2 -> R.drawable.agent_02_research_eyes
    3 -> R.drawable.agent_03_math_eyes
    4 -> R.drawable.agent_04_coding_eyes
    5 -> R.drawable.agent_05_exam_eyes
    6 -> R.drawable.agent_06_analyst_eyes
    7 -> R.drawable.agent_07_creative_eyes
    8 -> R.drawable.agent_08_security_eyes
    9 -> R.drawable.agent_09_assistant_eyes
    else -> null
}

@Composable
fun AgentAvatar(
    number: Int,
    color: Color,
    modifier: Modifier = Modifier,
    sizeDp: Int = 40,
    animateEyes: Boolean = true
) {
    val bodyRes = agentBodyRes(number)
    val eyesRes = agentEyesRes(number)

    val eyeRangePx = sizeDp * 0.085f
    val transition = rememberInfiniteTransition(label = "agent_eyes_$number")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200 + (number % 4) * 550, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "eyePhase_$number"
    )

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(if (number == 1) Color(0xFFE2E8F0) else color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        if (bodyRes != null && eyesRes != null) {
            val pad = (sizeDp * 0.14f).dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(pad),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = bodyRes),
                    contentDescription = "Agent #$number avatar",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                Image(
                    painter = painterResource(id = eyesRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            // Read the animation here so only this layer updates each frame
                            if (animateEyes) {
                                val p = phase.value
                                translationX = sin(p + number * 1.3f) * eyeRangePx * density
                                translationY = cos(p * 0.5f + number * 0.9f) * eyeRangePx * 0.55f * density
                                val blinkAt = (p / (2f * PI.toFloat()) + number * 0.13f) % 1f
                                scaleY = if (blinkAt in 0.93f..0.97f) 0.12f else 1f
                            }
                        }
                )
            }
        } else {
            Text(
                text = number.toString().padStart(2, '0'),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
        }
    }
}

@Composable
fun AiRunBanner(
    state: AiRunState,
    modifier: Modifier = Modifier
) {
    when (state) {
        AiRunState.Idle -> Unit
        is AiRunState.Running -> {
            DeepfindCard(
                modifier = modifier,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = state.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (state.partialText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = state.partialText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        is AiRunState.Success -> {
            DeepfindCard(
                modifier = modifier,
                containerColor = EmeraldAccent.copy(alpha = 0.08f),
                borderColor = EmeraldAccent.copy(alpha = 0.35f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.titleSmall,
                        color = EmeraldAccent
                    )
                }
                if (state.output.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = state.output,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        is AiRunState.Error -> {
            DeepfindCard(
                modifier = modifier,
                containerColor = MaterialTheme.colorScheme.surface,
                borderColor = CrimsonAccent.copy(alpha = 0.32f)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CrimsonAccent.copy(alpha = 0.12f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = CrimsonAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            state.code?.let { refCode ->
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CrimsonAccent.copy(alpha = 0.10f)
                                ) {
                                    Text(
                                        text = refCode,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonAccent,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.guidance?.takeIf { it.isNotBlank() }?.let { tip ->
                            Text(
                                text = tip,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    title: String,
    tip: String,
    icon: ImageVector = Icons.Rounded.Inbox,
    modifier: Modifier = Modifier
) {
    DeepfindCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = tip,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
