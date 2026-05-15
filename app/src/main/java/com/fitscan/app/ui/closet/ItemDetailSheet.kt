package com.fitscan.app.ui.closet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.fitscan.app.data.model.WardrobeItem
import com.fitscan.app.ui.theme.*
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailSheet(
    item: WardrobeItem,
    onDismiss: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = FitScanDarkSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp)
        ) {
            // Photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = if (item.imageUrl.startsWith("/") || item.imageUrl.startsWith("file:"))
                        File(item.imageUrl) else item.imageUrl,
                    contentDescription = item.type,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(16.dp))

            // Type + formality
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item.type.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = FitScanDarkOnBackground,
                    fontWeight = FontWeight.Bold
                )
                FormalityBadge(score = item.formalityScore)
            }

            Spacer(Modifier.height(12.dp))

            // Color dots + pattern
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pattern: ${item.pattern.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FitScanDarkOnSurfaceVar)
            }

            Spacer(Modifier.height(8.dp))

            // Colours
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item.colors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(FitScanDarkSurfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(color.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = FitScanDarkOnSurface)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Wear stats
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatChip(label = "Worn", value = "${item.wearCount}×")
                val days = item.daysSinceWorn()
                StatChip(
                    label = "Last worn",
                    value = if (days == null) "Never" else "${days}d ago"
                )
            }

            Spacer(Modifier.height(20.dp))

            // Tags
            if (item.tags.isNotEmpty()) {
                Text("Tags", style = MaterialTheme.typography.labelMedium,
                    color = FitScanDarkOnSurfaceVar)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item.tags.take(4).forEach { tag ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(FitScanPrimary.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("#$tag", style = MaterialTheme.typography.labelSmall,
                                color = FitScanPrimaryDark)
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }

            // Delete button
            if (!showDeleteConfirm) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = FitScanError),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp, FitScanError.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(Icons.Default.Delete, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Remove from Closet")
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Cancel") }

                    Button(
                        onClick = onDelete,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FitScanError)
                    ) { Text("Yes, Remove") }
                }
            }
        }
    }
}

@Composable
private fun FormalityBadge(score: Int) {
    val label = when (score) {
        1 -> "Very Casual"
        2 -> "Casual"
        3 -> "Smart Casual"
        4 -> "Semi-Formal"
        else -> "Formal"
    }
    val color = when (score) {
        1, 2 -> FitScanSuccess
        3 -> FitScanTertiary
        else -> FitScanSecondary
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = color, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(FitScanDarkSurfaceVariant)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium,
            color = FitScanDarkOnBackground, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = FitScanDarkOnSurfaceVar)
    }
}
