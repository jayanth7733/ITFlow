@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/* ---------------- MAIN SCREEN ---------------- */

@Composable
fun AdminHomeScreen(
    navController: NavController
) {

    val scrollState = rememberScrollState()
    var selectedIndex by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            AdminBottomNav(
                navController = navController,
                selectedIndex = selectedIndex,
                onSelect = { selectedIndex = it }
            )
        },
        containerColor = Color(0xFFF5F7FB)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(scrollState)
        ) {

            /* ---------------- HEADER ---------------- */

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(
                        color = Color(0xFF0D1B3D),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(20.dp)
            ) {

                Column {

                    Text(
                        text = "Super Admin",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(Color(0xFF2563EB), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Control Center",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "System Status: Healthy",
                        color = Color.LightGray,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatCard("$142k", "Revenue", Color(0xFF22C55E))
                        StatCard("2.4k", "Users", Color.White)
                        StatCard("128", "Vendors", Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- QUICK ACTIONS ---------------- */

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FeatureCard(Icons.Default.BarChart, "Analytics", "Deep insights") {
                        navController.navigate("admin_analytics")
                    }
                    FeatureCard(Icons.Default.Inventory, "Inventory", "Asset control") {
                        navController.navigate("admin_inventory")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FeatureCard(Icons.Default.Description, "Tenders", "Manage contracts") {
                        navController.navigate("admin_tenders")
                    }
                    FeatureCard(Icons.Default.VerifiedUser, "Approvals", "Pending vendors") {
                        navController.navigate("admin_approvals")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------------- SYSTEM HEALTH ---------------- */

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("System Health", fontWeight = FontWeight.Bold)
                        Text("Configure", color = Color(0xFF2563EB))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    HealthRow("Server Uptime", "99.9%", Color(0xFF22C55E))
                    HealthRow("Database Load", "24%", Color(0xFF22C55E))
                    HealthRow("Pending Issues", "3", Color(0xFFFACC15))
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

/* ---------------- COMPONENTS ---------------- */

@Composable
fun StatCard(value: String, label: String, valueColor: Color) {
    Card(
        modifier = Modifier.size(100.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, color = Color.LightGray, fontSize = 12.sp)
        }
    }
}

@Composable
fun FeatureCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(170.dp)
            .height(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = Color(0xFF2563EB))
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
fun HealthRow(title: String, value: String, dotColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(dotColor, RoundedCornerShape(50))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(title)
        }
        Text(value, fontWeight = FontWeight.Bold)
    }
}

/* ---------------- BOTTOM NAV ---------------- */

@Composable
fun AdminBottomNav(
    navController: NavController,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    NavigationBar {

        NavigationBarItem(
            selected = selectedIndex == 0,
            onClick = {
                onSelect(0)
                navController.navigate("admin_home")
            },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Control") }
        )

        NavigationBarItem(
            selected = selectedIndex == 1,
            onClick = {
                onSelect(1)
                navController.navigate("admin_inventory")
            },
            icon = { Icon(Icons.Default.Inventory, null) },
            label = { Text("Inventory") }
        )

        NavigationBarItem(
            selected = selectedIndex == 2,
            onClick = {
                onSelect(2)
                navController.navigate("admin_tenders")
            },
            icon = { Icon(Icons.Default.Description, null) },
            label = { Text("Tenders") }
        )

        NavigationBarItem(
            selected = selectedIndex == 3,
            onClick = {
                onSelect(3)
                navController.navigate("admin_profile") // ✅ AdminProfile.kt
            },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") }
        )
    }
}

