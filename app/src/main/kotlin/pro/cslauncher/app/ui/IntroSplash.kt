package pro.cslauncher.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pro.cslauncher.app.R
import pro.cslauncher.app.ui.theme.pressable

/** Animated opening: A logo, "Artic Launcher" and "Pro". The timeline steps every 16 ms (about 60 FPS). */
private const val FRAME_MS = 16L
private const val TOTAL_MS = 3500f

@Composable
fun IntroSplash(reduceMotion: Boolean, onReveal: (Float) -> Unit, onFinished: () -> Unit) {
    var progress by remember { mutableFloatStateOf(0f) }
    var ended by remember { mutableStateOf(false) }
    val reveal by rememberUpdatedState(onReveal)
    val finish by rememberUpdatedState(onFinished)
    fun complete() { ended = true }

    LaunchedEffect(ended) { if (ended) { reveal(1f); finish() } }

    LaunchedEffect(Unit) {
        if (reduceMotion) { progress = 1f; complete(); return@LaunchedEffect }
        val start = System.nanoTime()
        while (progress < 1f && !ended) {
            val elapsed = (System.nanoTime() - start) / 1_000_000f
            progress = (elapsed / TOTAL_MS).coerceAtMost(1f)
            reveal(progress)
            delay(FRAME_MS)
        }
        complete()
    }

    // Phases: logo 0 to 0.35, text 0.3 to 0.6, fade out 0.9 to 1.
    val logoIn = (progress / 0.35f).coerceIn(0f, 1f)
    val textIn = ((progress - 0.3f) / 0.3f).coerceIn(0f, 1f)
    val out = ((progress - 0.9f) / 0.1f).coerceIn(0f, 1f)
    val fade = 1f - out

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(
            Modifier.align(Alignment.Center).graphicsLayer { alpha = fade },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.cs_logo),
                contentDescription = "Artic Launcher logo",
                modifier = Modifier.size(140.dp).graphicsLayer {
                    val s = 0.8f + 0.2f * logoIn
                    scaleX = s
                    scaleY = s
                    alpha = logoIn
                }
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "Artic Launcher",
                color = Color.White.copy(alpha = textIn),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { translationY = (1f - textIn) * 12f }
            )
            Text(
                "Pro",
                color = Color.White.copy(alpha = 0.7f * textIn),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { translationY = (1f - textIn) * 12f }
            )
        }
        Text(
            "Skip intro",
            color = Color.White,
            modifier = Modifier.align(Alignment.BottomEnd)
                .padding(20.dp).pressable { complete() }.padding(12.dp)
        )
    }
}
