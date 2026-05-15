package com.fitscan.app.ui.outfit

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.fitscan.app.data.model.WardrobeItem
import com.fitscan.app.ui.theme.*
import com.fitscan.app.viewmodel.OutfitUiState
import com.fitscan.app.viewmodel.OutfitViewModel
import java.io.File

private data class OccasionOption(
    val label: String, val emoji: String,
    val gradient: List<Color>, val textColor: Color = Color.White
)

private val occasions = listOf(
    OccasionOption("Work",   "💼", listOf(Color(0xFF7B6FD4), Color(0xFF4A3FA0))),
    OccasionOption("Date",   "💕", listOf(Color(0xFFE05580), Color(0xFF9B1D45))),
    OccasionOption("Casual", "😎", listOf(Color(0xFF2AE870), Color(0xFF1A8845)), FitScanOnPrimary),
    OccasionOption("Gym",    "🏋️", listOf(Color(0xFFE8A020), Color(0xFFB05010))),
    OccasionOption("Party",  "🎉", listOf(Color(0xFF9B1DE8), Color(0xFF5500A0))),
    OccasionOption("Travel", "✈️", listOf(Color(0xFF1890CC), Color(0xFF0A4A80))),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OutfitScreen(
    onBackClick: () -> Unit,
    outfitViewModel: OutfitViewModel = viewModel()
) {
    val uiState          by outfitViewModel.uiState.collectAsStateWithLifecycle()
    val weather          by outfitViewModel.weather.collectAsStateWithLifecycle()
    val selectedOccasion by outfitViewModel.selectedOccasion.collectAsStateWithLifecycle()

    // Occasion always stays visible — never disappears
    val isGenerating = uiState is OutfitUiState.Generating
    val hasResult    = uiState is OutfitUiState.Success

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Outfit Stylist", fontWeight = FontWeight.Black, color = FitScanOnBackground) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = FitScanOnBackground)
                    }
                },
                actions = {
                    if (hasResult) {
                        IconButton(onClick = { outfitViewModel.generateOutfit() }) {
                            Icon(Icons.Default.Refresh, "Regenerate", tint = FitScanPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FitScanBackground)
            )
        },
        containerColor = FitScanBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // ── Weather strip ────────────────────────────────────────────────
            weather?.let { w ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(FitScanSurfaceVariant)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(w.emoji, fontSize = 26.sp)
                        Column {
                            Text("${w.temperatureC}°C · ${w.condition}",
                                style = MaterialTheme.typography.titleSmall,
                                color = FitScanOnBackground, fontWeight = FontWeight.Bold)
                            Text(w.city, style = MaterialTheme.typography.bodySmall, color = FitScanOnSurfaceVar)
                        }
                    }
                    val hint = when {
                        w.temperatureC > 32 -> "Dress light 🌞"
                        w.temperatureC < 20 -> "Layer up 🧥"
                        else -> "Perfect day ✅"
                    }
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp))
                            .background(FitScanPrimary.copy(alpha = 0.15f))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(hint, style = MaterialTheme.typography.labelSmall,
                            color = FitScanPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Occasion selector (ALWAYS visible) ──────────────────────────
            Text(
                "  What's the occasion?",
                style = MaterialTheme.typography.titleMedium,
                color = FitScanOnSurfaceVar, fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(12.dp))

            // First row: Work, Date, Casual
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                occasions.take(3).forEach { occ ->
                    OccasionCard(
                        occ = occ,
                        isSelected = selectedOccasion == occ.label,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            outfitViewModel.selectOccasion(occ.label)
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            // Second row: Gym, Party, Travel
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                occasions.drop(3).forEach { occ ->
                    OccasionCard(
                        occ = occ,
                        isSelected = selectedOccasion == occ.label,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            outfitViewModel.selectOccasion(occ.label)
                        }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Generate button (ALWAYS visible — adapts label) ──────────────
            Box(modifier = Modifier.padding(horizontal = 20.dp).fillMaxWidth()) {
                Button(
                    onClick = { outfitViewModel.generateOutfit() },
                    enabled = !isGenerating,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitScanPrimary,
                        contentColor   = FitScanOnPrimary,
                        disabledContainerColor = FitScanPrimary.copy(alpha = 0.6f),
                        disabledContentColor   = FitScanOnPrimary.copy(alpha = 0.7f)
                    )
                ) {
                    if (isGenerating) {
                        val rot by rememberInfiniteTransition(label = "spin").animateFloat(
                            0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "r"
                        )
                        Icon(Icons.Default.AutoAwesome, null,
                            modifier = Modifier.size(18.dp).rotate(rot))
                        Spacer(Modifier.width(10.dp))
                        Text("AI is styling your look...", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    } else if (hasResult) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Generate Again for $selectedOccasion", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    } else {
                        Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("✨ Generate Outfit for $selectedOccasion", fontWeight = FontWeight.Black, fontSize = 15.sp)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Result area ────────────────────────────────────────────────────
            when (val state = uiState) {
                is OutfitUiState.Generating -> GeneratingCard()

                is OutfitUiState.Success -> OutfitResultCard(
                    state = state,
                    occasion = selectedOccasion,
                    weather = weather
                )

                is OutfitUiState.NotEnoughItems -> NotEnoughCard(count = state.count)

                is OutfitUiState.Error -> ErrorCard(
                    message = state.message,
                    onRetry = { outfitViewModel.generateOutfit() }
                )

                is OutfitUiState.Idle -> IdleHintCard()
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ─── Occasion card ─────────────────────────────────────────────────────────────
@Composable
private fun OccasionCard(
    occ: OccasionOption,
    isSelected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) Brush.verticalGradient(occ.gradient)
                else Brush.verticalGradient(listOf(FitScanSurfaceVariant, FitScanSurfaceVariant))
            )
            .border(
                width = if (isSelected) 0.dp else 1.dp,
                color = FitScanOutline,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(occ.emoji, fontSize = 22.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                occ.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal,
                color = if (isSelected) occ.textColor else FitScanOnSurfaceVar
            )
        }
    }
}

// ─── Generating indicator ──────────────────────────────────────────────────────
@Composable
private fun GeneratingCard() {
    val rot by rememberInfiniteTransition(label = "gen").animateFloat(
        0f, 360f, infiniteRepeatable(tween(1500, easing = LinearEasing)), label = "spin"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(FitScanSurfaceVariant)
            .padding(40.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("✨", fontSize = 48.sp, modifier = Modifier.rotate(rot))
            Spacer(Modifier.height(16.dp))
            Text("AI Analysing Your Wardrobe",
                style = MaterialTheme.typography.titleMedium,
                color = FitScanOnBackground, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text("Running 5-factor style algorithm\nColor harmony · Formality · Pattern rules",
                style = MaterialTheme.typography.bodySmall, color = FitScanOnSurfaceVar,
                textAlign = TextAlign.Center, lineHeight = 18.sp)
            Spacer(Modifier.height(16.dp))
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(0.7f).clip(RoundedCornerShape(4.dp)),
                color = FitScanPrimary,
                trackColor = FitScanSurface
            )
        }
    }
}

// ─── Outfit result card ────────────────────────────────────────────────────────
@Composable
private fun OutfitResultCard(
    state: OutfitUiState.Success,
    occasion: String,
    weather: com.fitscan.app.data.model.WeatherInfo?
) {
    val outfit = state.outfit

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {

        // Score + vibe header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Brush.horizontalGradient(listOf(Color(0xFF7B6FD4), Color(0xFF2AE870))))
                .padding(20.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("✨", fontSize = 20.sp)
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text("AI Outfit Pick", style = MaterialTheme.typography.titleMedium,
                                color = Color.White, fontWeight = FontWeight.Black)
                            Text("For $occasion", style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                    // Score ring
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${outfit.matchScore}",
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text("/100", style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "\"${outfit.styleTip}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    lineHeight = 20.sp
                )
            }
        }

        // Outfit item photos
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(FitScanSurface)
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            outfit.items.forEachIndexed { idx, item ->
                OutfitItemCard(item = item, modifier = Modifier.weight(1f))
            }
            repeat(3 - outfit.items.size) {
                EmptyItemSlot(modifier = Modifier.weight(1f))
            }
        }

        // Score breakdown
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(FitScanSurfaceVariant)
                .padding(16.dp)
        ) {
            Column {
                Text("Score Breakdown", style = MaterialTheme.typography.labelMedium,
                    color = FitScanOnSurfaceVar, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                parseScoreBreakdown(state.scoreDetails).forEach { (label, score, max) ->
                    ScoreBar(label = label, score = score, max = max)
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Context pills
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ContextPill(
                icon = when (occasion) {
                    "Work" -> "💼"; "Date" -> "💕"; "Gym" -> "🏋️"
                    "Party" -> "🎉"; "Travel" -> "✈️"; else -> "😎"
                },
                label = occasion
            )
            weather?.let {
                ContextPill(icon = it.emoji, label = "${it.temperatureC}°C ${it.condition}")
            }
        }
    }
}

@Composable
private fun OutfitItemCard(item: WardrobeItem, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.aspectRatio(0.78f)
                .clip(RoundedCornerShape(16.dp))
                .background(FitScanBackground)
        ) {
            AsyncImage(
                model = if (item.imageUrl.startsWith("/") || item.imageUrl.startsWith("file:"))
                    File(item.imageUrl) else item.imageUrl,
                contentDescription = item.type,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Type badge
            Box(
                modifier = Modifier.align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(item.type.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.labelSmall, color = Color.White,
                    fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(6.dp))
        // Color dots
        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
            item.colors.take(3).forEach { colorName ->
                val nc = com.fitscan.app.ui.scan.colorPalette.firstOrNull {
                    it.name.equals(colorName, true)
                }
                Box(
                    modifier = Modifier.size(10.dp).clip(CircleShape)
                        .background(nc?.color ?: Color.Gray)
                        .padding(horizontal = 2.dp)
                )
                Spacer(Modifier.width(3.dp))
            }
        }
    }
}

@Composable
private fun EmptyItemSlot(modifier: Modifier) {
    Box(
        modifier = modifier.aspectRatio(0.78f)
            .clip(RoundedCornerShape(16.dp))
            .background(FitScanBackground.copy(alpha = 0.5f))
            .border(2.dp, FitScanOutline, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text("?", fontSize = 28.sp, color = FitScanOnSurfaceVar)
    }
}

@Composable
private fun ScoreBar(label: String, score: Int, max: Int) {
    val pct = score.toFloat() / max.toFloat()
    val color = when {
        pct > 0.75f -> FitScanPrimary
        pct > 0.4f  -> FitScanSecondary
        else        -> FitScanError
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = FitScanOnSurfaceVar,
            modifier = Modifier.width(80.dp))
        Box(
            modifier = Modifier.weight(1f).height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(FitScanSurface)
        ) {
            Box(
                modifier = Modifier.fillMaxHeight()
                    .fillMaxWidth(pct.coerceIn(0f, 1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
        Spacer(Modifier.width(8.dp))
        Text("$score/$max", style = MaterialTheme.typography.labelSmall,
            color = color, fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp))
    }
}

@Composable
private fun ContextPill(icon: String, label: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(FitScanSurfaceVariant)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(icon, fontSize = 14.sp)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = FitScanOnSurface, fontWeight = FontWeight.Medium)
    }
}

// ─── State cards ───────────────────────────────────────────────────────────────

@Composable
private fun IdleHintCard() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(FitScanSurfaceVariant)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("👔", fontSize = 44.sp)
            Spacer(Modifier.height(10.dp))
            Text("Pick an occasion above", style = MaterialTheme.typography.titleSmall,
                color = FitScanOnBackground, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Then tap Generate — our 5-layer AI algorithm\nwill build the perfect outfit from your closet.",
                style = MaterialTheme.typography.bodySmall, color = FitScanOnSurfaceVar,
                textAlign = TextAlign.Center, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun NotEnoughCard(count: Int) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp)).background(FitScanSurfaceVariant).padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("👗", fontSize = 44.sp)
            Spacer(Modifier.height(12.dp))
            Text("Need more items in your closet",
                style = MaterialTheme.typography.titleSmall,
                color = FitScanOnBackground, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "You have $count item${if (count != 1) "s" else ""}. " +
                "Add at least one top AND one bottom to get outfit suggestions. " +
                "The algorithm works best with 5+ items.",
                style = MaterialTheme.typography.bodySmall,
                color = FitScanOnSurfaceVar, textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp)).background(FitScanSurfaceVariant).padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text("😔", fontSize = 36.sp)
            Spacer(Modifier.height(10.dp))
            Text("Couldn't generate outfit", style = MaterialTheme.typography.titleSmall,
                color = FitScanOnBackground, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(message, style = MaterialTheme.typography.bodySmall,
                color = FitScanOnSurfaceVar, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            Button(onClick = onRetry, shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitScanPrimary, contentColor = FitScanOnPrimary)) {
                Text("Try Again", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ─── Score breakdown parser ────────────────────────────────────────────────────

private fun parseScoreBreakdown(raw: String): List<Triple<String, Int, Int>> {
    if (raw.isBlank()) return emptyList()
    return try {
        raw.split("|").mapNotNull { segment ->
            val parts = segment.trim().split(":")
            if (parts.size != 2) return@mapNotNull null
            val label = parts[0].trim()
            val score = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
            val max = when (label) {
                "Color"    -> 30
                "Formality" -> 25
                "Pattern"  -> 20
                "Wear"     -> 15
                "Weather"  -> 10
                else       -> 30
            }
            Triple(label, score, max)
        }
    } catch (e: Exception) { emptyList() }
}
