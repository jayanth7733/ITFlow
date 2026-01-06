@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale

/**
 * User Bundle Screen - Select multiple devices and book together
 */
@Composable
fun UserBundleScreen(
    navController: NavController
) {
    var allDevices by remember { mutableStateOf<List<Device>>(emptyList()) }
    var selectedDeviceIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var isLoading by remember { mutableStateOf(true) }
    var days by remember { mutableStateOf(1) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    
    // Load devices from API
    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val response = ApiClient.apiService.getAllDevices()
                if (response.isSuccessful && response.body()?.success == true) {
                    // Show all devices like explore page
                    allDevices = response.body()!!.devices
                }
            } catch (e: Exception) {
                errorMessage = "Error loading devices: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Calculate totals
    val selectedDevices = allDevices.filter { selectedDeviceIds.contains(it.id) }
    val totalPerDay = selectedDevices.sumOf { it.daily_rate?.toDoubleOrNull() ?: 0.0 }
    val grandTotal = totalPerDay * days

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Bundle") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (selectedDevices.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp,
                    color = Color.White
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${selectedDevices.size} device(s) × $days day(s)", color = Color.Gray)
                            Text("₹${"%.2f".format(grandTotal)}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF2563EB))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val amount = "%.2f".format(grandTotal)
                                val ids = selectedDeviceIds.joinToString(",")
                                navController.navigate("bundle_payment/$amount/$ids/$days")
                            },
                            modifier = Modifier.fillMaxWidth().height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                        ) {
                            Text("Proceed to Payment", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Duration selector
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Rental Duration", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (days > 1) days-- },
                            enabled = days > 1
                        ) {
                            Icon(Icons.Default.Remove, null, tint = Color(0xFF2563EB))
                        }
                        Text("$days day(s)", fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
                        IconButton(onClick = { if (days < 30) days++ }) {
                            Icon(Icons.Default.Add, null, tint = Color(0xFF2563EB))
                        }
                    }
                }
            }
            
            // Instructions
            Text(
                "Select devices to include in your bundle:",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                fontWeight = FontWeight.Medium
            )
            
            // Device list
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF2563EB))
                    }
                }
                errorMessage.isNotEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("⚠️ $errorMessage", color = Color(0xFFD32F2F))
                    }
                }
                allDevices.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📦", fontSize = 48.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No devices available", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        items(allDevices) { device ->
                            BundleDeviceCard(
                                device = device,
                                isSelected = selectedDeviceIds.contains(device.id),
                                onToggle = {
                                    selectedDeviceIds = if (selectedDeviceIds.contains(device.id)) {
                                        selectedDeviceIds - device.id
                                    } else {
                                        selectedDeviceIds + device.id
                                    }
                                }
                            )
                        }
                        // Spacer for bottom bar
                        item { Spacer(modifier = Modifier.height(100.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun BundleDeviceCard(
    device: Device,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    val rate = device.daily_rate.toDoubleOrNull() ?: 0.0
    
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onToggle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) Color(0xFFE8F4FD) else Color.White
        ),
        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Image/Icon
            Box(
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF0F4F8)),
                contentAlignment = Alignment.Center
            ) {
                if (!device.image_url.isNullOrEmpty()) {
                    AsyncImage(
                        model = device.image_url,
                        contentDescription = device.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.Devices, null, tint = Color(0xFF2563EB), modifier = Modifier.size(28.dp))
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(device.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(device.category, fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text("₹${rate}/day", fontSize = 13.sp, color = Color(0xFF2563EB), fontWeight = FontWeight.Medium)
            }
            
            // Selection indicator
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape)
                    .background(if (isSelected) Color(0xFF2563EB) else Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
