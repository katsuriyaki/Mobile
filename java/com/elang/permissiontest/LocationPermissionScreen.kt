package com.elang.permissiontest

import android.Manifest
import android.location.Location
import android.widget.Toast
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
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import com.elang.permissiontest.ui.theme.PermissionTestTheme

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LocationPermissionScreen() {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val locationUtils = remember { LocationUtils(context) }

    var currentLocation by remember { mutableStateOf<Location?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var showManualInput by remember { mutableStateOf(false) }
    var manualAddress by remember { mutableStateOf("") }
    var savedAddress by remember { mutableStateOf<String?>(null) }

    val locationPermissionsState = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Izin Lokasi",
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                ),
                actions = {
                    TextButton(
                        onClick = {
                            showManualInput = !showManualInput
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
                    ) {
                        if (showManualInput) {
                            Icon(
                                painter = painterResource(id = R.drawable.my_location),
                                modifier = Modifier.size(20.dp),
                                contentDescription = "Kembali ke deteksi otomatis"
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.edit),
                                modifier = Modifier.size(24.dp),
                                contentDescription = "Masukkan alamat manual"
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showManualInput) "Deteksi Otomatis" else "Input Manual"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when {
                locationPermissionsState.allPermissionsGranted && !showManualInput -> {
                    Icon(
                        painter = painterResource(id = R.drawable.check_circle),
                        contentDescription = "Izin lokasi diberikan",
                        modifier = Modifier.size(80.dp),
                        tint = Color(0xFF4CAF50)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Akses Lokasi Diberikan!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Aplikasi sekarang dapat menampilkan restoran terdekat dan melacak pengiriman Anda",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                isLoading = true
                                val location = locationUtils.getCurrentLocation()
                                isLoading = false

                                if (location != null) {
                                    currentLocation = location
                                    Toast.makeText(
                                        context,
                                        "Lokasi terdeteksi: ${location.latitude}, ${location.longitude}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Gagal mendapatkan lokasi. Nyalakan GPS atau gunakan input manual.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    showManualInput = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.my_location),
                                modifier = Modifier.size(20.dp),
                                contentDescription = "Deteksi lokasi saya"
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isLoading) "Mendapatkan Lokasi..." else "Cari Restoran Terdekat"
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = { showManualInput = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.edit),
                            modifier = Modifier.size(20.dp),
                            contentDescription = "Masukkan alamat manual"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Masukkan Alamat Secara Manual")
                    }

                    if (currentLocation != null) {
                        Spacer(modifier = Modifier.height(16.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.location_on),
                                        contentDescription = "Lokasi",
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Lokasi Saat Ini:",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = "Latitude: ${currentLocation?.latitude ?: 0.0}")
                                Text(text = "Longitude: ${currentLocation?.longitude ?: 0.0}")
                            }
                        }
                    }
                }

                locationPermissionsState.allPermissionsGranted && showManualInput -> {
                    ManualAddressInput(
                        manualAddress = manualAddress,
                        onAddressChange = { manualAddress = it },
                        onSaveAddress = {
                            if (manualAddress.isNotBlank()) {
                                savedAddress = manualAddress
                                Toast.makeText(
                                    context,
                                    "Alamat tersimpan: $manualAddress",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "Silakan masukkan alamat terlebih dahulu",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onBackToAutoDetect = { showManualInput = false }
                    )
                }

                locationPermissionsState.shouldShowRationale -> {
                    PermissionRationaleScreen(
                        onRequestPermission = { locationPermissionsState.launchMultiplePermissionRequest() },
                        onUseManualInput = { showManualInput = true }
                    )
                }

                else -> {
                    PermissionDeniedPermanentScreen(
                        onOpenSettings = { PermissionUtils.openAppSettings(context) },
                        onUseManualInput = { showManualInput = true }
                    )
                }
            }

            if (showManualInput && !locationPermissionsState.allPermissionsGranted) {
                Spacer(modifier = Modifier.height(16.dp))
                ManualAddressInput(
                    manualAddress = manualAddress,
                    onAddressChange = { manualAddress = it },
                    onSaveAddress = {
                        if (manualAddress.isNotBlank()) {
                            savedAddress = manualAddress
                            Toast.makeText(
                                context,
                                "Alamat tersimpan: $manualAddress",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Silakan masukkan alamat terlebih dahulu",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onBackToAutoDetect = {
                        if (locationPermissionsState.shouldShowRationale) {
                            showManualInput = false
                        }
                    }
                )
            }

            if (savedAddress != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.check_circle),
                            tint = Color(0xFF4CAF50),
                            contentDescription = "Tersimpan"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Alamat Tersimpan:",
                                fontWeight = FontWeight.Bold,
                                fontSize = MaterialTheme.typography.labelSmall.fontSize
                            )
                            Text(
                                text = savedAddress!!,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PermissionRationaleScreen(
    onRequestPermission: () -> Unit,
    onUseManualInput: () -> Unit
) {
    Icon(
        painter = painterResource(id = R.drawable.info),
        contentDescription = "Informasi",
        modifier = Modifier.size(80.dp),
        tint = Color(0xFFFF9800)
    )

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = "Izin Lokasi Diperlukan",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold
    )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Mengapa kami membutuhkan akses lokasi:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "- Menampilkan restoran di sekitar Anda")
                Text(text = "- Menghitung waktu pengiriman")
                Text(text = "- Melacak pesanan Anda secara real-time")
                Text(text = "- Memastikan driver sampai ke alamat yang benar")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Berikan Izin Lokasi")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onUseManualInput,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.edit),
                contentDescription = "Input manual"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Masukkan Alamat Secara Manual")
        }
    }

@Composable
fun PermissionDeniedPermanentScreen(
        onOpenSettings: () -> Unit,
        onUseManualInput: () -> Unit
    ) {
        Icon(
            painter = painterResource(id = R.drawable.location_off),
            contentDescription = "Izin lokasi ditolak",
            modifier = Modifier.size(80.dp),
            tint = Color.Red
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Akses Lokasi Ditolak",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color.Red
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Anda telah menolak izin lokasi secara permanen.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
        ) {
            Text(
                text = "Jangan khawatir! Anda tetap dapat menggunakan aplikasi dengan memasukkan alamat secara manual, atau mengaktifkan izin lokasi di pengaturan.",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onOpenSettings,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.settings),
                contentDescription = "Pengaturan"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Buka Pengaturan")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onUseManualInput,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                painter = painterResource(id = R.drawable.edit),
                contentDescription = "Input manual"
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Masukkan Alamat Secara Manual")
        }
    }

@Composable
    fun ManualAddressInput(
        manualAddress: String,
        onAddressChange: (String) -> Unit,
        onSaveAddress: () -> Unit,
        onBackToAutoDetect: () -> Unit
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.edit),
                        contentDescription = "Input manual",
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Masukkan Alamat Anda Secara Manual",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Tenang saja! Anda tetap dapat menemukan restoran dengan memasukkan alamat Anda",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = manualAddress,
                    onValueChange = onAddressChange,
                    label = { Text("Alamat Anda") },
                    placeholder = { Text("Contoh: Jalan Sudirman No. 123, Jakarta") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 3
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSaveAddress,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.save),
                            modifier = Modifier.size(20.dp),
                            tint = Color.White,
                            contentDescription = "Simpan"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Simpan Alamat")
                    }

                    OutlinedButton(
                        onClick = onBackToAutoDetect,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.my_location),
                            modifier = Modifier.size(20.dp),
                            contentDescription = "Deteksi otomatis"
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Deteksi Otomatis")
                           }
                }
            }
        }
    }

@Preview(
    name = "Izin Diberikan - Mode Auto Deteksi",
    showBackground = true,
    backgroundColor = 0xFFFFFFFF
)
@Composable
fun PreviewLocationPermissionScreenGranted() {
    PermissionTestTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.check_circle),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = Color(0xFF4CAF50)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Akses Lokasi Diberikan",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cari Restoran Terdekat")
                }
            }
        }
    }
}

@Preview(
    name = "Penjelasan Izin - Rationale",
    showBackground = true,
    backgroundColor = 0xFFFFFFFF
)
@Composable
fun PreviewPermissionRationaleScreen() {
    PermissionTestTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.info),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                    tint = Color(0xFFFF9800)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Izin Lokasi Diperlukan",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Mengapa kami membutuhkan akses lokasi:",
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "- Menampilkan restoran di sekitar Anda")
                        Text(text = "- Menghitung waktu pengiriman")
                        Text(text = "- Melacak pesanan Anda")
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Berikan Izin Lokasi")
                }
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {},
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Masukkan Alamat Manual")
                }
            }
        }
    }
}

@Preview(
    name = "Form Input Alamat Manual",
    showBackground = true,
    backgroundColor = 0xFFFFFFFF
)
@Composable
fun PreviewManualAddressInput() {
    PermissionTestTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Masukkan Alamat Anda",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Anda tetap dapat menggunakan aplikasi dengan alamat manual.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = "",
                            onValueChange = {},
                            label = { Text("Alamat Anda") },
                            placeholder = { Text("Contoh: Jalan Sudirman No. 123") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Simpan")
                            }
                            OutlinedButton(
                                onClick = {},
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Deteksi Otomatis")
                            }
                        }
                    }
                }
            }
        }
    }
}