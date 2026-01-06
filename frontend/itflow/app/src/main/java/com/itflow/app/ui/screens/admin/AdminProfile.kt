@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.admin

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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/* ---------------- MAIN SCREEN ---------------- */

@Composable
fun AdminProfileScreen(
    navController: NavController
) {

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("System Admin") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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

            /* ---------------- PROFILE CARD ---------------- */

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0E0E0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Admin",
                            modifier = Modifier.size(40.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "System Admin",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "admin@itflow.com",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    AssistChip(
                        onClick = {},
                        label = { Text("Super Admin") },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color(0xFFEDE7F6)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { /* Edit Profile */ },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Edit Profile")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------------- MENU ITEMS ---------------- */

            AdminMenuItem(
                icon = Icons.Default.Analytics,
                title = "Analytics Dashboard"
            ) {
                navController.navigate("admin_analytics")
            }

            AdminMenuItem(
                icon = Icons.Default.Inventory,
                title = "Manage Inventory"
            ) {
                navController.navigate("admin_inventory")
            }

            AdminMenuItem(
                icon = Icons.Default.Description,
                title = "Tender Management"
            ) {
                navController.navigate("admin_tenders")
            }

            AdminMenuItem(
                icon = Icons.Default.Group,
                title = "Vendor Approvals"
            ) {
                navController.navigate("admin_approvals")
            }



            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- LOGOUT ---------------- */

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        // Logout: Navigate to role selection and clear entire back stack
                        navController.navigate("role_selection") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Logout",
                        tint = Color.Red
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "Logout",
                        color = Color.Red,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

/* ---------------- MENU ITEM ---------------- */

@Composable
fun AdminMenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = icon,
                contentDescription = title
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = title,
                modifier = Modifier.weight(1f),
                fontSize = 16.sp
            )

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Go"
            )
        }
    }
}

