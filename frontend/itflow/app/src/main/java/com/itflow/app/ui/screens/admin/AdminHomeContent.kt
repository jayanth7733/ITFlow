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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch

/**
 * Admin Home Content - with dynamic analytics
 */
@Composable
fun AdminHomeContent(
    navController: NavController
) {
    var analytics by remember { mutableStateOf<AdminAnalytics?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    fun loadAnalytics() {
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getAdminAnalytics()
                if (response.isSuccessful && response.body()?.success == true) {
                    analytics = response.body()!!.analytics
                }
            } catch (e: Exception) {
                // Keep showing loading or use fallback
            } finally {
                isLoading = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadAnalytics() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FB))
            .verticalScroll(scrollState)
    ) {

        /* ---------------- HEADER ---------------- */

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .background(
                    color = Color(0xFF0D1B3D),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .padding(20.dp)
        ) {

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Super Admin",
                        color = Color.White,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(Color(0xFF2563EB), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    IconButton(onClick = { loadAnalytics() }) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Control Center",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = if (analytics != null) "System Status: Active" else "Loading...",
                    color = Color.LightGray,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Dynamic Stats
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                    }
                } else if (analytics != null) {
                    val data = analytics!!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AdminStatCard(
                            "₹${formatNumber(data.total_revenue)}",
                            "Revenue",
                            Color(0xFF22C55E)
                        )
                        AdminStatCard(
                            data.total_users.toString(),
                            "Users",
                            Color.White
                        )
                        AdminStatCard(
                            data.total_vendors.toString(),
                            "Vendors",
                            Color.White
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AdminStatCard("--", "Revenue", Color(0xFF22C55E))
                        AdminStatCard("--", "Users", Color.White)
                        AdminStatCard("--", "Vendors", Color.White)
                    }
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
                AdminFeatureCard(Icons.Default.BarChart, "Analytics", "Deep insights") {
                    navController.navigate("admin_analytics")
                }
                AdminFeatureCard(Icons.Default.Inventory, "Inventory", "Asset control") {
                    navController.navigate("admin_inventory")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AdminFeatureCard(Icons.Default.Description, "Tenders", "Manage contracts") {
                    navController.navigate("admin_tenders")
                }
                AdminFeatureCard(Icons.Default.VerifiedUser, "Approvals", "Pending vendors") {
                    navController.navigate("admin_approvals")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        /* ---------------- PLATFORM OVERVIEW ---------------- */

        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Platform Overview", fontWeight = FontWeight.Bold, color = Color.Black)
                Spacer(modifier = Modifier.height(12.dp))
                
                if (analytics != null) {
                    val data = analytics!!
                    AdminHealthRow(
                        "Active Rentals",
                        "${data.active_rentals}/${data.total_rentals}",
                        Color(0xFF22C55E)
                    )
                    AdminHealthRow(
                        "Total Devices",
                        data.total_devices.toString(),
                        Color(0xFF2563EB)
                    )
                    AdminHealthRow(
                        "Total Spaces",
                        data.total_spaces.toString(),
                        Color(0xFF7C3AED)
                    )
                    AdminHealthRow(
                        "Open Tenders",
                        "${data.open_tenders}/${data.total_tenders}",
                        Color(0xFFFACC15)
                    )
                    AdminHealthRow(
                        "Pending Vendors",
                        data.pending_vendors.toString(),
                        if (data.pending_vendors > 0) Color(0xFFFF9800) else Color(0xFF22C55E)
                    )
                } else {
                    Text("Loading...", color = Color.Gray)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

private fun formatNumber(value: Double): String {
    return when {
        value >= 100000 -> String.format("%.1fL", value / 100000)
        value >= 1000 -> String.format("%.1fk", value / 1000)
        else -> String.format("%.0f", value)
    }
}

/* ---------------- COMPONENTS ---------------- */

@Composable
private fun AdminStatCard(value: String, label: String, valueColor: Color) {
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
private fun AdminFeatureCard(
    icon: ImageVector,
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
            Text(title, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun AdminHealthRow(title: String, value: String, dotColor: Color) {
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
            Text(title, color = Color.Black)
        }
        Text(value, fontWeight = FontWeight.Bold, color = Color.Black)
    }
}
