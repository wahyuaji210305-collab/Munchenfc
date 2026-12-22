package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.GoldPillBadge
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MutedGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var started by remember { mutableStateOf(false) }
    var exited by remember { mutableStateOf(false) }
    val latestOnFinished by rememberUpdatedState(onFinished)

    val exitOnce = {
        if (!exited) {
            exited = true
            latestOnFinished()
        }
    }

    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.9f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "splash_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (started) 1f else 0.45f,
        animationSpec = tween(380, easing = FastOutSlowInEasing),
        label = "splash_alpha"
    )

    // Exit strictly on a short timer independent of animation completion so the app can never hang on the logo.
    LaunchedEffect(Unit) {
        started = true
        delay(650L)
        exitOnce()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to DeepBlack,
                    0.5f to MidnightNavy,
                    1f to DeepBlack
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { exitOnce() }
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 32.dp)
                .scale(scale)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(108.dp)
                    .clip(CircleShape)
                    .border(2.dp, GoldBorder, CircleShape)
                    .background(DeepBlack.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.nihonverse_icon_clean),
                    contentDescription = "Logo 日本語 MASTER",
                    modifier = Modifier.size(82.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(Modifier.height(22.dp))
            GoldPillBadge(text = "MIDNIGHT GOLD EDITION")
            Spacer(Modifier.height(14.dp))
            Text(
                text = "日本語 MASTER",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 32.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = SoftGold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Learn Japanese. Master the Language.\nBuild Your Future in Japan.",
                style = MaterialTheme.typography.bodyMedium,
                color = OffWhite.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            LinearProgressIndicator(
                modifier = Modifier
                    .width(160.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = ChampagneGold,
                trackColor = HairlineBorder
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Menyiapkan ruang belajar • Ketuk untuk masuk",
                style = MaterialTheme.typography.labelSmall,
                color = MutedGray
            )
        }
    }
}
