package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserPrivacySettingsScreen(
    navController: NavController
) {

    var twoFactorEnabled by remember { mutableStateOf(true) }
    var biometricEnabled by remember { mutableStateOf(false) }
    var shareUsageData by remember { mutableStateOf(false) }
    var activityTracking by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Privacy & Security",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        containerColor = Color(0xFFF7F8FA)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    PrivacyToggleItem(
                        title = "Two-Factor Authentication",
                        subtitle = "Add extra security to your account",
                        checked = twoFactorEnabled,
                        onCheckedChange = { twoFactorEnabled = it }
                    )

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    PrivacyToggleItem(
                        title = "Biometric Login",
                        subtitle = "Use fingerprint or face ID",
                        checked = biometricEnabled,
                        onCheckedChange = { biometricEnabled = it }
                    )

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    PrivacyToggleItem(
                        title = "Share Usage Data",
                        subtitle = "Help improve our services",
                        checked = shareUsageData,
                        onCheckedChange = { shareUsageData = it }
                    )

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    PrivacyToggleItem(
                        title = "Activity Tracking",
                        subtitle = "Track app usage for insights",
                        checked = activityTracking,
                        onCheckedChange = { activityTracking = it }
                    )
                }
            }
        }
    }
}

@Composable
private fun PrivacyToggleItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

