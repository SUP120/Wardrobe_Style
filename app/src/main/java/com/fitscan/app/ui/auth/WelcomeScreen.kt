package com.fitscan.app.ui.auth

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitscan.app.ui.common.DotGridBackground
import com.fitscan.app.ui.theme.*

@Composable
fun WelcomeScreen(
    onSignInClick: () -> Unit,
    onSignUpClick: () -> Unit,
    onGoogleSignIn: (String) -> Unit,
    onGuestClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FitScanBackground)
    ) {
        // ── Dot grid texture ──────────────────────────────────────────────────
        DotGridBackground(modifier = Modifier.fillMaxSize())

        // ── Neon blob accents ──────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .size(360.dp)
                .offset(x = (-80).dp, y = (-40).dp)
                .clip(CircleShape)
                .background(FitScanPrimary.copy(alpha = 0.07f))
        )
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 60.dp, y = 60.dp)
                .clip(CircleShape)
                .background(FitScanTertiary.copy(alpha = 0.10f))
        )

        // ── Content ────────────────────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(72.dp))

            // App icon badge
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(FitScanPrimary),
                contentAlignment = Alignment.Center
            ) {
                Text("F", fontSize = 36.sp, fontWeight = FontWeight.Black,
                    color = FitScanOnPrimary)
            }

            Spacer(Modifier.height(32.dp))

            // Mixed-weight headline — "Style your \nworld with AI"
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = FitScanOnBackground)) {
                        append("Style your\nworld ")
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.Black, color = FitScanPrimary)) {
                        append("with AI")
                    }
                },
                fontSize = 40.sp,
                lineHeight = 46.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Scan your clothes once. Get a perfect\noutfit suggestion every morning.",
                style = MaterialTheme.typography.bodyLarge,
                color = FitScanOnSurfaceVar,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )

            Spacer(Modifier.height(48.dp))

            // ── Feature chips ─────────────────────────────────────────────────
            FeatureRow(emoji = "📸", text = "Scan clothes with camera")
            Spacer(Modifier.height(12.dp))
            FeatureRow(emoji = "✨", text = "AI picks your outfit daily")
            Spacer(Modifier.height(12.dp))
            FeatureRow(emoji = "📤", text = "Share your look instantly")

            Spacer(Modifier.weight(1f))

            // ── CTAs ──────────────────────────────────────────────────────────

            // Primary — neon green filled
            Button(
                onClick = onSignUpClick,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FitScanPrimary,
                    contentColor   = FitScanOnPrimary
                )
            ) {
                Text("Get Started — Free",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp)
            }

            Spacer(Modifier.height(12.dp))

            // Secondary — outlined
            OutlinedButton(
                onClick = onSignInClick,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = FitScanOnBackground
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.5.dp, FitScanOutline
                )
            ) {
                Text("I already have an account",
                    fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }

            Spacer(Modifier.height(14.dp))

            // Guest bypass
            TextButton(
                onClick = onGuestClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue as Guest  →",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = FitScanTertiary)
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "By continuing you agree to our Terms & Privacy Policy",
                style = MaterialTheme.typography.bodySmall,
                color = FitScanOnSurfaceVar.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun FeatureRow(emoji: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(FitScanSurfaceVariant)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Colored icon box
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(FitScanPrimary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 18.sp)
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = FitScanOnSurface,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.weight(1f))
        // Arrow tick
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(FitScanPrimary),
            contentAlignment = Alignment.Center
        ) {
            Text("→", fontSize = 12.sp, color = FitScanOnPrimary, fontWeight = FontWeight.Black)
        }
    }
}

// DotGridBackground is now in com.fitscan.app.ui.common.DotGridBackground
// kept as a private alias here for backward compat (no longer exported)
@Composable
private fun DotGridBackgroundLocal() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val spacing = 28.dp.toPx()
        val dotRadius = 1.5.dp.toPx()
        val dotColor = Color.White.copy(alpha = 0.04f)
        var x = 0f
        while (x < size.width) {
            var y = 0f
            while (y < size.height) {
                drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                y += spacing
            }
            x += spacing
        }
    }
}
