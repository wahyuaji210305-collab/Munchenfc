package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepBlack

private const val WELCOME_IMAGE_ASPECT_RATIO = 1440f / 1600f

private val GoldHighlight = Color(0xFFFFF2B2)
private val GoldBright = Color(0xFFF3CF6B)
private val GoldRich = Color(0xFFDDA236)
private val GoldDeep = Color(0xFFB87C1D)
private val GoldBorderGlow = Color(0xFFFFF5CC)
private val ButtonInkDark = Color(0xFF1A1308)
private val AmbientNightTop = Color(0xFF0A061A)
private val AmbientNightBottom = Color(0xFF05040E)

@Composable
fun WelcomeScreen(
    onStartClick: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to AmbientNightTop,
                    0.5f to DeepBlack,
                    1f to AmbientNightBottom
                )
            )
            .testTag("welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Soft ambient full-bleed backdrop matching the original artwork so tall phones have no harsh bars.
        Image(
            painter = painterResource(id = R.drawable.bg_welcome_midnight_gold),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.32f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to AmbientNightTop.copy(alpha = 0.72f),
                        0.28f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1f to AmbientNightBottom.copy(alpha = 0.85f)
                    )
                )
        )

        // Responsive container locked to the exact original 1440x1600 aspect ratio so
        // the anime character, sakura, text, Fuji, torii, moon, and ornaments are never cropped.
        val containerAspect = if (maxHeight > 0.dp) maxWidth / maxHeight else WELCOME_IMAGE_ASPECT_RATIO
        val frameModifier = if (containerAspect > WELCOME_IMAGE_ASPECT_RATIO) {
            Modifier
                .fillMaxHeight()
                .aspectRatio(WELCOME_IMAGE_ASPECT_RATIO)
        } else {
            Modifier
                .fillMaxWidth()
                .aspectRatio(WELCOME_IMAGE_ASPECT_RATIO)
        }

        BoxWithConstraints(
            modifier = frameModifier
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_welcome_midnight_gold),
                contentDescription = stringResource(id = R.string.welcome_background_desc),
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )

            // Gentle outer top/bottom feather so the artwork blends seamlessly into the full-screen canvas.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(maxHeight * 0.045f)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            0f to AmbientNightTop.copy(alpha = 0.55f),
                            1f to Color.Transparent
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(maxHeight * 0.045f)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Transparent,
                            1f to AmbientNightBottom.copy(alpha = 0.6f)
                        )
                    )
            )

            // Single clickable "MULAI BELAJAR" gold gradient pill positioned directly over the original CTA area.
            val buttonWidth = (maxWidth * 0.58f).coerceAtLeast(220.dp)
            val buttonHeight = (maxHeight * 0.098f).coerceAtLeast(50.dp)
            val buttonTop = (maxHeight * 0.771f) - (buttonHeight / 2f)
            val labelFontSize = ((buttonHeight.value * 0.34f).coerceIn(14f, 20f)).sp

            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.96f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "start_button_scale"
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = buttonTop)
                    .scale(scale)
                    .width(buttonWidth)
                    .height(buttonHeight)
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = ChampagneGold,
                        spotColor = GoldBright
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            0f to GoldHighlight,
                            0.24f to GoldBright,
                            0.68f to GoldRich,
                            1f to GoldDeep
                        )
                    )
                    .border(
                        width = 1.8.dp,
                        brush = Brush.verticalGradient(
                            0f to GoldBorderGlow,
                            0.5f to GoldBright,
                            1f to GoldDeep
                        ),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = ButtonInkDark.copy(alpha = 0.22f)),
                        role = Role.Button,
                        onClick = onStartClick
                    )
                    .semantics { contentDescription = "Mulai belajar sekarang" }
                    .testTag("welcome_start_button"),
                contentAlignment = Alignment.Center
            ) {
                // Soft glossy upper highlight matching the reference gold pill sheen.
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.88f)
                        .fillMaxHeight(0.36f)
                        .align(Alignment.TopCenter)
                        .padding(top = 3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.White.copy(alpha = 0.42f),
                                1f to Color.Transparent
                            )
                        )
                )

                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = stringResource(id = R.string.welcome_cta_start),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = labelFontSize,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        ),
                        color = ButtonInkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size((buttonHeight * 0.48f).coerceIn(22.dp, 28.dp))
                            .clip(CircleShape)
                            .border(1.4.dp, ButtonInkDark.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = ButtonInkDark,
                            modifier = Modifier.size((buttonHeight * 0.30f).coerceIn(14.dp, 18.dp))
                        )
                    }
                }
            }
        }
    }
}
