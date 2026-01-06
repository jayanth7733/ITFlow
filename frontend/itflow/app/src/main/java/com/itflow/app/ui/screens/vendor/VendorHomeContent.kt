@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch

/**
 * Vendor Home Content - renders inside VendorMainScreen with bottom bar
 */
@Composable
fun VendorHomeContent(
    rootNavController: NavController,
    localNavController: NavController
) {
    // Stats state
    var deviceCount by remember { mutableStateOf(0) }
    var activeRentals by remember { mutableStateOf(0) }
    var vendorRating by remember { mutableStateOf("0.0") }
    
    val scope = rememberCoroutineScope()
    
    // Load stats from API
    LaunchedEffect(Unit) {
        val vendorId = SessionManager.vendorId ?: return@LaunchedEffect
        scope.launch {
            try {
                // Get device count
                val devicesResponse = ApiClient.apiService.getVendorDevices(VendorIdRequest(vendorId))
                if (devicesResponse.isSuccessful && devicesResponse.body()?.success == true) {
                    deviceCount = devicesResponse.body()!!.count
                }
                
                // Get vendor profile for rating
                val profileResponse = ApiClient.apiService.getVendorProfile(VendorIdRequest(vendorId))
                if (profileResponse.isSuccessful && profileResponse.body()?.success == true) {
                    vendorRating = profileResponse.body()!!.vendor?.rating ?: "0.0"
                }
                
                // Get active bids count
                val bidsResponse = ApiClient.apiService.getVendorBids(VendorIdRequest(vendorId))
                if (bidsResponse.isSuccessful && bidsResponse.body()?.success == true) {
                    activeRentals = bidsResponse.body()!!.count
                }
            } catch (e: Exception) {
                // Silently fail - stats will show 0
            }
        }
    }
    
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF6F8FC))
            .padding(16.dp)
    ) {
        // Improved Header Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E40AF)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Vendor Dashboard",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                    Text(
                        SessionManager.vendorName ?: "Welcome",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Manage your business",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
                
                // Profile Avatar - Clickable
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable { localNavController.navigate("vendor_profile_content") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Business,
                        contentDescription = "Profile",
                        tint = Color(0xFF1E40AF),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Stats - now dynamic with improved design
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VendorStatCard(deviceCount.toString(), "Devices", Icons.Default.Devices, Modifier.weight(1f))
            VendorStatCard(activeRentals.toString(), "Active Bids", Icons.Default.Gavel, Modifier.weight(1f))
            VendorStatCard(vendorRating, "Rating", Icons.Default.Star, Modifier.weight(1f))
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Actions
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                VendorActionCard(
                    icon = Icons.Default.Inventory,
                    title = "Inventory",
                    modifier = Modifier.weight(1f)
                ) {
                    localNavController.navigate("vendor_inventory_content")
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                VendorActionCard(
                    icon = Icons.Default.Gavel,
                    title = "My Bids",
                    modifier = Modifier.weight(1f)
                ) {
                    localNavController.navigate("vendor_bids_content")
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth()) {
                VendorActionCard(
                    icon = Icons.Default.Analytics,
                    title = "Analytics",
                    modifier = Modifier.weight(1f)
                ) {
                    rootNavController.navigate("vendor_analytics")
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                VendorActionCard(
                    icon = Icons.Default.SupportAgent,
                    title = "Support",
                    modifier = Modifier.weight(1f)
                ) {
                    rootNavController.navigate("vendor_support")
                }
            }
        }
        
        // Recent Activity
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Recent Activity", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            
            VendorActivityItem(Icons.Default.Computer, "New Rental", "MacBook Pro", "2m ago")
            VendorActivityItem(Icons.Default.CheckCircle, "Bid Accepted", "Server Project", "2h ago")
            VendorActivityItem(Icons.Default.AttachMoney, "Payment", "₹45,000 credited", "1d ago")
        }
        
        // AI Insight Card
        Card(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF2563EB), Color(0xFF3B82F6))
                        )
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text("AI Insight", color = Color.White.copy(alpha = 0.8f))
                    Text("High Demand Alert", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Laptops are in high demand this week.", color = Color.White)
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Button(
                        onClick = { localNavController.navigate("vendor_inventory_content") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                    ) {
                        Text("Add Inventory", color = Color(0xFF2563EB))
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun VendorStatCard(
    value: String,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                icon,
                null,
                tint = Color(0xFF1E40AF),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Text(
                label,
                fontSize = 11.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun VendorActionCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = Color(0xFF2563EB))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun VendorActivityItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFE0EAFF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color(0xFF2563EB))
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
        
        Text(time, fontSize = 10.sp, color = Color.Gray)
    }
}
