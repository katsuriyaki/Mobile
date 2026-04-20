package com.elang.permissiontest

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.elang.permissiontest.ui.theme.PermissionTestTheme

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            PermissionDashboardScreen(navController)
        }

        composable("camera_permission") {
            CameraPermissionScreen()
        }

        composable("location_permission") {
            LocationPermissionScreen()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppNavigationPreview() {
    PermissionTestTheme() {
        AppNavigation()
    }
}