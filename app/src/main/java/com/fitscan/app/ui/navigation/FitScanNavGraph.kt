package com.fitscan.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.fitscan.app.ui.auth.SignInScreen
import com.fitscan.app.ui.auth.SignUpScreen
import com.fitscan.app.ui.auth.StyleQuizScreen
import com.fitscan.app.ui.auth.WelcomeScreen
import com.fitscan.app.ui.closet.ClosetScreen
import com.fitscan.app.ui.home.HomeScreen
import com.fitscan.app.ui.outfit.OutfitScreen
import com.fitscan.app.ui.profile.ProfileScreen
import com.fitscan.app.ui.scan.ScanScreen
import com.fitscan.app.viewmodel.AuthViewModel
import com.fitscan.app.viewmodel.OutfitViewModel
import com.fitscan.app.viewmodel.WardrobeViewModel

object Routes {
    const val WELCOME    = "welcome"
    const val SIGN_IN    = "sign_in"
    const val SIGN_UP    = "sign_up"
    const val STYLE_QUIZ = "style_quiz"
    const val HOME       = "home"
    const val CLOSET     = "closet"
    const val SCAN       = "scan"
    const val OUTFIT     = "outfit"
    const val PROFILE    = "profile"
}

@Composable
fun FitScanNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = viewModel(),
    wardrobeViewModel: WardrobeViewModel = viewModel(),
    outfitViewModel: OutfitViewModel = viewModel()
) {
    val startDestination = if (authViewModel.isLoggedIn) Routes.HOME else Routes.WELCOME

    NavHost(navController = navController, startDestination = startDestination) {

        // ── Auth ──────────────────────────────────────────────────────────────
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onSignInClick  = { navController.navigate(Routes.SIGN_IN) },
                onSignUpClick  = { navController.navigate(Routes.SIGN_UP) },
                onGoogleSignIn = { idToken -> authViewModel.signInWithGoogle(idToken) },
                onGuestClick   = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SIGN_IN) {
            SignInScreen(
                authViewModel = authViewModel,
                onSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onSignUpClick = { navController.navigate(Routes.SIGN_UP) },
                onBackClick   = { navController.popBackStack() }
            )
        }

        composable(Routes.SIGN_UP) {
            SignUpScreen(
                authViewModel = authViewModel,
                onSuccess = {
                    navController.navigate(Routes.STYLE_QUIZ) {
                        popUpTo(Routes.WELCOME) { inclusive = true }
                    }
                },
                onSignInClick = { navController.navigate(Routes.SIGN_IN) },
                onBackClick   = { navController.popBackStack() }
            )
        }

        composable(Routes.STYLE_QUIZ) {
            StyleQuizScreen(
                authViewModel = authViewModel,
                onComplete = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.STYLE_QUIZ) { inclusive = true }
                    }
                }
            )
        }

        // ── Main app ──────────────────────────────────────────────────────────
        composable(Routes.HOME) {
            HomeScreen(
                onScanClick    = { navController.navigate(Routes.SCAN) },
                onClosetClick  = { navController.navigate(Routes.CLOSET) },
                onProfileClick = { navController.navigate(Routes.PROFILE) },
                onOccasionClick = { navController.navigate(Routes.OUTFIT) }
            )
        }

        composable(Routes.CLOSET) {
            ClosetScreen(
                onScanClick          = { navController.navigate(Routes.SCAN) },
                onBackClick          = { navController.popBackStack() },
                wardrobeViewModel    = wardrobeViewModel
            )
        }

        composable(Routes.SCAN) {
            ScanScreen(
                onBackClick       = { navController.popBackStack() },
                wardrobeViewModel = wardrobeViewModel
            )
        }

        composable(Routes.OUTFIT) {
            OutfitScreen(
                onBackClick    = { navController.popBackStack() },
                outfitViewModel = outfitViewModel
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                authViewModel = authViewModel,
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate(Routes.WELCOME) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
