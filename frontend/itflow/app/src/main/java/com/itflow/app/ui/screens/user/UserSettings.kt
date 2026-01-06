package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserSettingsScreen(
    navController: NavController
) {

    val scrollState = rememberScrollState()
    var twoFactorEnabled by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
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
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {

            /* ---------- USER INFO ---------- */

            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDDE8FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "J",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF3B6EF6)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Jayanth", fontWeight = FontWeight.Bold)
                        Text(
                            "jayanth@example.com",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }

                    OutlinedButton(onClick = {}) {
                        Text("Edit")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------- ACCOUNT ---------- */

            SectionTitle("Account")
            SettingsCard {

                SettingsItem(
                    title = "Personal Information",
                    icon = Icons.Default.Person
                ) {
                    navController.navigate("user_personal_information")
                }

                SettingsItem(
                    title = "Change Password",
                    icon = Icons.Default.Lock
                ) {
                    navController.navigate("user_change_password")
                }

                SettingsItem(
                    title = "Language",
                    icon = Icons.Default.Language,
                    trailingText = "English"
                ) {}
            }

            Spacer(modifier = Modifier.height(20.dp))

            /* ---------- PREFERENCES ---------- */

            SectionTitle("Preferences")
            SettingsCard {

                SettingsItem(
                    title = "Notifications",
                    icon = Icons.Default.Notifications
                ) {
                    navController.navigate("user_notifications")
                }

                /* ✅ UPDATED PAYMENT METHODS NAVIGATION */
                SettingsItem(
                    title = "Payment Methods",
                    icon = Icons.Default.CreditCard
                ) {
                    navController.navigate("user_payment_methods")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            /* ---------- PRIVACY & SECURITY ---------- */

            SectionTitle("Privacy & Security")
            SettingsCard {

                SettingsItem(
                    title = "Privacy Settings",
                    icon = Icons.Default.Shield
                ) {
                    navController.navigate("user_privacy_settings")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Icon(Icons.Default.Security, contentDescription = null)

                    Spacer(modifier = Modifier.width(16.dp))

                    Text(
                        text = "Two-Factor Authentication",
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = twoFactorEnabled,
                        onCheckedChange = { twoFactorEnabled = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            /* ---------- SUPPORT ---------- */

            SectionTitle("Support")
            SettingsCard {
                SettingsItem(
                    title = "Help Center",
                    icon = Icons.Default.Help
                ) {}

                SettingsItem(
                    title = "Terms & Privacy",
                    icon = Icons.Default.Description
                ) {}
            }

            Spacer(modifier = Modifier.height(32.dp))

            /* ---------- DELETE ACCOUNT ---------- */

            Button(
                onClick = {},
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4D4D)),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Delete Account", color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Version 1.0.0",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

/* ---------- REUSABLE UI ---------- */

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = Color.Gray,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(content = content)
    }
}

@Composable
private fun SettingsItem(
    title: String,
    icon: ImageVector,
    trailingText: String? = null,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(icon, contentDescription = null)

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = title,
            modifier = Modifier.weight(1f)
        )

        if (trailingText != null) {
            Text(
                text = trailingText,
                fontSize = 13.sp,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null
        )
    }
}

