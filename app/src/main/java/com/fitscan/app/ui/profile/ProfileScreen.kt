package com.fitscan.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitscan.app.ui.theme.*
import com.fitscan.app.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onSignOut: () -> Unit,
    onBackClick: () -> Unit
) {
    val user by authViewModel.currentUser.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold,
                    color = FitScanDarkOnBackground) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, null, tint = FitScanDarkOnBackground)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = FitScanDarkBackground)
            )
        },
        containerColor = FitScanDarkBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            // Avatar
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(FitScanPrimary, FitScanSecondary))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = user?.name?.firstOrNull()?.uppercase() ?: "?",
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = androidx.compose.ui.graphics.Color.White
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = user?.name ?: "FitScan User",
                style = MaterialTheme.typography.headlineSmall,
                color = FitScanDarkOnBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = user?.email ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = FitScanDarkOnSurfaceVar
            )

            Spacer(Modifier.height(12.dp))

            // Subscription badge
            val isPro = user?.subscription == "pro"
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isPro) FitScanTertiary.copy(alpha = 0.2f)
                        else FitScanDarkSurfaceVariant
                    )
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    if (isPro) Icons.Default.Star else Icons.Default.Star,
                    contentDescription = null,
                    tint = if (isPro) FitScanTertiary else FitScanDarkOnSurfaceVar,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isPro) "Pro Member" else "Free Plan",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPro) FitScanTertiary else FitScanDarkOnSurfaceVar,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(36.dp))

            // Sign out
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = FitScanError),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, FitScanError.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.ExitToApp, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
