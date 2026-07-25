package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.KioskScreen
import com.example.ui.screens.ParticipantScreen
import com.example.ui.theme.SmartCheckInTheme
import com.example.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    mainViewModel: MainViewModel = viewModel(),
    kioskViewModel: KioskViewModel = viewModel(),
    studentViewModel: StudentViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val currentMode by mainViewModel.currentMode.collectAsState()
    val isDarkMode by mainViewModel.isDarkMode.collectAsState()
    val toastEvent by mainViewModel.toastEvent.collectAsState(initial = null)

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastEvent) {
        toastEvent?.let {
            snackbarHostState.showSnackbar(
                message = it.message,
                duration = SnackbarDuration.Short
            )
        }
    }

    SmartCheckInTheme(darkTheme = isDarkMode) {
        Scaffold(
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // App Brand Logo & Title
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_icon_1784982656011),
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Smart Check-in",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "60s Rotating QR Engine",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Mode Selector Pills
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                SingleModeTab(
                                    title = "Kiosk",
                                    icon = Icons.Default.Tv,
                                    isSelected = currentMode == AppMode.KIOSK,
                                    onClick = { mainViewModel.setAppMode(AppMode.KIOSK) }
                                )
                                SingleModeTab(
                                    title = "Student",
                                    icon = Icons.Default.PhoneAndroid,
                                    isSelected = currentMode == AppMode.PARTICIPANT,
                                    onClick = { mainViewModel.setAppMode(AppMode.PARTICIPANT) }
                                )
                                SingleModeTab(
                                    title = "Admin",
                                    icon = Icons.Default.AdminPanelSettings,
                                    isSelected = currentMode == AppMode.ADMIN,
                                    onClick = { mainViewModel.setAppMode(AppMode.ADMIN) }
                                )
                            }
                        }

                        // Right Utility Action (Dark Mode Toggle)
                        IconButton(onClick = { mainViewModel.toggleDarkMode() }) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Theme Toggle",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Crossfade(targetState = currentMode, label = "ModeCrossfade") { mode ->
                    when (mode) {
                        AppMode.KIOSK -> KioskScreen(viewModel = kioskViewModel)
                        AppMode.PARTICIPANT -> ParticipantScreen(
                            studentViewModel = studentViewModel,
                            kioskViewModel = kioskViewModel
                        )
                        AppMode.ADMIN -> AdminScreen(viewModel = adminViewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun SingleModeTab(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
