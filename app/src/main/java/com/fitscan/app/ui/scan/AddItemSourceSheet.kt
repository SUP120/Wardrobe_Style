package com.fitscan.app.ui.scan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitscan.app.ui.theme.*

enum class AddItemSource {
    CAMERA, GALLERY, URL, MY_PHOTO_URL
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemSourceSheet(
    onSourceSelected: (AddItemSource) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = FitScanSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(FitScanOutline)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 40.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Header
            Text(
                "Add Clothing Item",
                style = MaterialTheme.typography.titleLarge,
                color = FitScanOnBackground,
                fontWeight = FontWeight.Black
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Choose how you want to add your item — scan physically or import from online",
                style = MaterialTheme.typography.bodySmall,
                color = FitScanOnSurfaceVar
            )

            Spacer(Modifier.height(24.dp))

            // ── Option 1: Camera ──────────────────────────────────────────────
            SourceOption(
                emoji      = "📷",
                title      = "Take a Photo",
                subtitle   = "Scan a physical clothing item with your camera",
                accentColor = FitScanPrimary,
                onClick    = { onSourceSelected(AddItemSource.CAMERA) }
            )

            Spacer(Modifier.height(12.dp))

            // ── Option 2: Gallery ─────────────────────────────────────────────
            SourceOption(
                emoji      = "🖼️",
                title      = "Upload from Gallery",
                subtitle   = "Pick an existing photo from your device",
                accentColor = FitScanTertiary,
                onClick    = { onSourceSelected(AddItemSource.GALLERY) }
            )

            Spacer(Modifier.height(12.dp))

            // ── Option 3: Product URL ─────────────────────────────────────────
            SourceOption(
                emoji      = "🛍️",
                title      = "Import from Product Link",
                subtitle   = "Paste a Myntra, Amazon, Flipkart, or AJIO link — we'll grab the image automatically",
                accentColor = FitScanSecondary,
                onClick    = { onSourceSelected(AddItemSource.URL) }
            )

            Spacer(Modifier.height(12.dp))

            // ── Option 4: My Photo URL ────────────────────────────────────────
            SourceOption(
                emoji      = "📲",
                title      = "Use Image from Internet",
                subtitle   = "Paste any direct image link or Instagram/Pinterest post URL",
                accentColor = Color(0xFFFF7F7F),   // coral pink
                onClick    = { onSourceSelected(AddItemSource.MY_PHOTO_URL) }
            )

            Spacer(Modifier.height(20.dp))

            // Tip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(FitScanPrimary.copy(alpha = 0.08f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text("💡", fontSize = 16.sp)
                Text(
                    "Just ordered something? Paste the product page link and we'll automatically extract the clothing image for you.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FitScanPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun SourceOption(
    emoji: String,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FitScanSurfaceVariant)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Colored icon box
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp)
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = FitScanOnBackground,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(3.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = FitScanOnSurfaceVar,
                lineHeight = 16.sp
            )
        }

        // Arrow
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text("→", fontSize = 14.sp, color = accentColor, fontWeight = FontWeight.Black)
        }
    }
}
