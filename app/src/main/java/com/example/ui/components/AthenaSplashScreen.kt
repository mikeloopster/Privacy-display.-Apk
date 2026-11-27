package com.example.ui.components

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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.GlacierBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SlateBlue
import com.example.ui.theme.SnowBackground
import kotlinx.coroutines.delay

@Composable
fun AthenaSplashScreen(
    onFinished: () -> Unit
) {
    val contentAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.86f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_radius"
    )

    LaunchedEffect(Unit) {
        contentAlpha.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
        logoScale.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
        delay(1750L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PureWhite,
                        SnowBackground,
                        IceContainer.copy(alpha = 0.72f)
                    )
                )
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
            .systemBarsPadding()
            .padding(24.dp)
            .testTag("athena_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Architectural light-blue orbital rings behind the S26 emblem
        Canvas(
            modifier = Modifier
                .size(280.dp)
                .alpha(contentAlpha.value)
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = LuminousCyan.copy(alpha = 0.14f),
                radius = size.minDimension * 0.44f * pulseRadius,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
            drawCircle(
                color = SkyPrimary.copy(alpha = 0.12f),
                radius = size.minDimension * 0.34f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(contentAlpha.value)
        ) {
            Surface(
                modifier = Modifier
                    .size(124.dp)
                    .scale(logoScale.value),
                shape = RoundedCornerShape(32.dp),
                color = PureWhite,
                shadowElevation = 12.dp,
                tonalElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(1.5.dp, GlacierBorder, RoundedCornerShape(32.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_s26_icon_fg),
                        contentDescription = "Galaxy S26 Privacy Display Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(24.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Privacy Display",
                style = MaterialTheme.typography.displaySmall,
                color = DeepNavy,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "S26 Tilt-Activated Optical Shield",
                style = MaterialTheme.typography.bodyMedium,
                color = SlateBlue,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Prominent startup credit requested by user
            Surface(
                shape = CircleShape,
                color = PureWhite,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .border(1.dp, GlacierBorder, CircleShape)
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Production of Athena by Evanson Marechu",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.2.sp
                        ),
                        color = SkyPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("athena_startup_credit")
                    )
                }
            }
        }

        Text(
            text = "Tap anywhere to continue",
            style = MaterialTheme.typography.labelMedium,
            color = SlateBlue.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .alpha(contentAlpha.value)
        )
    }
}
