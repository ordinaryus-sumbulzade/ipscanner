package com.scanip.networkscanner.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scanip.networkscanner.IpInfo
import com.scanip.networkscanner.NetworkScannerViewModel
import com.scanip.networkscanner.ScanState

val ActiveCellBg = Color(0xFF1B5E20)
val ActiveCellBorder = Color(0xFF69F0AE)
val InactiveCellBg = Color(0x662C2C2C)
val InactiveCellBorder = Color(0xFFAAAAAA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScannerScreen(viewModel: NetworkScannerViewModel, onNavigateBack: () -> Unit) {
    val state by viewModel.uiState.collectAsState()
    var selectedIp by remember { mutableStateOf<IpInfo?>(null) }
    var showEmptyWarning by remember { mutableStateOf(false) }

    val gradientBrush = Brush.verticalGradient(
        colors = listOf(DeepPurple, BrightBlue),
        startY = 0f,
        endY = Float.POSITIVE_INFINITY
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tarama Sonuçları", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { 
                        viewModel.resetScan()
                        onNavigateBack() 
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Geri", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent,
        modifier = Modifier.background(brush = gradientBrush)
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (state is ScanState.Completed) {
                val results = (state as ScanState.Completed).results
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 64.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(results) { ipInfo ->
                        IpGridCell(ipInfo = ipInfo) {
                            if (ipInfo.isActive) {
                                selectedIp = ipInfo
                            } else {
                                showEmptyWarning = true
                            }
                        }
                    }
                }
            }
        }
    }

    selectedIp?.let { ip ->
        var openPorts by remember { mutableStateOf<List<Int>?>(null) }
        var isScanningPorts by remember { mutableStateOf(true) }

        LaunchedEffect(ip.ipAddress) {
            isScanningPorts = true
            openPorts = viewModel.checkOpenPorts(ip.ipAddress)
            isScanningPorts = false
        }

        AlertDialog(
            onDismissRequest = { selectedIp = null },
            title = {
                Text(text = "Cihaz Detayları", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text("IP Adresi: ${ip.ipAddress}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text("Hostname: ${ip.hostname ?: "Bulunamadı"}", color = Color.LightGray)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text("Ping (ms): ${ip.pingTimeMs ?: "Bilinmiyor"}", color = Color.LightGray)
                    Spacer(modifier = Modifier.height(4.dp))

                    Text("MAC Adresi: ${ip.macAddress ?: "Gizli / Bulunamadı"}", color = Color.LightGray)
                    Spacer(modifier = Modifier.height(4.dp))

                    if (ip.deviceVendor != null) {
                        Text("Üretici: ${ip.deviceVendor}", color = ActiveCellBorder, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp))
                    Text("Açık Portlar (Yaygın):", color = Color.White, fontWeight = FontWeight.Medium)
                    
                    if (isScanningPorts) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                            CircularProgressIndicator(color = AccentPurple, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Taranıyor...", color = Color.LightGray, fontSize = 14.sp)
                        }
                    } else {
                        if (openPorts.isNullOrEmpty()) {
                            Text("Açık port bulunamadı.", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                        } else {
                            Text(openPorts!!.joinToString(", "), color = ActiveCellBorder, fontSize = 15.sp, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedIp = null }) {
                    Text("Kapat", color = ActiveCellBorder, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = DeepPurple
        )
    }

    if (showEmptyWarning) {
        AlertDialog(
            onDismissRequest = { showEmptyWarning = false },
            title = { Text("Hata", color = Color.White) },
            text = { Text("Bu IP adresinde çalışan (aktif) cihaz bulunamadı.", color = Color.LightGray) },
            confirmButton = {
                TextButton(onClick = { showEmptyWarning = false }) {
                    Text("Tamam", color = AccentPurple)
                }
            },
            containerColor = DeepPurple
        )
    }
}

@Composable
fun IpGridCell(ipInfo: IpInfo, onClick: () -> Unit) {
    // Nabız atma animasyonu (sadece aktif olanlar icin)
    val infiniteTransition = rememberInfiniteTransition()
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = if (ipInfo.isActive) 0.6f else 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )

    val bgColor = if (ipInfo.isActive) ActiveCellBg else InactiveCellBg
    val borderColor = if (ipInfo.isActive) ActiveCellBorder.copy(alpha = alphaAnim) else InactiveCellBorder

    Card(
        modifier = Modifier
            .aspectRatio(1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(if (ipInfo.isActive) 3.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (ipInfo.isActive) 8.dp else 0.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Text(
                text = ipInfo.lastDigit.toString(),
                color = if (ipInfo.isActive) Color.White else Color.Gray,
                fontSize = 20.sp,
                fontWeight = if (ipInfo.isActive) FontWeight.ExtraBold else FontWeight.Normal
            )
        }
    }
}
