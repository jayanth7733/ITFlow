@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import com.itflow.app.network.*
import kotlinx.coroutines.launch

@Composable
fun VendorAnalyticsScreen(
    navController: NavController
) {
    var analytics by remember { mutableStateOf<VendorAnalytics?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    fun loadAnalytics() {
        val vendorId = SessionManager.vendorId ?: return
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorAnalytics(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    analytics = response.body()!!.analytics
                } else {
                    errorMessage = "Failed to load analytics"
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadAnalytics() }

    Scaffold(
        containerColor = Color(0xFFF6F8FC),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Analytics", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Business Performance", fontSize = 12.sp, color = Color.Gray)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { loadAnalytics() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            )
        }
    ) { padding ->

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2563EB))
            }
        } else if (analytics != null) {
            val data = analytics!!
            
            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                // Summary Cards Row 1
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnalyticsStatCard(
                        icon = Icons.Default.CurrencyRupee,
                        value = "₹${String.format("%,.0f", data.total_revenue)}",
                        label = "Total Revenue",
                        color = Color(0xFF2563EB),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsStatCard(
                        icon = Icons.Default.ShoppingCart,
                        value = data.total_bookings.toString(),
                        label = "Total Bookings",
                        color = Color(0xFF7C3AED),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Summary Cards Row 2
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnalyticsStatCard(
                        icon = Icons.Default.Star,
                        value = data.rating ?: "0.0",
                        label = "Rating",
                        color = Color(0xFFFF9800),
                        modifier = Modifier.weight(1f)
                    )
                    AnalyticsStatCard(
                        icon = Icons.Default.Pending,
                        value = data.active_bookings.toString(),
                        label = "Active Bookings",
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Inventory Overview
                Text("Inventory Overview", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InventoryRow(
                            icon = Icons.Default.Devices,
                            title = "Devices",
                            total = data.device_count,
                            available = data.device_available,
                            color = Color(0xFF2563EB)
                        )
                        Divider(modifier = Modifier.padding(vertical = 12.dp))
                        InventoryRow(
                            icon = Icons.Default.MeetingRoom,
                            title = "Spaces",
                            total = data.space_count,
                            available = data.space_available,
                            color = Color(0xFF7C3AED)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Top Performing Devices
                if (data.top_devices.isNotEmpty()) {
                    Text("Top Performing Devices", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    data.top_devices.forEachIndexed { index, device ->
                        TopDeviceItem(
                            rank = (index + 1).toString(),
                            name = device.name,
                            category = device.category ?: "",
                            rentals = "${device.rental_count} rentals",
                            revenue = "₹${String.format("%,.0f", device.revenue)}"
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📊", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No analytics data", fontWeight = FontWeight.Bold)
                    if (errorMessage.isNotEmpty()) {
                        Text(errorMessage, fontSize = 12.sp, color = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsStatCard(
    icon: ImageVector,
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun InventoryRow(
    icon: ImageVector,
    title: String,
    total: Int,
    available: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text("$available of $total available", fontSize = 12.sp, color = Color.Gray)
        }
        Text(total.toString(), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = color)
    }
}

@Composable
private fun TopDeviceItem(
    rank: String,
    name: String,
    category: String,
    rentals: String,
    revenue: String
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF1F3F6)),
                contentAlignment = Alignment.Center
            ) {
                Text(rank, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.Bold)
                Text("$category • $rentals", fontSize = 12.sp, color = Color.Gray)
            }

            Text(revenue, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
        }
    }
}
