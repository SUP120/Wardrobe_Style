package com.fitscan.app.ui.scan

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.fitscan.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UrlInputDialog(
    title: String = "Paste Product or Image Link",
    hint: String = "https://www.myntra.com/... or direct image URL",
    onImageFetched: (Bitmap) -> Unit,
    onDismiss: () -> Unit
) {
    var url by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(FitScanSurface)
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        color = FitScanOnBackground,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { if (!isLoading) onDismiss() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, null, tint = FitScanOnSurfaceVar)
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    "Paste a product page URL (Myntra, Amazon, Flipkart, AJIO) or a direct image link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FitScanOnSurfaceVar
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it; errorMessage = null },
                    label = { Text("Link / URL") },
                    placeholder = { Text(hint, style = MaterialTheme.typography.bodySmall) },
                    leadingIcon = {
                        Icon(Icons.Default.Link, null, tint = FitScanOnSurfaceVar)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        if (url.isNotBlank() && !isLoading) isLoading = true
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor      = FitScanPrimary,
                        unfocusedBorderColor    = FitScanOutline,
                        focusedLabelColor       = FitScanPrimary,
                        unfocusedLabelColor     = FitScanOnSurfaceVar,
                        cursorColor             = FitScanPrimary,
                        focusedTextColor        = FitScanOnBackground,
                        unfocusedTextColor      = FitScanOnSurface,
                        focusedContainerColor   = FitScanSurfaceVariant,
                        unfocusedContainerColor = FitScanSurfaceVariant
                    )
                )

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Myntra", "Amazon", "Flipkart", "AJIO").forEach { site ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(FitScanSurfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                site,
                                style = MaterialTheme.typography.labelSmall,
                                color = FitScanOnSurfaceVar
                            )
                        }
                    }
                }

                errorMessage?.let { err ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        err,
                        style = MaterialTheme.typography.bodySmall,
                        color = FitScanError,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (url.isNotBlank()) {
                            isLoading = true
                            errorMessage = null
                        }
                    },
                    enabled = url.isNotBlank() && !isLoading,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FitScanPrimary,
                        contentColor   = FitScanOnPrimary
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier  = Modifier.size(22.dp),
                            color     = FitScanOnPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Fetching image...", fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            "Fetch & Add to Closet",
                            fontWeight = FontWeight.Black,
                            fontSize   = 15.sp
                        )
                    }
                }
            }
        }
    }

    LaunchedEffect(isLoading) {
        if (!isLoading) return@LaunchedEffect
        try {
            val bitmap = fetchImageFromUrl(url.trim())
            if (bitmap != null) {
                onImageFetched(bitmap)
            } else {
                errorMessage = "Couldn't extract a clothing image from this link.\nTry a direct image URL or a different product page."
                isLoading = false
            }
        } catch (e: Exception) {
            errorMessage = "Error: ${e.message ?: "Could not fetch image"}"
            isLoading = false
        }
    }
}

// ---------------------------------------------------------------------------
// Image fetcher
// ---------------------------------------------------------------------------

private val acceptHeader = "text/html,image/webp,image/png,image/jpeg,*/*"

private val httpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(30, TimeUnit.SECONDS)
    .followRedirects(true)
    .addInterceptor { chain ->
        chain.proceed(
            chain.request().newBuilder()
                .header(
                    "User-Agent",
                    "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120 Safari/537.36"
                )
                .header("Accept", acceptHeader)
                .build()
        )
    }
    .build()

suspend fun fetchImageFromUrl(rawUrl: String): Bitmap? = withContext(Dispatchers.IO) {
    val url = rawUrl.trim()
    val response = httpClient.newCall(Request.Builder().url(url).build()).execute()
    val contentType = response.header("Content-Type") ?: ""
    val body = response.body ?: return@withContext null

    val isDirectImage = contentType.startsWith("image/") || isImageUrl(url)
    if (isDirectImage) {
        val bytes = body.bytes()
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } else {
        val html = body.string()
        val imageUrl = extractImageFromHtml(html, url) ?: return@withContext null
        fetchImageFromUrl(imageUrl)
    }
}

private fun isImageUrl(url: String): Boolean {
    val path = url.lowercase().substringBefore("?")
    return path.endsWith(".jpg") || path.endsWith(".jpeg") ||
           path.endsWith(".png") || path.endsWith(".webp") ||
           path.endsWith(".gif")
}

private fun extractImageFromHtml(html: String, pageUrl: String): String? {
    // og:image — property then content
    val ogA = Regex(
        """<meta[^>]+property=["']og:image["'][^>]+content=["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    ).find(html)?.groupValues?.get(1)
    if (!ogA.isNullOrBlank()) return resolveUrl(ogA, pageUrl)

    // og:image — content then property
    val ogB = Regex(
        """<meta[^>]+content=["']([^"']+)["'][^>]+property=["']og:image["']""",
        RegexOption.IGNORE_CASE
    ).find(html)?.groupValues?.get(1)
    if (!ogB.isNullOrBlank()) return resolveUrl(ogB, pageUrl)

    // twitter:image
    val tw = Regex(
        """<meta[^>]+name=["']twitter:image["'][^>]+content=["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    ).find(html)?.groupValues?.get(1)
    if (!tw.isNullOrBlank()) return resolveUrl(tw, pageUrl)

    // First large img src
    val img = Regex(
        """<img[^>]+src=["']([^"']+\.(?:jpg|jpeg|png|webp))["']""",
        RegexOption.IGNORE_CASE
    ).findAll(html).map { it.groupValues[1] }.firstOrNull { src ->
        val s = src.lowercase()
        !s.contains("icon") && !s.contains("logo") && !s.contains("1x1") &&
        !s.contains("pixel") && src.length > 10
    }
    if (!img.isNullOrBlank()) return resolveUrl(img, pageUrl)

    return null
}

private fun resolveUrl(imageUrl: String, pageUrl: String): String = when {
    imageUrl.startsWith("http") -> imageUrl
    imageUrl.startsWith("//")   -> "https:$imageUrl"
    imageUrl.startsWith("/")    -> {
        val base = Regex("^(https?://[^/]+)").find(pageUrl)?.groupValues?.get(1) ?: ""
        base + imageUrl
    }
    else -> imageUrl
}
