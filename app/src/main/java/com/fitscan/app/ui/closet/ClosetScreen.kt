package com.fitscan.app.ui.closet

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import java.io.File
import com.fitscan.app.data.model.GarmentCategory
import com.fitscan.app.data.model.WardrobeItem
import com.fitscan.app.ui.theme.*
import com.fitscan.app.viewmodel.WardrobeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClosetScreen(
    onScanClick: () -> Unit,
    onBackClick: () -> Unit,
    wardrobeViewModel: WardrobeViewModel = viewModel()
) {
    val items by wardrobeViewModel.wardrobeItems.collectAsStateWithLifecycle()
    val selectedCategory by wardrobeViewModel.selectedCategory.collectAsStateWithLifecycle()
    var selectedItem by remember { mutableStateOf<WardrobeItem?>(null) }

    LaunchedEffect(Unit) {
        wardrobeViewModel.syncWardrobe()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("My Closet", fontWeight = FontWeight.Bold,
                            color = FitScanDarkOnBackground)
                        Text("${items.size} item${if (items.size != 1) "s" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = FitScanDarkOnSurfaceVar)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = FitScanDarkOnBackground)
                    }
                },
                actions = {
                    IconButton(onClick = onScanClick) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(FitScanPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Add, null, tint = Color.White,
                                modifier = Modifier.size(22.dp))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FitScanDarkBackground)
            )
        },
        containerColor = FitScanDarkBackground
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {

            // ─── Category filter chips ────────────────────────────────────────
            ScrollableTabRow(
                selectedTabIndex = GarmentCategory.values().indexOf(selectedCategory),
                containerColor = FitScanDarkBackground,
                contentColor = FitScanPrimaryDark,
                edgePadding = 16.dp,
                divider = {}
            ) {
                GarmentCategory.values().forEach { cat ->
                    val isSelected = cat == selectedCategory
                    Tab(
                        selected = isSelected,
                        onClick = { wardrobeViewModel.selectCategory(cat) },
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(vertical = 10.dp, horizontal = 6.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isSelected) FitScanPrimary.copy(alpha = 0.2f)
                                    else Color.Transparent
                                )
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                cat.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) FitScanPrimaryDark else FitScanDarkOnSurfaceVar,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // ─── Item grid ────────────────────────────────────────────────────
            if (items.isEmpty()) {
                EmptyClosetState(onScanClick = onScanClick)
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(items, key = { it.id }) { item ->
                        WardrobeItemCard(
                            item = item,
                            onClick = { selectedItem = item }
                        )
                    }
                }
            }
        }

        // ─── Item detail bottom sheet ─────────────────────────────────────────
        selectedItem?.let { item ->
            ItemDetailSheet(
                item = item,
                onDismiss = { selectedItem = null },
                onDelete = {
                    wardrobeViewModel.deleteItem(item.id)
                    selectedItem = null
                }
            )
        }
    }
}

// ─── Single item card ─────────────────────────────────────────────────────────
@Composable
fun WardrobeItemCard(item: WardrobeItem, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(0.75f)
            .clip(RoundedCornerShape(12.dp))
            .background(FitScanDarkSurfaceVariant)
            .clickable(onClick = onClick)
    ) {
        // Photo — supports both https:// URLs and local file paths
        SubcomposeAsyncImage(
            model = item.imageModel(),
            contentDescription = item.type,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loading = {
                Box(Modifier.fillMaxSize().background(FitScanDarkSurfaceVariant),
                    contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp),
                        color = FitScanPrimary, strokeWidth = 2.dp)
                }
            },
            error = {
                Box(Modifier.fillMaxSize().background(FitScanDarkSurfaceVariant),
                    contentAlignment = Alignment.Center) {
                    Text("👕", fontSize = 28.sp)
                }
            }
        )

        // Type badge — bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Text(
                text = item.type.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
        }

        // Age badge — top right (if neglected ≥30d)
        if (item.isNeglected()) {
            val days = item.daysSinceWorn() ?: 0
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(FitScanWarning.copy(alpha = 0.9f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text("${days}d", style = MaterialTheme.typography.labelSmall,
                    color = FitScanDarkBackground, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ─── Empty state ──────────────────────────────────────────────────────────────
@Composable
private fun EmptyClosetState(onScanClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)) {
            Text("👗", fontSize = 64.sp)
            Spacer(Modifier.height(16.dp))
            Text("Your closet is empty",
                style = MaterialTheme.typography.headlineSmall,
                color = FitScanDarkOnBackground, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Scan your first clothing item to start building your AI-powered digital wardrobe.",
                style = MaterialTheme.typography.bodyMedium,
                color = FitScanDarkOnSurfaceVar, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onScanClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitScanPrimary),
                modifier = Modifier.height(52.dp).padding(horizontal = 8.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("📸 Scan First Item", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Returns the correct Coil image model for both remote URLs and local file paths */
private fun WardrobeItem.imageModel(): Any =
    if (imageUrl.startsWith("/") || imageUrl.startsWith("file:")) File(imageUrl)
    else imageUrl
