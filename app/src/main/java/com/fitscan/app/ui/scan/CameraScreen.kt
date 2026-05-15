package com.fitscan.app.ui.scan

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack

import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.fitscan.app.ui.theme.*
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(
    onPhotoCaptured: (Bitmap) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPermission) {
        // Permission denied UI
        Box(
            Modifier.fillMaxSize().background(FitScanDarkBackground),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)) {
                Text("📷", fontSize = 56.sp)
                Spacer(Modifier.height(16.dp))
                Text("Camera Permission Required",
                    style = MaterialTheme.typography.headlineSmall,
                    color = FitScanDarkOnBackground, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("FitScan needs camera access to scan your clothing items.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FitScanDarkOnSurfaceVar, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitScanPrimary)) {
                    Text("Grant Permission")
                }
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onBackClick) {
                    Text("Go Back", color = FitScanDarkOnSurfaceVar)
                }
            }
        }
        return
    }

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var flashEnabled by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }

    // Scanning line animation
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing),
            RepeatMode.Reverse),
        label = "scan_line"
    )

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // ─── Camera preview ───────────────────────────────────────────────────
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                cameraProviderFuture.addListener({
                    val provider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                    val capture = ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()
                    imageCapture = capture
                    try {
                        provider.unbindAll()
                        provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview, capture
                        )
                    } catch (e: Exception) { e.printStackTrace() }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // ─── Guide overlay ────────────────────────────────────────────────────
        Box(modifier = Modifier.fillMaxSize()) {
            // Dimmed corners
            Box(modifier = Modifier.fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f)))

            // Transparent guide frame
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(width = 280.dp, height = 340.dp)
                    .background(Color.Transparent)
                    .border(2.dp, FitScanPrimary.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
            ) {
                // Animated scan line inside the frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.TopStart)
                        .offset(y = (340.dp * scanLineY))
                        .background(
                            GradientStart.copy(alpha = 0.8f),
                            RoundedCornerShape(1.dp)
                        )
                )
            }

            // Corner brackets
            val cornerSize = 24.dp
            val cornerThickness = 3.dp
            val bracketColor = FitScanPrimary

            // top-left
            Box(Modifier.align(Alignment.Center).size(width = 280.dp, height = 340.dp)) {
                Box(Modifier.size(cornerSize, cornerThickness).align(Alignment.TopStart)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
                Box(Modifier.size(cornerThickness, cornerSize).align(Alignment.TopStart)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
                // top-right
                Box(Modifier.size(cornerSize, cornerThickness).align(Alignment.TopEnd)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
                Box(Modifier.size(cornerThickness, cornerSize).align(Alignment.TopEnd)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
                // bottom-left
                Box(Modifier.size(cornerSize, cornerThickness).align(Alignment.BottomStart)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
                Box(Modifier.size(cornerThickness, cornerSize).align(Alignment.BottomStart)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
                // bottom-right
                Box(Modifier.size(cornerSize, cornerThickness).align(Alignment.BottomEnd)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
                Box(Modifier.size(cornerThickness, cornerSize).align(Alignment.BottomEnd)
                    .background(bracketColor, RoundedCornerShape(1.dp)))
            }

            // Instruction text above frame
            Text(
                text = "Place clothing item inside the frame",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .align(Alignment.Center)
                    .offset(y = (-200).dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        // ─── Top bar ──────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            Text("Scan Clothing", style = MaterialTheme.typography.titleMedium,
                color = Color.White, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = {
                flashEnabled = !flashEnabled
                imageCapture?.flashMode = if (flashEnabled) ImageCapture.FLASH_MODE_ON
                else ImageCapture.FLASH_MODE_OFF
            }) {
                Icon(
                    if (flashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    null, tint = Color.White
                )
            }
        }

        // ─── Capture button ───────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 48.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(visible = isCapturing,
                enter = fadeIn(), exit = fadeOut()) {
                CircularProgressIndicator(modifier = Modifier.size(64.dp),
                    color = FitScanPrimary, strokeWidth = 3.dp)
            }

            AnimatedVisibility(visible = !isCapturing,
                enter = fadeIn(), exit = fadeOut()) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(3.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = {
                            isCapturing = true
                            val executor = Executors.newSingleThreadExecutor()
                            imageCapture?.takePicture(
                                executor,
                                object : ImageCapture.OnImageCapturedCallback() {
                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        val buffer = image.planes[0].buffer
                                        val bytes = ByteArray(buffer.remaining())
                                        buffer.get(bytes)
                                        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                        // Fix rotation
                                        val matrix = Matrix().apply {
                                            postRotate(image.imageInfo.rotationDegrees.toFloat())
                                        }
                                        val rotated = Bitmap.createBitmap(
                                            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
                                        )
                                        image.close()
                                        onPhotoCaptured(rotated)
                                    }
                                    override fun onError(exc: ImageCaptureException) {
                                        isCapturing = false
                                    }
                                }
                            )
                        },
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(
                            Modifier.size(52.dp).clip(CircleShape)
                                .background(Color.White)
                        )
                    }
                }
            }
        }
    }
}
