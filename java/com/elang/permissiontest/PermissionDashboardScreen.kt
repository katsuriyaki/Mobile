package com.elang.permissiontest

import android.Manifest
import android.location.Location
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.elang.permissiontest.ui.theme.PermissionTestTheme
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

data class PermissionItem(
    val name: String,
    val description: String,
    val icon: Int,
    val permission: String,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionDashboardScreen(navController: NavController) {
    val permissions = listOf(
        PermissionItem(
            name = "Kamera",
            description = "Mengambil foto makanan untuk ulasan",
            icon = R.drawable.camera,
            permission = Manifest.permission.CAMERA,
            route = "camera_permission"
        ),
        PermissionItem(
            name = "Lokasi",
            description = "Mencari restoran terdekat di sekitar Anda",
            icon = R.drawable.location_on,
            permission = Manifest.permission.ACCESS_FINE_LOCATION,
            route = "location_permission"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dasbor Izin", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                "Izin Aplikasi",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Kelola izin perangkat untuk mengaktifkan fitur-fitur utama aplikasi Food Delivery.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(24.dp))

            permissions.forEach { permItem ->
                PermissionCard(
                    permission = permItem,
                    onClick = { navController.navigate(permItem.route) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun PermissionCard(
    permission: PermissionItem,
    onClick: () -> Unit
) {
    val permissionState = rememberPermissionState(permission.permission)
    val isGranted = permissionState.status.isGranted

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isGranted) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = if (isGranted) Color(0xFF4CAF50) else Color.LightGray,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = permission.icon),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    permission.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    permission.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (isGranted) Color(0xFF4CAF50) else Color(0xFFFF9800)
            ) {
                Text(
                    if (isGranted) "Aktif" else "Belum Aktif",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PermissionDashboardScreenPreview() {
    PermissionTestTheme() {
        val navController = androidx.navigation.compose.rememberNavController()
        PermissionDashboardScreen(navController = navController)
    }
}

@Preview(showBackground = true, name = "Preview Kartu Izin")
@Composable
fun PermissionCardPreview() {
    PermissionTestTheme() {
        val dummyPermission = PermissionItem(
            name = "Kamera",
            description = "Mengambil foto makanan untuk ulasan",
            icon = R.drawable.camera,
            permission = Manifest.permission.CAMERA,
            route = "camera_route"
        )
        Box(modifier = Modifier.padding(16.dp)) {
            PermissionCard(
                permission = dummyPermission,
                onClick = { }
            )
        }
    }
}