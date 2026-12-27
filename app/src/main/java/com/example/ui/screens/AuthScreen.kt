package com.example.ui.screens

import android.util.Log
import androidx.compose.animation.AnimatedContent
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.auth
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.GuestSignInErrorFormatter
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.ui.theme.EmeraldAccent
import com.example.domain.AgentCatalog
import com.example.ui.components.AgentAvatar
import com.example.ui.components.accentColor
import com.example.ui.theme.CrimsonAccent
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AuthScreen(onAuthSuccess: () -> Unit) {
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    val allAgents = AgentCatalog.allAgents
    var spotlightIndex by remember { mutableIntStateOf(0) }
    var manualTapTick by remember { mutableIntStateOf(0) }
    val highlightedAgent = allAgents[spotlightIndex % allAgents.size]

    // Auto-show each agent's work style in sequence (briefly pauses after a manual tap)
    LaunchedEffect(manualTapTick) {
        if (manualTapTick > 0) delay(5_500L)
        while (true) {
            delay(2_800L)
            spotlightIndex = (spotlightIndex + 1) % allAgents.size
        }
    }

    val transition = rememberInfiniteTransition(label = "deepfind_auth_orbit")

    // Continuous 360-degree orbital rotation
    val orbitAngle = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 24_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )

    // Gentle secondary wave for organic floating bob around the ring
    val floatPhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5_200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "floatPhase"
    )

    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 460.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Interactive Orbiting 9-Agent Constellation with live neural connections from QORIX
                Box(
                    modifier = Modifier.size(286.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val density = LocalDensity.current.density
                    val baseRadiusDp = 114f
                    val baseRadiusPx = baseRadiusDp * density
                    val bobPx = 6f * density
                    val agents = AgentCatalog.allAgents

                    // Clean borderless QORIX hub (zero wave rings or connecting lines)
                    // 9 Agent Mascots moving smoothly around the QORIX logo
                    agents.forEachIndexed { idx, agent ->
                        val baseAngle = (2.0 * PI * idx / agents.size).toFloat()
                        val isSelected = highlightedAgent.id == agent.id
                        val popScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.24f else 1f,
                            animationSpec = tween(220),
                            label = "agentScale_${agent.id}"
                        )
                        val accent = agent.department.accentColor()

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = null,
                            shadowElevation = if (isSelected) 4.dp else 0.dp,
                            modifier = Modifier
                                .offset {
                                    val angle = orbitAngle.value + baseAngle
                                    val r = baseRadiusPx + sin(floatPhase.value + idx * 0.9f) * bobPx
                                    IntOffset((cos(angle) * r).roundToInt(), (sin(angle) * r).roundToInt())
                                }
                                .scale(popScale)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    spotlightIndex = idx
                                    manualTapTick++
                                }
                        ) {
                            AgentAvatar(
                                number = agent.number,
                                color = accent,
                                sizeDp = 42,
                                modifier = Modifier.padding(2.dp)
                            )
                        }
                    }

                    // Center QORIX logo, drawn on its own with no background
                    Image(
                        painter = painterResource(id = R.drawable.deepfind_icon_fg),
                        contentDescription = "QORIX",
                        modifier = Modifier
                            .size(88.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                spotlightIndex = (spotlightIndex + 1) % allAgents.size
                                manualTapTick++
                            }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Auto-cycling work-style pill with active agent's animated mascot logo
                AnimatedContent(
                    targetState = highlightedAgent,
                    label = "highlightedAgentCaption"
                ) { agent ->
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(start = 6.dp, end = 14.dp, top = 5.dp, bottom = 5.dp)
                        ) {
                            AgentAvatar(
                                number = agent.number,
                                color = agent.department.accentColor(),
                                sizeDp = 24
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${agent.name} — ${agent.workStyle.ifBlank { agent.department.displayName }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "QORIX BETA",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Your personal AI companion and 9-specialist workspace — remembering your context, thinking alongside you, and working quietly in the background.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                errorMessage?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = CrimsonAccent, textAlign = TextAlign.Center)
                }

                // No sign-in form: one tap opens the app with a hidden guest account
                Button(
                    enabled = !busy,
                    onClick = {
                        busy = true
                        errorMessage = null
                        Firebase.auth.signInAnonymously()
                            .addOnSuccessListener { onAuthSuccess() }
                            .addOnFailureListener { exception ->
                                Log.e("Auth", "Guest sign-in failed", exception)
                                busy = false
                                val authException = exception as? FirebaseAuthException
                                errorMessage = GuestSignInErrorFormatter.format(
                                    errorCode = authException?.errorCode,
                                    message = exception.message
                                )
                            }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (busy) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Text("Get Started")
                }

                Text(
                    text = "Made by Athokpam Labs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
