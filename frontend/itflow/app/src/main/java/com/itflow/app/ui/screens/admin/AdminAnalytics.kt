@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.admin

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
fun AdminAnalyticsScreen(
    navController: NavController
) {
    var analytics by remember { mutableStateOf<AdminAnalytics?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    fun loadAnalytics() {
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getAdminAnalytics()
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
                        Text("Business Intelligence", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Text("Platform Analytics", fontSize = 12.sp, color = Color.Gray)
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
                // Main Stats Cards
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdminStatCard(
                        icon = Icons.Default.CurrencyRupee,
                        value = "₹${String.format("%,.0f", data.total_revenue)}",
                        label = "Total Revenue",
                        color = Color(0xFF2563EB),
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        icon = Icons.Default.People,
                        value = data.total_users.toString(),
                        label = "Total Users",
                        color = Color(0xFF7C3AED),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AdminStatCard(
                        icon = Icons.Default.Business,
                        value = data.total_vendors.toString(),
                        label = "Vendors",
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.weight(1f)
                    )
                    AdminStatCard(
                        icon = Icons.Default.Pending,
                        value = data.pending_vendors.toString(),
                        label = "Pending",
                        color = Color(0xFFFF9800),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Platform Overview Card
                Text("Platform Overview", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        PlatformRow(
                            icon = Icons.Default.Devices,
                            title = "Total Devices",
                            value = data.total_devices.toString(),
                            color = Color(0xFF2563EB)
                        )
                        Divider(modifier = Modifier.padding(vertical = 10.dp))
                        PlatformRow(
                            icon = Icons.Default.MeetingRoom,
                            title = "Total Spaces",
                            value = data.total_spaces.toString(),
                            color = Color(0xFF7C3AED)
                        )
                        Divider(modifier = Modifier.padding(vertical = 10.dp))
                        PlatformRow(
                            icon = Icons.Default.ShoppingCart,
                            title = "Active Rentals",
                            value = "${data.active_rentals} / ${data.total_rentals}",
                            color = Color(0xFF2E7D32)
                        )
                        Divider(modifier = Modifier.padding(vertical = 10.dp))
                        PlatformRow(
                            icon = Icons.Default.EventNote,
                            title = "Space Bookings",
                            value = data.total_space_bookings.toString(),
                            color = Color(0xFFFF9800)
                        )
                        Divider(modifier = Modifier.padding(vertical = 10.dp))
                        PlatformRow(
                            icon = Icons.Default.Gavel,
                            title = "Open Tenders",
                            value = "${data.open_tenders} / ${data.total_tenders}",
                            color = Color(0xFFDC2626)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Revenue by Category
                if (data.revenue_by_category.isNotEmpty()) {
                    Text("Revenue by Category", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            val maxRevenue = data.revenue_by_category.maxOfOrNull { it.revenue } ?: 1.0
                            data.revenue_by_category.forEach { cat ->
                                CategoryRevenueRow(
                                    category = cat.category,
                                    revenue = "₹${String.format("%,.0f", cat.revenue)}",
                                    count = "${cat.count} rentals",
                                    progress = (cat.revenue / maxRevenue).toFloat()
                                )
                                if (cat != data.revenue_by_category.last()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Top Vendors
                if (data.top_vendors.isNotEmpty()) {
                    Text("Top Vendors", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    data.top_vendors.forEachIndexed { index, vendor ->
                        TopVendorItem(
                            rank = (index + 1).toString(),
                            name = vendor.company_name,
                            rating = vendor.rating ?: "0.0",
                            rentals = "${vendor.rental_count} rentals",
                            revenue = "₹${String.format("%,.0f", vendor.revenue)}"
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
private fun AdminStatCard(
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
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(label, fontSize = 12.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun PlatformRow(
    icon: ImageVector,
    title: String,
    value: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, modifier = Modifier.weight(1f), fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun CategoryRevenueRow(
    category: String,
    revenue: String,
    count: String,
    progress: Float
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(category, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text(count, fontSize = 11.sp, color = Color.Gray)
            }
            Text(revenue, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = progress,
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
            color = Color(0xFF2563EB),
            trackColor = Color(0xFFE6ECFF)
        )
    }
}

@Composable
private fun TopVendorItem(
    rank: String,
    name: String,
    rating: String,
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
                Row {
                    Icon(Icons.Default.Star, null, tint = Color(0xFFFF9800), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("$rating • $rentals", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Text(revenue, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
        }
    }
}
