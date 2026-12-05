package io.klob.imperium.ui.theme

import android.animation.ValueAnimator
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext

private val RainbowStops = listOf(
    Color(0xFFFF8CC8),
    Color(0xFFFFBC78),
    Color(0xFFFFE783),
    Color(0xFFA0F793),
    Color(0xFF6EECD8),
    Color(0xFF8DB9FF),
    Color(0xFFC99CFF),
)

private const val RAINBOW_CYCLE_MS = 24_000

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    var reduced by remember(context) { mutableStateOf(isReducedMotionEnabled(context)) }

    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduced = isReducedMotionEnabled(context)
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        val registered = runCatching {
            context.contentResolver.registerContentObserver(uri, false, observer)
            true
        }.getOrDefault(false)

        onDispose {
            if (registered) {
                runCatching { context.contentResolver.unregisterContentObserver(observer) }
            }
        }
    }

    return reduced
}

private fun isReducedMotionEnabled(context: Context): Boolean {
    val scale = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }.getOrDefault(1f)
    return scale <= 0f || !ValueAnimator.areAnimatorsEnabled()
}

@Composable
fun Modifier.klobSurfaceBackground(
    klob: KlobColors,
): Modifier {
    if (!klob.isRainbow) {
        return this.drawBehind { drawRect(klob.surface) }
    }

    val reducedMotion = rememberReducedMotion()
    val phaseState = if (reducedMotion) {
        null
    } else {
        rememberInfiniteTransition(label = "klobRainbow").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = RAINBOW_CYCLE_MS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "klobRainbowPhase",
        )
    }

    return this.drawBehind {
        val phase = phaseState?.value ?: 0f
        val colors = shiftedRainbowColors(phase)
        drawRect(
            brush = Brush.linearGradient(
                colors = colors,
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
        )
    }
}

internal fun shiftedRainbowColors(phase: Float): List<Color> {
    val n = RainbowStops.size
    val normalized = ((phase % 1f) + 1f) % 1f
    val shift = normalized * n
    return List(n) { i ->
        val pos = (i + shift) % n
        val idx = pos.toInt()
        val next = (idx + 1) % n
        val frac = pos - idx
        lerp(RainbowStops[idx], RainbowStops[next], frac)
    }
}
