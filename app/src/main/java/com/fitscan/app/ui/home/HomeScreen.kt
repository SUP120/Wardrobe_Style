package com.fitscan.app.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitscan.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    onScanClick: () -> Unit,
    onClosetClick: () -> Unit,
    onProfileClick: () -> Unit,
    onOccasionClick: () -> Unit = {}
) {
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }
    val dateStr = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
    }

    Scaffold(
        bottomBar = {
            FitScanBottomBar(
                onHomeClick    = {},
                onClosetClick  = onClosetClick,
                onScanClick    = onScanClick,
                onProfileClick = onProfileClick,
                currentRoute   = "home"
            )
        },
        containerColor = FitScanBackground
    ) { paddingValues ->
        // Dot grid background
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            DotGrid()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(Modifier.height(28.dp))

                // ── Header ──────────────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Hamburger-style icon
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FitScanSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            repeat(3) { i ->
                                Box(
                                    Modifier
                                        .width(if (i == 1) 14.dp else 20.dp)
                                        .height(2.dp)
                                        .background(FitScanOnSurface, RoundedCornerShape(1.dp))
                                )
                            }
                        }
                    }

                    Text("FitScan",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = FitScanPrimary)

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(FitScanSurfaceVariant)
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, null,
                            tint = FitScanPrimary, modifier = Modifier.size(22.dp))
                    }
                }

                Spacer(Modifier.height(28.dp))

                // ── Mixed-weight greeting ────────────────────────────────────────
                Text(
                    buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = FitScanOnSurfaceVar)) {
                            append("Hi, Let's ")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.Black, color = FitScanOnBackground)) {
                            append("dress up\n")
                        }
                        withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = FitScanOnSurfaceVar)) {
                            append("for today")
                        }
                    },
                    fontSize = 30.sp,
                    lineHeight = 40.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = FitScanOnSurfaceVar)

                Spacer(Modifier.height(28.dp))

                // ── Occasion cards ───────────────────────────────────────────────
                Text("What's the occasion?",
                    style = MaterialTheme.typography.titleSmall,
                    color = FitScanOnSurfaceVar,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OccasionCard(
                        emoji = "💼", label = "Work",
                        bgColor = FitScanCardPurple,
                        modifier = Modifier.weight(1f),
                        onClick = onOccasionClick
                    )
                    OccasionCard(
                        emoji = "💕", label = "Date",
                        bgColor = FitScanCardGreen,
                        modifier = Modifier.weight(1f),
                        onClick = onOccasionClick
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OccasionCard(
                        emoji = "😎", label = "Casual",
                        bgColor = FitScanSecondary.copy(alpha = 0.9f),
                        textColor = FitScanOnSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = onOccasionClick
                    )
                    OccasionCard(
                        emoji = "🏋️", label = "Gym",
                        bgColor = FitScanSurfaceHigh,
                        modifier = Modifier.weight(1f),
                        onClick = onOccasionClick
                    )
                }

                Spacer(Modifier.height(24.dp))

                // ── Quick actions ────────────────────────────────────────────────
                Text("Quick Actions",
                    style = MaterialTheme.typography.titleSmall,
                    color = FitScanOnSurfaceVar,
                    fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickActionCard(
                        modifier    = Modifier.weight(1f),
                        icon        = Icons.Default.AddCircle,
                        title       = "Scan Item",
                        subtitle    = "Add to closet",
                        accentColor = FitScanPrimary,
                        onClick     = onScanClick
                    )
                    QuickActionCard(
                        modifier    = Modifier.weight(1f),
                        icon        = Icons.Default.Checkroom,
                        title       = "My Closet",
                        subtitle    = "Browse wardrobe",
                        accentColor = FitScanTertiary,
                        onClick     = onClosetClick
                    )
                }

                Spacer(Modifier.height(24.dp))

                // ── Empty state hint ─────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(FitScanSurfaceVariant)
                        .padding(24.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Start scanning 👗",
                                style = MaterialTheme.typography.titleSmall,
                                color = FitScanOnBackground,
                                fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("Add clothes to get AI outfit suggestions every morning",
                                style = MaterialTheme.typography.bodySmall,
                                color = FitScanOnSurfaceVar)
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(FitScanPrimary)
                                .clickable(onClick = onScanClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("→", fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = FitScanOnPrimary)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ─── Occasion card ────────────────────────────────────────────────────────────
@Composable
private fun OccasionCard(
    emoji: String, label: String,
    bgColor: Color,
    textColor: Color = Color.White,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Column {
            Text(emoji, fontSize = 28.sp)
            Spacer(Modifier.height(8.dp))
            Text(label,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = textColor)
        }
        // Small lock/arrow icon top-right
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text("→", fontSize = 12.sp, color = textColor.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold)
        }
    }
}

// ─── Quick action card ────────────────────────────────────────────────────────
@Composable
private fun QuickActionCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(FitScanSurfaceVariant)
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = accentColor, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title,
            color = FitScanOnBackground,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp)
        Spacer(Modifier.height(3.dp))
        Text(subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = FitScanOnSurfaceVar)
    }
}

// ─── Bottom nav ───────────────────────────────────────────────────────────────
@Composable
fun FitScanBottomBar(
    onHomeClick: () -> Unit,
    onClosetClick: () -> Unit,
    onScanClick: () -> Unit,
    onProfileClick: () -> Unit,
    currentRoute: String
) {
    NavigationBar(
        containerColor = FitScanSurface,
        tonalElevation = 0.dp
    ) {
        listOf(
            Triple("home",    "🏠", "Home"),
            Triple("closet",  "👗", "Closet"),
            Triple("scan",    "📸", "Scan"),
            Triple("profile", "👤", "Profile")
        ).forEach { (route, emoji, label) ->
            val isSelected = currentRoute == route
            NavigationBarItem(
                selected = isSelected,
                onClick  = when (route) {
                    "home"    -> onHomeClick
                    "closet"  -> onClosetClick
                    "scan"    -> onScanClick
                    else      -> onProfileClick
                },
                icon = {
                    if (isSelected) {
                        // Pill background for active item
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(FitScanPrimary.copy(alpha = 0.15f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(emoji, fontSize = 18.sp)
                        }
                    } else {
                        Text(emoji, fontSize = 18.sp)
                    }
                },
                label = {
                    Text(label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedTextColor   = FitScanPrimary,
                    unselectedTextColor = FitScanOnSurfaceVar,
                    indicatorColor      = Color.Transparent
                )
            )
        }
    }
}

// ─── Reusable dot grid ────────────────────────────────────────────────────────
@Composable
fun DotGrid(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val spacing = 28.dp.toPx()
        val dotR    = 1.4.dp.toPx()
        val color   = Color.White.copy(alpha = 0.035f)
        var x = 0f
        while (x < size.width) {
            var y = 0f
            while (y < size.height) {
                drawCircle(color = color, radius = dotR, center = Offset(x, y))
                y += spacing
            }
            x += spacing
        }
    }
}
