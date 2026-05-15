package com.fitscan.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fitscan.app.ui.common.DotGridBackground
import com.fitscan.app.ui.theme.*
import com.fitscan.app.viewmodel.AuthUiState
import com.fitscan.app.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignInScreen(
    authViewModel: AuthViewModel,
    onSuccess: () -> Unit,
    onSignUpClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val uiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            authViewModel.resetState(); onSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FitScanBackground)
    ) {
        DotGridBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(52.dp))

            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.Default.ArrowBack, null, tint = FitScanOnBackground)
                }
            }

            Spacer(Modifier.height(20.dp))

            // Mixed-weight headline
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = FitScanOnSurfaceVar)) { append("Welcome\n") }
                    withStyle(SpanStyle(fontWeight = FontWeight.Black, color = FitScanOnBackground)) { append("back 👋") }
                },
                fontSize = 36.sp, lineHeight = 44.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Text("Sign in to your FitScan account",
                style = MaterialTheme.typography.bodyMedium,
                color = FitScanOnSurfaceVar,
                modifier = Modifier.fillMaxWidth())

            Spacer(Modifier.height(36.dp))

            NeoTextField(
                value = email, onValueChange = { email = it }, label = "Email address",
                leadingIcon = { Icon(Icons.Default.Email, null, tint = FitScanOnSurfaceVar) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
            )
            Spacer(Modifier.height(14.dp))
            NeoTextField(
                value = password, onValueChange = { password = it }, label = "Password",
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = FitScanOnSurfaceVar) },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            null, tint = FitScanOnSurfaceVar)
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); authViewModel.signInWithEmail(email, password) })
            )

            if (uiState is AuthUiState.Error) {
                Spacer(Modifier.height(12.dp))
                Text((uiState as AuthUiState.Error).message,
                    color = FitScanError, style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center)
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = { authViewModel.signInWithEmail(email, password) },
                enabled = uiState !is AuthUiState.Loading,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FitScanPrimary, contentColor = FitScanOnPrimary)
            ) {
                if (uiState is AuthUiState.Loading)
                    CircularProgressIndicator(Modifier.size(22.dp), color = FitScanOnPrimary, strokeWidth = 2.dp)
                else
                    Text("Sign In", fontWeight = FontWeight.Black, fontSize = 16.sp)
            }

            Spacer(Modifier.height(22.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Don't have an account? ", color = FitScanOnSurfaceVar,
                    style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onSignUpClick) {
                    Text("Sign Up", color = FitScanPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ─── Shared neo text field ─────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NeoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = leadingIcon, trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor      = FitScanPrimary,
            unfocusedBorderColor    = FitScanOutline,
            focusedLabelColor       = FitScanPrimary,
            unfocusedLabelColor     = FitScanOnSurfaceVar,
            cursorColor             = FitScanPrimary,
            focusedTextColor        = FitScanOnBackground,
            unfocusedTextColor      = FitScanOnSurface,
            focusedContainerColor   = FitScanSurfaceVariant,
            unfocusedContainerColor = FitScanSurface
        )
    )
}

/** Alias kept for backward compatibility */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitScanTextField(
    value: String, onValueChange: (String) -> Unit, label: String,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) = NeoTextField(value, onValueChange, label, leadingIcon, trailingIcon,
    visualTransformation, keyboardOptions, keyboardActions)
