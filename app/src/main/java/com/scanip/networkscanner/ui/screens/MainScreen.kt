package com.scanip.networkscanner.ui.screens

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.scanip.networkscanner.NetworkScannerViewModel
import com.scanip.networkscanner.ScanState

val DeepPurple = Color(0xFF1F0A33)
val BrightBlue = Color(0xFF0D47A1)
val AccentPurple = Color(0xFF7E57C2)
val TransparentProgressBackground = Color(0x33FFFFFF)

@Composable
fun MainScreen(viewModel: NetworkScannerViewModel, onNavigateToScanner: () -> Unit) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    val deviceIp by viewModel.deviceIp.collectAsState()
    val subnet by viewModel.subnet.collectAsState()
    val wifiSsid by viewModel.wifiSsid.collectAsState()

    // İzin İsteme Mekanizması
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Izinler verildikten veya reddedildikten sonra network dinlemeye basla
        // Reddedilse bile calismasi icin dinlemeyi baslatiyoruz (sadece <unknown> yazar)
        viewModel.startNetworkListening(context)
        // Izin verildigi an anlik veriyi tazeleyerek "Bagli Degil" yazisini ucuruyoruz
        viewModel.refreshNetworkInfo(context)
    }

    // Ekran baslangicinda network bilgilerini cek ve yetki iste
    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    // Tarama bittiginde otomatik yonlendir
    LaunchedEffect(state) {
        if (state is ScanState.Completed) {
            onNavigateToScanner()
        }
    }

    // Modern arkaplan gradyani
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(DeepPurple, BrightBlue),
        startY = 0f,
        endY = Float.POSITIVE_INFINITY
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradientBrush),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 80.dp)
        ) {
            // Ust kisim network bilgileri
            NetworkInfoBanner(label = "Bağlı Ağ", value = wifiSsid)
            Spacer(modifier = Modifier.height(16.dp))
            NetworkInfoBanner(label = "Sizin IP'niz", value = deviceIp)
            Spacer(modifier = Modifier.height(16.dp))
            NetworkInfoBanner(label = "Yerel IP", value = subnet)

            Spacer(modifier = Modifier.weight(1f))

            // Ortalanmis Buyuk Buton ve Animasyonu
            val isScanning = state is ScanState.Scanning
            ScannerButton(
                isScanning = isScanning,
                onScanClick = { viewModel.startScan() }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Eger taranıyorsa yuzde ve metin gosterimi
            if (state is ScanState.Scanning) {
                val scanDetails = state as ScanState.Scanning
                ScanningDetails(details = scanDetails)
            }

            Spacer(modifier = Modifier.weight(1.5f))
        }
    }
}

@Composable
fun NetworkInfoBanner(label: String, value: String) {
    Surface(
        color = Color(0x22FFFFFF),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.padding(horizontal = 32.dp).fillMaxWidth(0.85f)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            Text(text = label, color = Color.LightGray, fontSize = 12.sp)
            Text(text = value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScannerButton(isScanning: Boolean, onScanClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && !isScanning) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ButtonScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "InfiniteAnimations")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isScanning) 1.05f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RotationAngle"
    )
    
    val fastRotationAngle by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isScanning) 2000 else 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "FastRotationAngle"
    )

    val buttonGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF3D7AF5), Color(0xFFAD3EF3))
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(200.dp)
            .scale(scale * pulseScale)
            .drawBehind {
                val center = center
                val radius = size.minDimension / 2.2f

                // Draw Chaotic Rings
                rotate(rotationAngle) {
                    drawCircle(
                        color = Color(0x6600E5FF),
                        radius = radius * 1.05f,
                        center = androidx.compose.ui.geometry.Offset(center.x - 5f, center.y + 10f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xAA7E57C2),
                        radius = radius * 1.08f,
                        center = androidx.compose.ui.geometry.Offset(center.x + 8f, center.y - 5f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFD500F9),
                        radius = radius * 1.12f,
                        center = androidx.compose.ui.geometry.Offset(center.x, center.y),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 0.5.dp.toPx())
                    )
                }

                rotate(fastRotationAngle) {
                    drawCircle(
                        color = Color(0x44FFFFFF),
                        radius = radius * 1.15f,
                        center = androidx.compose.ui.geometry.Offset(center.x - 2f, center.y - 2f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 3.dp.toPx()
                        )
                    )
                }

                // Inner Glow/Shadow
                drawCircle(
                    color = Color(0x40000000), // Drop shadow effect
                    radius = radius,
                    center = androidx.compose.ui.geometry.Offset(center.x, center.y + 12f)
                )
            }
            .padding(16.dp)
            .clip(CircleShape)
            .background(brush = buttonGradient)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onScanClick
            )
    ) {
        androidx.compose.animation.AnimatedContent(
            targetState = isScanning,
            transitionSpec = {
                (androidx.compose.animation.fadeIn(animationSpec = tween(400)) + 
                 androidx.compose.animation.scaleIn(initialScale = 0.8f)) togetherWith
                (androidx.compose.animation.fadeOut(animationSpec = tween(200)) + 
                 androidx.compose.animation.scaleOut(targetScale = 0.8f))
            },
            label = "ContentCrossfade"
        ) { scanning ->
            if (scanning) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Search,
                        contentDescription = "Taranıyor",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "TARANIYOR",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                }
            } else {
                Text(
                    text = "Tara",
                    color = Color.White,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color(0x80000000),
                            offset = androidx.compose.ui.geometry.Offset(2f, 4f),
                            blurRadius = 8f
                        )
                    )
                )
            }
        }
    }
}

@Composable
fun ScanningDetails(details: ScanState.Scanning) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "%${details.progressPercentage.toInt()}",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = details.progressText,
            fontSize = 14.sp,
            color = Color.LightGray
        )
    }
}
