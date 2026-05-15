package com.fitscan.app.ui.scan

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitscan.app.data.model.GeminiScanResult
import com.fitscan.app.data.model.WardrobeItem
import com.fitscan.app.ui.theme.*

// ─── Complete garment type taxonomy ──────────────────────────────────────────

data class GarmentGroup(val label: String, val emoji: String, val types: List<String>)

val garmentGroups = listOf(
    GarmentGroup("Tops", "👕", listOf(
        "T-Shirt", "Shirt", "Polo", "Kurta", "Blouse", "Crop Top",
        "Tank Top", "Tube Top", "Hoodie", "Sweatshirt", "Sweater",
        "Cardigan", "Jacket", "Blazer", "Coat", "Raincoat",
        "Waistcoat", "Denim Jacket", "Leather Jacket", "Nehru Jacket"
    )),
    GarmentGroup("Bottoms", "👖", listOf(
        "Jeans", "Trousers", "Chinos", "Shorts", "Cargo Pants",
        "Joggers", "Track Pants", "Leggings", "Jeggings", "Palazzo",
        "Skirt", "Mini Skirt", "Midi Skirt", "Dhoti", "Lungi", "Sarong"
    )),
    GarmentGroup("Full Outfits", "👗", listOf(
        "Dress", "Maxi Dress", "Mini Dress", "Jumpsuit", "Romper",
        "Co-ord Set", "Salwar Suit", "Sherwani", "Kurta Set", "Saree"
    )),
    GarmentGroup("Footwear", "👟", listOf(
        "Sneakers", "Sports Shoes", "Formal Shoes", "Loafers", "Oxfords",
        "Boots", "Chelsea Boots", "Ankle Boots", "Sandals", "Slippers",
        "Heels", "Wedges", "Mojris", "Kolhapuri", "Flip Flops"
    )),
    GarmentGroup("Accessories", "👜", listOf(
        "Watch", "Belt", "Sunglasses", "Cap", "Hat", "Beanie",
        "Scarf", "Turban", "Bag", "Backpack", "Clutch", "Wallet",
        "Jewellery", "Bracelet", "Necklace", "Earrings", "Ring"
    ))
)

val flatGarmentTypes: List<String> = garmentGroups.flatMap { it.types }

// ─── Complete colour palette ──────────────────────────────────────────────────

data class NamedColor(val name: String, val color: Color)

val colorPalette = listOf(
    // Whites & Neutrals
    NamedColor("White",       Color(0xFFFFFFFF)),
    NamedColor("Off-White",   Color(0xFFF5F5F0)),
    NamedColor("Cream",       Color(0xFFFFF8DC)),
    NamedColor("Beige",       Color(0xFFF5F0DC)),
    NamedColor("Ivory",       Color(0xFFFFFFF0)),
    NamedColor("Nude",        Color(0xFFE8C9A0)),
    // Greys
    NamedColor("Light Grey",  Color(0xFFD3D3D3)),
    NamedColor("Grey",        Color(0xFF808080)),
    NamedColor("Dark Grey",   Color(0xFF404040)),
    NamedColor("Charcoal",    Color(0xFF2F2F2F)),
    NamedColor("Black",       Color(0xFF0A0A0A)),
    // Browns & Tans
    NamedColor("Tan",         Color(0xFFD2B48C)),
    NamedColor("Camel",       Color(0xFFC19A6B)),
    NamedColor("Brown",       Color(0xFF8B4513)),
    NamedColor("Chocolate",   Color(0xFF5C3317)),
    NamedColor("Khaki",       Color(0xFFC3B091)),
    NamedColor("Olive",       Color(0xFF6B7C3F)),
    // Reds
    NamedColor("Light Pink",  Color(0xFFFFB6C1)),
    NamedColor("Pink",        Color(0xFFFF69B4)),
    NamedColor("Hot Pink",    Color(0xFFFF1493)),
    NamedColor("Rose",        Color(0xFFFF007F)),
    NamedColor("Coral",       Color(0xFFFF6B6B)),
    NamedColor("Red",         Color(0xFFCC2200)),
    NamedColor("Crimson",     Color(0xFF8B0000)),
    NamedColor("Maroon",      Color(0xFF5C0000)),
    NamedColor("Burgundy",    Color(0xFF6D0021)),
    // Oranges & Yellows
    NamedColor("Peach",       Color(0xFFFFCBA4)),
    NamedColor("Salmon",      Color(0xFFFA8072)),
    NamedColor("Orange",      Color(0xFFFF6600)),
    NamedColor("Rust",        Color(0xFF8B3A00)),
    NamedColor("Amber",       Color(0xFFFFC000)),
    NamedColor("Gold",        Color(0xFFFFD700)),
    NamedColor("Yellow",      Color(0xFFFFEB00)),
    NamedColor("Mustard",     Color(0xFFD4A017)),
    // Greens
    NamedColor("Lime",        Color(0xFF90C020)),
    NamedColor("Mint",        Color(0xFF98FFD0)),
    NamedColor("Sage",        Color(0xFF87AE73)),
    NamedColor("Pistachio",   Color(0xFF93C572)),
    NamedColor("Green",       Color(0xFF228B22)),
    NamedColor("Emerald",     Color(0xFF046307)),
    NamedColor("Forest",      Color(0xFF1A4A1A)),
    NamedColor("Bottle",      Color(0xFF093A09)),
    // Blues
    NamedColor("Light Blue",  Color(0xFFADD8E6)),
    NamedColor("Sky Blue",    Color(0xFF4DAAEE)),
    NamedColor("Powder Blue", Color(0xFFB0C4DE)),
    NamedColor("Denim",       Color(0xFF1560BD)),
    NamedColor("Blue",        Color(0xFF0040A0)),
    NamedColor("Royal Blue",  Color(0xFF1A4FCC)),
    NamedColor("Navy",        Color(0xFF001F5B)),
    NamedColor("Cobalt",      Color(0xFF0047AB)),
    NamedColor("Teal",        Color(0xFF008080)),
    NamedColor("Cyan",        Color(0xFF009999)),
    // Purples
    NamedColor("Lavender",    Color(0xFFD0AAFF)),
    NamedColor("Lilac",       Color(0xFFC09AE0)),
    NamedColor("Violet",      Color(0xFF8B00FF)),
    NamedColor("Purple",      Color(0xFF6A0DAD)),
    NamedColor("Indigo",      Color(0xFF3B0B8C)),
    NamedColor("Mauve",       Color(0xFFB05A8A)),
    NamedColor("Fuchsia",     Color(0xFFCC0080)),
    NamedColor("Magenta",     Color(0xFFAA0077)),
    // Metallics
    NamedColor("Silver",      Color(0xFFC0C0C0)),
    NamedColor("Champagne",   Color(0xFFF5E6C8)),
    NamedColor("Bronze",      Color(0xFFCD7F32)),
    NamedColor("Copper",      Color(0xFFB87333)),
    // Patterns as "color"
    NamedColor("Multi-color", Color(0xFF888888)),
    NamedColor("Printed",     Color(0xFF888888)),
)

// ─── Pattern taxonomy ─────────────────────────────────────────────────────────

data class PatternInfo(val name: String, val emoji: String, val description: String)

val patternOptions = listOf(
    PatternInfo("Solid",         "⬛", "Single color, no design"),
    PatternInfo("Stripe",        "〰️", "Horizontal or vertical lines"),
    PatternInfo("Check",         "🔲", "Checkered / windowpane"),
    PatternInfo("Plaid",         "🏴󠁧󠁢󠁳󠁣󠁴󠁿", "Tartan / large checks"),
    PatternInfo("Floral",        "🌸", "Flower prints"),
    PatternInfo("Paisley",       "🌀", "Curved teardrop motif"),
    PatternInfo("Graphic",       "🖼️", "Logo / artwork print"),
    PatternInfo("Abstract",      "🎨", "Non-repeating art design"),
    PatternInfo("Geometric",     "🔷", "Shapes & angles"),
    PatternInfo("Animal Print",  "🐆", "Leopard, zebra, snake etc."),
    PatternInfo("Camouflage",    "🌿", "Military camo pattern"),
    PatternInfo("Tropical",      "🌴", "Leaves & tropical motifs"),
    PatternInfo("Tie-Dye",       "🌈", "Swirling dye pattern"),
    PatternInfo("Ombre",         "🌅", "Color fade / gradient"),
    PatternInfo("Texture",       "🧵", "Knit, linen, ribbed etc."),
    PatternInfo("Embroidered",   "🪡", "Thread decorations"),
)

// ─── Main screen ──────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmItemScreen(
    bitmap: Bitmap,
    scanResult: GeminiScanResult,
    isSaving: Boolean,
    onSave: (WardrobeItem) -> Unit,
    onBackClick: () -> Unit
) {
    // Extract dominant colors from bitmap on first composition
    val extractedColors = remember(bitmap) { extractBitmapColors(bitmap) }

    var selectedType     by remember { mutableStateOf(normalizeType(scanResult.type)) }
    var selectedColors   by remember { mutableStateOf(
        (scanResult.colors.map { it.trim().lowercase() } + extractedColors)
            .distinct().take(3).toMutableList()
    )}
    var selectedPattern  by remember { mutableStateOf(normalizePattern(scanResult.pattern)) }
    var formalityScore  by remember { mutableStateOf(scanResult.formalityScore.coerceIn(1, 5).toFloat()) }
    var tags            by remember { mutableStateOf(scanResult.tags.toMutableList()) }

    var activeGroupIndex by remember { mutableStateOf(
        garmentGroups.indexOfFirst { g -> g.types.any { it.equals(selectedType, true) } }.coerceAtLeast(0)
    )}

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Confirm Item", fontWeight = FontWeight.Black, color = FitScanOnBackground) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = FitScanOnBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FitScanBackground)
            )
        },
        containerColor = FitScanBackground,
        bottomBar = {
            Box(modifier = Modifier
                .fillMaxWidth()
                .background(FitScanBackground)
                .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = {
                        onSave(WardrobeItem(
                            type = selectedType.lowercase(),
                            colors = selectedColors.toList(),
                            pattern = selectedPattern.lowercase(),
                            formalityScore = formalityScore.toInt(),
                            tags = tags.toList()
                        ))
                    },
                    enabled = !isSaving && selectedColors.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(58.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitScanPrimary,
                        contentColor   = FitScanOnPrimary
                    )
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(Modifier.size(22.dp), color = FitScanOnPrimary, strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Saving...", fontWeight = FontWeight.Bold)
                    } else {
                        Text("Save to My Closet  →", fontWeight = FontWeight.Black, fontSize = 16.sp)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // ── AI badge + photo ──────────────────────────────────────────────
            Box(modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(20.dp))) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Item photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("✨ AI analysed", style = MaterialTheme.typography.labelSmall,
                        color = FitScanPrimary, fontWeight = FontWeight.Bold)
                }
                // Extracted color dots preview
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    selectedColors.take(4).forEach { colorName ->
                        val c = colorPalette.firstOrNull { it.name.equals(colorName, true) }?.color
                            ?: Color.Gray
                        Box(
                            modifier = Modifier.size(20.dp).clip(CircleShape)
                                .background(c).border(1.5.dp, Color.White, CircleShape)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Garment type ─────────────────────────────────────────────────
            SectionHeader(emoji = "👕", label = "Garment Type", value = selectedType)
            Spacer(Modifier.height(10.dp))

            // Group tabs
            ScrollableTabRow(
                selectedTabIndex = activeGroupIndex,
                containerColor = Color.Transparent,
                contentColor = FitScanPrimary,
                edgePadding = 0.dp,
                divider = {}
            ) {
                garmentGroups.forEachIndexed { idx, group ->
                    Tab(
                        selected = activeGroupIndex == idx,
                        onClick  = { activeGroupIndex = idx }
                    ) {
                        Text(
                            "${group.emoji} ${group.label}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (activeGroupIndex == idx) FitScanPrimary else FitScanOnSurfaceVar,
                            fontWeight = if (activeGroupIndex == idx) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Type chips grid for active group
            val currentGroup = garmentGroups[activeGroupIndex]
            currentGroup.types.chunked(3).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { type ->
                        val isSelected = selectedType.equals(type, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) FitScanPrimary.copy(alpha = 0.2f)
                                    else FitScanSurfaceVariant
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) FitScanPrimary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedType = type }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                type,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) FitScanPrimary else FitScanOnSurfaceVar,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                    // Fill empty cells
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(20.dp))

            // ── Colour picker ─────────────────────────────────────────────────
            SectionHeader(
                emoji = "🎨", label = "Colours",
                value = selectedColors.joinToString(", ").ifBlank { "Tap to pick" }
            )
            if (selectedColors.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 8.dp)) {
                    selectedColors.forEach { colorName ->
                        val c = colorPalette.firstOrNull { it.name.equals(colorName, true) }?.color ?: Color.Gray
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(FitScanSurfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(12.dp).clip(CircleShape).background(c))
                            Spacer(Modifier.width(5.dp))
                            Text(colorName, style = MaterialTheme.typography.labelSmall,
                                color = FitScanOnSurface)
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Remove",
                                tint = FitScanOnSurfaceVar,
                                modifier = Modifier.size(12.dp)
                                    .clickable { selectedColors = (selectedColors - colorName).toMutableList() }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Color swatch grid
            colorPalette.chunked(7).forEach { rowColors ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowColors.forEach { namedColor ->
                        val isSelected = selectedColors.any { it.equals(namedColor.name, true) }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(namedColor.color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) FitScanPrimary else Color.White.copy(alpha = 0.15f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedColors = if (isSelected) {
                                        (selectedColors.filter { !it.equals(namedColor.name, true) }).toMutableList()
                                    } else if (selectedColors.size < 3) {
                                        (selectedColors + namedColor.name).toMutableList()
                                    } else selectedColors
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, null,
                                    tint = if (namedColor.color.luminance() > 0.4f) Color.Black else Color.White,
                                    modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            Text("Tap up to 3 colours · Selected: ${selectedColors.size}/3",
                style = MaterialTheme.typography.labelSmall, color = FitScanOnSurfaceVar)

            Spacer(Modifier.height(20.dp))

            // ── Pattern ───────────────────────────────────────────────────────
            SectionHeader(emoji = "🔲", label = "Pattern", value = selectedPattern)
            Spacer(Modifier.height(10.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(patternOptions) { p ->
                    val isSelected = selectedPattern.equals(p.name, ignoreCase = true)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) FitScanPrimary.copy(alpha = 0.18f)
                                else FitScanSurfaceVariant
                            )
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) FitScanPrimary else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { selectedPattern = p.name }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(p.emoji, fontSize = 20.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(p.name, style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) FitScanPrimary else FitScanOnSurface,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Formality ─────────────────────────────────────────────────────
            SectionHeader(emoji = "🎩", label = "Formality Level", value = formalityLabel(formalityScore.toInt()))
            Spacer(Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("😎 Casual", style = MaterialTheme.typography.labelSmall, color = FitScanOnSurfaceVar)
                Slider(
                    value = formalityScore,
                    onValueChange = { formalityScore = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = FitScanPrimary,
                        activeTrackColor = FitScanPrimary,
                        inactiveTrackColor = FitScanSurfaceVariant
                    )
                )
                Text("👔 Formal", style = MaterialTheme.typography.labelSmall, color = FitScanOnSurfaceVar)
            }

            // Formality indicator chips
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                listOf("Gym", "Casual", "Smart", "Business", "Black Tie").forEachIndexed { i, label ->
                    val active = formalityScore.toInt() == i + 1
                    Box(
                        modifier = Modifier.padding(horizontal = 3.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) FitScanPrimary else FitScanSurfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall,
                            color = if (active) FitScanOnPrimary else FitScanOnSurfaceVar,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // ── Tags ─────────────────────────────────────────────────────────
            SectionHeader(emoji = "🏷️", label = "Style Tags", value = "")
            Spacer(Modifier.height(8.dp))

            // Suggested tags based on type
            val suggestedTags = suggestedTagsFor(selectedType)
            if (suggestedTags.isNotEmpty()) {
                Text("Tap to add:", style = MaterialTheme.typography.labelSmall, color = FitScanOnSurfaceVar)
                Spacer(Modifier.height(6.dp))
                suggestedTags.chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.padding(bottom = 7.dp)) {
                        row.forEach { tag ->
                            val hasTag = tags.contains(tag)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (hasTag) FitScanTertiary.copy(alpha = 0.25f) else FitScanSurfaceVariant)
                                    .border(
                                        width = if (hasTag) 1.dp else 0.dp,
                                        color = if (hasTag) FitScanTertiary else Color.Transparent,
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .clickable {
                                        tags = if (hasTag) (tags - tag).toMutableList()
                                        else (tags + tag).toMutableList()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(tag, style = MaterialTheme.typography.labelSmall,
                                    color = if (hasTag) FitScanTertiary else FitScanOnSurfaceVar)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(80.dp)) // bottom bar spacing
        }
    }
}

// ─── Helpers ──────────────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(emoji: String, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelLarge,
                color = FitScanOnSurfaceVar, fontWeight = FontWeight.SemiBold)
            if (value.isNotBlank()) {
                Text(value, style = MaterialTheme.typography.labelMedium,
                    color = FitScanPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formalityLabel(score: Int) = when (score) {
    1 -> "Gym / Sport"
    2 -> "Casual"
    3 -> "Smart Casual"
    4 -> "Business"
    5 -> "Formal / Black Tie"
    else -> "Casual"
}

private fun normalizeType(raw: String): String {
    val lower = raw.lowercase().trim()
    return flatGarmentTypes.firstOrNull { it.lowercase() == lower }
        ?: flatGarmentTypes.firstOrNull { it.lowercase().contains(lower) }
        ?: "T-Shirt"
}

private fun normalizePattern(raw: String): String {
    val lower = raw.lowercase().trim()
    return patternOptions.firstOrNull { it.name.lowercase() == lower }?.name
        ?: patternOptions.firstOrNull { it.name.lowercase().contains(lower) }?.name
        ?: "Solid"
}

private fun suggestedTagsFor(type: String): List<String> {
    val lower = type.lowercase()
    return when {
        lower.contains("shirt") || lower.contains("polo") ->
            listOf("Casual", "Summer", "Office", "Weekend", "Brunch")
        lower.contains("kurta") ->
            listOf("Ethnic", "Festival", "Puja", "Wedding", "Cultural")
        lower.contains("jeans") || lower.contains("denim") ->
            listOf("Casual", "Everyday", "Weekend", "Night out")
        lower.contains("shorts") ->
            listOf("Summer", "Beach", "Gym", "Casual", "Sports")
        lower.contains("jacket") || lower.contains("blazer") ->
            listOf("Layering", "Office", "Evening", "Smart", "Winter")
        lower.contains("dress") ->
            listOf("Party", "Date Night", "Summer", "Brunch", "Wedding")
        lower.contains("shoes") || lower.contains("sneaker") ->
            listOf("Everyday", "Sports", "Casual", "Street Style")
        lower.contains("saree") ->
            listOf("Wedding", "Festival", "Formal", "Traditional", "Puja")
        lower.contains("hoodie") || lower.contains("sweat") ->
            listOf("Cozy", "Winter", "Gym", "Lounge", "Travel")
        else -> listOf("Casual", "Everyday", "Versatile")
    }
}

/** Sample pixels from the bitmap and map to nearest named colour */
fun extractBitmapColors(bitmap: Bitmap): List<String> {
    return try {
        val scaled = Bitmap.createScaledBitmap(bitmap, 50, 50, true)
        val samples = mutableListOf<Int>()
        // Sample from key regions (centre, corners, middle edges)
        val positions = listOf(
            25 to 25, 10 to 10, 40 to 10, 10 to 40, 40 to 40,
            25 to 10, 25 to 40, 10 to 25, 40 to 25
        )
        positions.forEach { (x, y) -> samples.add(scaled.getPixel(x, y)) }

        // Cluster by closest named colour
        val counts = mutableMapOf<String, Int>()
        samples.forEach { pixel ->
            val r = (pixel shr 16) and 0xFF
            val g = (pixel shr 8)  and 0xFF
            val b =  pixel         and 0xFF
            val nearest = nearestNamedColor(r, g, b)
            counts[nearest] = (counts[nearest] ?: 0) + 1
        }
        counts.entries.sortedByDescending { it.value }
            .take(2).map { it.key }
    } catch (e: Exception) {
        emptyList()
    }
}

private fun nearestNamedColor(r: Int, g: Int, b: Int): String {
    var best = colorPalette.first()
    var bestDist = Double.MAX_VALUE
    colorPalette.forEach { nc ->
        val nr = (nc.color.red * 255).toInt()
        val ng = (nc.color.green * 255).toInt()
        val nb = (nc.color.blue * 255).toInt()
        val dist = Math.sqrt(
            ((r - nr).toLong() * (r - nr) +
             (g - ng).toLong() * (g - ng) +
             (b - nb).toLong() * (b - nb)).toDouble()
        )
        if (dist < bestDist) { bestDist = dist; best = nc }
    }
    return best.name
}

private fun Color.luminance(): Float = (red * 0.299f + green * 0.587f + blue * 0.114f)
