package com.fitscan.app.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fitscan.app.data.model.StylePreferences
import com.fitscan.app.ui.theme.*
import com.fitscan.app.viewmodel.AuthViewModel

@Composable
fun StyleQuizScreen(
    authViewModel: AuthViewModel,
    onComplete: () -> Unit
) {
    var step by remember { mutableStateOf(0) }

    // Q1: occasions (multi-select)
    val allOccasions = listOf("Work 💼", "Date 💕", "Casual 😎", "Gym 🏋️")
    val selectedOccasions = remember { mutableStateListOf<String>() }

    // Q2: colour palette (single-select)
    var selectedPalette by remember { mutableStateOf("") }

    // Q3: formality comfort (single-select)
    var selectedFormality by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(FitScanDarkBackground, FitScanDarkSurface)))
            .padding(horizontal = 28.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(Modifier.height(60.dp))

            // Progress dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(3) { i ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(6.dp)
                            .width(if (i == step) 32.dp else 12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (i <= step) FitScanPrimary else FitScanDarkOutline)
                    )
                }
            }

            Spacer(Modifier.height(40.dp))

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (slideInHorizontally { it } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it } + fadeOut())
                },
                label = "quiz_step"
            ) { currentStep ->
                when (currentStep) {
                    0 -> QuizStep1(
                        allOccasions = allOccasions,
                        selected = selectedOccasions,
                        onToggle = { occasion ->
                            if (occasion in selectedOccasions) selectedOccasions.remove(occasion)
                            else selectedOccasions.add(occasion)
                        }
                    )
                    1 -> QuizStep2(
                        selected = selectedPalette,
                        onSelect = { selectedPalette = it }
                    )
                    2 -> QuizStep3(
                        selected = selectedFormality,
                        onSelect = { selectedFormality = it }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = FitScanPrimaryDark),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, FitScanDarkOutline)
                    ) { Text("Back") }
                }

                Button(
                    onClick = {
                        if (step < 2) {
                            step++
                        } else {
                            val prefs = StylePreferences(
                                preferredOccasions = selectedOccasions.map {
                                    it.substringBefore(" ") // strip emoji
                                },
                                colourPalette = selectedPalette,
                                formalityComfort = selectedFormality
                            )
                            authViewModel.saveStylePreferences(prefs)
                            onComplete()
                        }
                    },
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FitScanPrimary)
                ) {
                    Text(if (step < 2) "Next →" else "Done ✓",
                        style = MaterialTheme.typography.labelLarge)
                }
            }

            // Skip
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                contentAlignment = Alignment.Center) {
                TextButton(onClick = onComplete) {
                    Text("Skip for now", color = FitScanDarkOnSurfaceVar,
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun QuizStep1(
    allOccasions: List<String>,
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    Column {
        Text("What occasions do you\ndress for?",
            style = MaterialTheme.typography.headlineSmall,
            color = FitScanDarkOnBackground,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Select all that apply",
            style = MaterialTheme.typography.bodyMedium,
            color = FitScanDarkOnSurfaceVar)
        Spacer(Modifier.height(32.dp))

        allOccasions.forEach { occasion ->
            val isSelected = occasion in selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) FitScanPrimary.copy(alpha = 0.2f)
                        else FitScanDarkSurfaceVariant.copy(alpha = 0.6f)
                    )
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) FitScanPrimary else FitScanDarkOutline,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { onToggle(occasion) }
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(occasion, fontSize = 20.sp)
                Spacer(Modifier.width(14.dp))
                Text(
                    text = occasion.substringAfter(" "),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) FitScanPrimaryDark else FitScanDarkOnSurface
                )
                Spacer(Modifier.weight(1f))
                if (isSelected) {
                    Text("✓", color = FitScanPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun QuizStep2(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        Triple("cool", "Cool Tones 🩵", "Blues, greys, blacks"),
        Triple("warm", "Warm Tones 🧡", "Reds, yellows, browns"),
        Triple("neutral", "Neutrals 🤍", "White, beige, cream"),
        Triple("bold", "Bold Colours 🌈", "Bright, statement pieces")
    )
    Column {
        Text("What's your colour\npalette?",
            style = MaterialTheme.typography.headlineSmall,
            color = FitScanDarkOnBackground,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Pick the one that feels most like you",
            style = MaterialTheme.typography.bodyMedium,
            color = FitScanDarkOnSurfaceVar)
        Spacer(Modifier.height(32.dp))

        options.forEach { (key, label, desc) ->
            val isSelected = selected == key
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) FitScanPrimary.copy(alpha = 0.2f)
                        else FitScanDarkSurfaceVariant.copy(alpha = 0.6f)
                    )
                    .border(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) FitScanPrimary else FitScanDarkOutline,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelect(key) }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) FitScanPrimaryDark else FitScanDarkOnSurface,
                    fontWeight = FontWeight.SemiBold)
                Text(desc, style = MaterialTheme.typography.bodySmall,
                    color = FitScanDarkOnSurfaceVar)
            }
        }
    }
}

@Composable
private fun QuizStep3(selected: String, onSelect: (String) -> Unit) {
    val options = listOf(
        Triple("casual", "Casual Always 😎", "Jeans, tees, sneakers. Comfort first."),
        Triple("mix", "I Mix It Up 🎭", "Depends on the day — I like both."),
        Triple("formal", "Formal Often 👔", "I like looking put-together.")
    )
    Column {
        Text("How formal do you\nlike to dress?",
            style = MaterialTheme.typography.headlineSmall,
            color = FitScanDarkOnBackground,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("This helps us suggest better outfits",
            style = MaterialTheme.typography.bodyMedium,
            color = FitScanDarkOnSurfaceVar)
        Spacer(Modifier.height(32.dp))

        options.forEach { (key, label, desc) ->
            val isSelected = selected == key
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isSelected) FitScanPrimary.copy(alpha = 0.2f)
                        else FitScanDarkSurfaceVariant.copy(alpha = 0.6f)
                    )
                    .border(
                        if (isSelected) 2.dp else 1.dp,
                        if (isSelected) FitScanPrimary else FitScanDarkOutline,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelect(key) }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Text(label, style = MaterialTheme.typography.titleMedium,
                    color = if (isSelected) FitScanPrimaryDark else FitScanDarkOnSurface,
                    fontWeight = FontWeight.SemiBold)
                Text(desc, style = MaterialTheme.typography.bodySmall,
                    color = FitScanDarkOnSurfaceVar)
            }
        }
    }
}
