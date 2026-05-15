package com.fitscan.app.data.remote

import android.util.Base64
import com.fitscan.app.BuildConfig
import com.fitscan.app.data.model.GeminiScanResult
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Sends a clothing photo to Gemini 1.5 Flash Vision API and returns
 * structured garment details (type, colors, pattern, formality, tags).
 */
class GeminiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    private val apiKey = BuildConfig.GEMINI_API_KEY

    // Gemini 1.5 Flash — lightweight, fast, free tier
    private val endpoint =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey"

    /**
     * @param imageBytes JPEG/PNG bytes of the captured clothing photo
     * @param mimeType   "image/jpeg" or "image/png"
     */
    suspend fun analyzeClothing(imageBytes: ByteArray, mimeType: String = "image/jpeg"): GeminiScanResult {
        return withContext(Dispatchers.IO) {
            try {
                val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

                val prompt = """
                    Analyze this clothing item photo and return ONLY a valid JSON object with no markdown, no explanation, just JSON:
                    {
                      "type": "<one of: shirt, trouser, dress, kurta, shoes, jacket, saree, shorts, accessory>",
                      "colors": ["<color1>", "<color2>"],
                      "pattern": "<one of: solid, stripe, check, floral, graphic, plain>",
                      "formalityScore": <integer 1-5 where 1=very casual, 5=very formal>,
                      "tags": ["<tag1>", "<tag2>", "<tag3>"]
                    }
                    Tags should describe fit, fabric or style (examples: slim-fit, cotton, summer, oversized, formal).
                """.trimIndent()

                val requestBody = """
                    {
                      "contents": [{
                        "parts": [
                          {
                            "inline_data": {
                              "mime_type": "$mimeType",
                              "data": "$base64Image"
                            }
                          },
                          {
                            "text": ${gson.toJson(prompt)}
                          }
                        ]
                      }],
                      "generationConfig": {
                        "temperature": 0.1,
                        "maxOutputTokens": 256
                      }
                    }
                """.trimIndent()

                val request = Request.Builder()
                    .url(endpoint)
                    .post(requestBody.toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                val body = response.body?.string() ?: throw Exception("Empty response from Gemini")

                // Parse: candidates[0].content.parts[0].text
                val jsonResp = gson.fromJson(body, JsonObject::class.java)
                val text = jsonResp
                    .getAsJsonArray("candidates")
                    .get(0).asJsonObject
                    .getAsJsonObject("content")
                    .getAsJsonArray("parts")
                    .get(0).asJsonObject
                    .get("text").asString
                    .trim()

                // Strip any accidental markdown fences
                val cleanJson = text
                    .removePrefix("```json").removePrefix("```")
                    .removeSuffix("```").trim()

                gson.fromJson(cleanJson, GeminiScanResult::class.java)
            } catch (e: Exception) {
                // Graceful fallback — user can still edit fields manually
                GeminiScanResult(
                    type = "shirt",
                    colors = listOf("unknown"),
                    pattern = "solid",
                    formalityScore = 3,
                    tags = listOf("unidentified")
                )
            }
        }
    }
}
