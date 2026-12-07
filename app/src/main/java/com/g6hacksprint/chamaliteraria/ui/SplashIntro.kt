package com.g6hacksprint.chamaliteraria.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.g6hacksprint.chamaliteraria.R
import com.g6hacksprint.chamaliteraria.ui.theme.FlameAmber
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

private const val LOADING_MILLIS = 400L
private const val SPLASH_MILLIS = 2000L

// Mesmo tamanho do logo na splash do sistema, para a passagem não "pular".
private val LogoWidth = 149.4.dp
private val LogoHeight = LogoWidth * (690f / 1134f)

// Anel de carregamento com as medidas do ic_splash_animated.
private val SpinnerDiameter = 184.dp
private val SpinnerStroke = 5.3.dp

// Base da chama dentro do viewport do logo (fração da largura e da altura).
private val FlameBase = TransformOrigin(0.491f, 0.642f)

/** Faísca: posição inicial (fração do logo), deriva lateral, subida e tamanho em dp. */
private class Spark(val x: Float, val y: Float, val drift: Float, val rise: Float, val size: Float)

private val Sparks = listOf(
    Spark(0.47f, 0.22f, -14f, 58f, 3f),
    Spark(0.54f, 0.34f, 18f, 66f, 2.5f),
    Spark(0.43f, 0.40f, -22f, 52f, 2f),
    Spark(0.51f, 0.14f, 8f, 48f, 4f),
    Spark(0.57f, 0.44f, 24f, 60f, 2f),
    Spark(0.45f, 0.30f, -8f, 72f, 3f),
    Spark(0.50f, 0.26f, 12f, 54f, 2.5f)
)

/** Abertura animada: anel de carregamento e, em seguida, a chama acende com faíscas e o nome do app. */
@Composable
fun SplashIntro(onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    // Começa em zero: enquanto carrega, a tela é igual à splash do sistema.
    val ignition = remember { Animatable(0f) }
    val title = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(LOADING_MILLIS)
        ignition.animateTo(1f, tween(400))
    }
    LaunchedEffect(Unit) {
        delay(LOADING_MILLIS + 250)
        title.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        delay(SPLASH_MILLIS)
        currentOnFinished()
    }

    val transition = rememberInfiniteTransition(label = "splash")
    // Um ciclo completo (ida e volta) dura cerca de 900 ms.
    val flicker by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "flicker"
    )
    val sway by transition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(630, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway"
    )
    val glow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )
    val sparkPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "sparks"
    )

    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "spin"
    )

    val primary = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            // Impede que toques atravessem para a tela que está por baixo.
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) awaitPointerEvent().changes.forEach { it.consume() }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // O anel some quando a chama acende.
        Canvas(Modifier.size(SpinnerDiameter)) {
            drawArc(
                color = FlameAmber,
                startAngle = spin - 90f,
                sweepAngle = 90f,
                useCenter = false,
                style = Stroke(width = SpinnerStroke.toPx(), cap = StrokeCap.Round),
                alpha = 1f - ignition.value
            )
        }

        Box(Modifier.size(LogoWidth, LogoHeight)) {
            Canvas(Modifier.fillMaxSize()) {
                val center = Offset(size.width * FlameBase.pivotFractionX, size.height * 0.36f)
                val radius = (62f + 12f * glow).dp.toPx()
                val alpha = (0.22f + 0.13f * glow) * ignition.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(FlameAmber.copy(alpha = alpha), FlameAmber.copy(alpha = 0f)),
                        center = center,
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }

            Image(
                painter = painterResource(R.drawable.ic_logo_book),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = 1f - 0.15f * flicker * (1f - ignition.value) },
                colorFilter = ColorFilter.tint(primary)
            )

            val flameColor: Color = lerp(primary, FlameAmber, 0.55f * flicker)
            Image(
                painter = painterResource(R.drawable.ic_logo_flame),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        transformOrigin = FlameBase
                        scaleY = 0.96f + 0.09f * flicker
                        scaleX = 1f - 0.02f * flicker
                        // A inclinação só entra quando a chama acende.
                        rotationZ = 1.5f * sway * ignition.value
                    },
                colorFilter = ColorFilter.tint(flameColor)
            )

            Canvas(Modifier.fillMaxSize()) {
                Sparks.forEachIndexed { index, spark ->
                    val progress = (sparkPhase + index.toFloat() / Sparks.size) % 1f
                    val fade = sin(progress * PI).toFloat()
                    drawCircle(
                        color = FlameAmber.copy(alpha = fade * ignition.value),
                        radius = spark.size.dp.toPx() / 2f * (1f - 0.35f * progress),
                        center = Offset(
                            x = size.width * spark.x + spark.drift.dp.toPx() * progress,
                            y = size.height * spark.y - spark.rise.dp.toPx() * progress
                        )
                    )
                }
            }
        }

        Text(
            text = "Chama Literária",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .offset(y = LogoHeight / 2 + 36.dp)
                .graphicsLayer {
                    alpha = title.value
                    translationY = 12.dp.toPx() * (1f - title.value)
                }
        )
    }
}
