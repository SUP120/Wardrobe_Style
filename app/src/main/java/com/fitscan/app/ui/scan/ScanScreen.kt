package com.fitscan.app.ui.scan

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitscan.app.data.model.WardrobeItem
import com.fitscan.app.viewmodel.ScanUiState
import com.fitscan.app.viewmodel.WardrobeUiState
import com.fitscan.app.viewmodel.WardrobeViewModel
import kotlinx.coroutines.launch

/**
 * Master scan orchestrator — handles all 4 image sources:
 *   1. Camera        → CameraScreen
 *   2. Gallery       → PickVisualMedia contract
 *   3. Product URL   → UrlInputDialog (Myntra / Amazon / Flipkart etc.)
 *   4. Image URL     → UrlInputDialog (direct link / social post)
 * All paths converge at ConfirmItemScreen → Gemini analysis → save.
 */
@Composable
fun ScanScreen(
    onBackClick: () -> Unit,
    wardrobeViewModel: WardrobeViewModel = viewModel()
) {
    val context = LocalContext.current
    val scanState by wardrobeViewModel.scanState.collectAsStateWithLifecycle()
    val uiState   by wardrobeViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // ── State machine ─────────────────────────────────────────────────────────
    var capturedBitmap  by remember { mutableStateOf<Bitmap?>(null) }
    var selectedSource  by remember { mutableStateOf<AddItemSource?>(null) }
    var showSourceSheet by remember { mutableStateOf(true) }
    var showUrlDialog   by remember { mutableStateOf(false) }
    var urlDialogTitle  by remember { mutableStateOf("Paste Product or Image Link") }

    // ── Gallery launcher ──────────────────────────────────────────────────────
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) {
            showSourceSheet = true
            return@rememberLauncherForActivityResult
        }
        val bitmap = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
        } catch (e: Exception) {
            scope.launch { snackbarHostState.showSnackbar("Couldn't load image: ${e.message}") }
            showSourceSheet = true
            return@rememberLauncherForActivityResult
        }
        capturedBitmap = bitmap
        wardrobeViewModel.analysePhoto(bitmap)
    }

    // ── Outcome handler ───────────────────────────────────────────────────────
    LaunchedEffect(uiState) {
        when (uiState) {
            is WardrobeUiState.Saved -> {
                wardrobeViewModel.resetScanState()
                wardrobeViewModel.resetUiState()
                capturedBitmap = null
                showSourceSheet = true
                onBackClick()
            }
            is WardrobeUiState.Error -> {
                val msg = (uiState as WardrobeUiState.Error).message
                val display = if (msg == "FREE_LIMIT_REACHED")
                    "You've reached the 20-item free limit. Upgrade to Pro!"
                else "Couldn't save: $msg"
                scope.launch { snackbarHostState.showSnackbar(display) }
                wardrobeViewModel.resetUiState()
            }
            else -> Unit
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        when {
            // ── Source picker (first screen always shown) ─────────────────────
            showSourceSheet && capturedBitmap == null &&
            scanState !is ScanUiState.Result &&
            scanState !is ScanUiState.Analysing -> {
                // Show camera screen underneath while sheet is visible
                CameraScreen(
                    onPhotoCaptured = { bitmap ->
                        showSourceSheet = false
                        capturedBitmap = bitmap
                        wardrobeViewModel.analysePhoto(bitmap)
                    },
                    onBackClick = onBackClick
                )
                AddItemSourceSheet(
                    onSourceSelected = { source ->
                        selectedSource = source
                        showSourceSheet = false
                        when (source) {
                            AddItemSource.CAMERA -> {
                                // Camera screen is already visible behind sheet
                            }
                            AddItemSource.GALLERY -> {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                            AddItemSource.URL -> {
                                urlDialogTitle = "Paste Product Link"
                                showUrlDialog = true
                            }
                            AddItemSource.MY_PHOTO_URL -> {
                                urlDialogTitle = "Paste Image / Social Post Link"
                                showUrlDialog = true
                            }
                        }
                    },
                    onDismiss = onBackClick
                )
            }

            // ── Camera (user chose camera and dismissed sheet) ─────────────────
            selectedSource == AddItemSource.CAMERA &&
            !showSourceSheet &&
            capturedBitmap == null &&
            scanState !is ScanUiState.Result &&
            scanState !is ScanUiState.Analysing -> {
                CameraScreen(
                    onPhotoCaptured = { bitmap ->
                        capturedBitmap = bitmap
                        wardrobeViewModel.analysePhoto(bitmap)
                    },
                    onBackClick = {
                        selectedSource = null
                        showSourceSheet = true
                    }
                )
            }

            // ── Analysing overlay ─────────────────────────────────────────────
            scanState is ScanUiState.Analysing -> {
                capturedBitmap?.let { AnalysingOverlay(bitmap = it) }
            }

            // ── Confirm screen ────────────────────────────────────────────────
            scanState is ScanUiState.Result && capturedBitmap != null -> {
                val result = scanState as ScanUiState.Result
                ConfirmItemScreen(
                    bitmap     = capturedBitmap!!,
                    scanResult = result.result,
                    isSaving   = uiState is WardrobeUiState.Loading,
                    onSave     = { item: WardrobeItem ->
                        wardrobeViewModel.saveItem(result.imageBytes, item)
                    },
                    onBackClick = {
                        wardrobeViewModel.resetScanState()
                        capturedBitmap = null
                        selectedSource = null
                        showSourceSheet = true
                    }
                )
            }
        }

        // ── URL / Product link dialog ─────────────────────────────────────────
        if (showUrlDialog) {
            UrlInputDialog(
                title         = urlDialogTitle,
                onImageFetched = { bitmap ->
                    showUrlDialog = false
                    capturedBitmap = bitmap
                    wardrobeViewModel.analysePhoto(bitmap)
                },
                onDismiss = {
                    showUrlDialog = false
                    showSourceSheet = true
                    selectedSource = null
                }
            )
        }

        // ── Snackbar (always on top) ──────────────────────────────────────────
        SnackbarHost(
            hostState = snackbarHostState,
            modifier  = Modifier.align(Alignment.BottomCenter)
        )
    }
}
