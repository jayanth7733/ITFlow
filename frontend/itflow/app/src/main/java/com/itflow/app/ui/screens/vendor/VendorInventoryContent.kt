@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/**
 * Vendor Inventory Content - renders inside VendorMainScreen (no bottom bar)
 */
@Composable
fun VendorInventoryContent(
    rootNavController: NavController
) {
    var devices by remember { mutableStateOf<List<Device>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var deleteDevice by remember { mutableStateOf<Device?>(null) }
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    // Load devices
    fun loadDevices() {
        val vendorId = SessionManager.vendorId ?: return
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorDevices(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    if (result.success) {
                        devices = result.inventory
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Delete device
    fun performDelete(deviceId: Int) {
        scope.launch {
            try {
                val vendorId = SessionManager.vendorId ?: return@launch
                val response = ApiClient.apiService.deleteDevice(DeleteDeviceRequest(device_id = deviceId, vendor_id = vendorId))
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    actionMessage = result.message
                    actionSuccess = result.success
                    if (result.success) {
                        loadDevices()
                    }
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            }
            deleteDevice = null
        }
    }
    
    LaunchedEffect(Unit) {
        loadDevices()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FC))
    ) {
        // Gradient Header Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF1E3A8A),
                            Color(0xFF3B82F6)
                        )
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "My Devices",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "${devices.size} devices • ${devices.count { it.status == "available" }} available",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { loadDevices() },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    FloatingActionButton(
                        onClick = { rootNavController.navigate("vendor_add_device") },
                        containerColor = Color.White,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Add, "Add", tint = Color(0xFF1E3A8A))
                    }
                }
            }
        }
        
        // Stats Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCardImproved(
                value = devices.size.toString(),
                label = "Total",
                icon = Icons.Default.Devices,
                color = Color(0xFF2563EB),
                modifier = Modifier.weight(1f)
            )
            StatCardImproved(
                value = devices.count { it.status == "available" }.toString(),
                label = "Available",
                icon = Icons.Default.CheckCircle,
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Action Message
        if (actionMessage.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                )
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (actionSuccess) "\u2705" else "\u26a0\ufe0f", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(actionMessage, color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F), fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // Content
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (devices.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83D\uDCE6", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No devices yet", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Tap + to add your first device", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(devices) { device ->
                    InventoryDeviceCard(
                        device = device,
                        onEdit = { rootNavController.navigate("vendor_add_device/${device.id}") },
                        onDelete = { deleteDevice = device }
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
    
    // Delete confirmation dialog
    deleteDevice?.let { device ->
        AlertDialog(
            onDismissRequest = { deleteDevice = null },
            title = { Text("Delete Device") },
            text = { Text("Delete \"${device.name}\"?") },
            confirmButton = {
                Button(
                    onClick = { performDelete(device.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deleteDevice = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InventoryDeviceCard(
    device: Device,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {
            // Device Image
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF0F4FF)),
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
                    Icon(
                        when (device.category.lowercase()) {
                            "laptop" -> Icons.Default.Laptop
                            "desktop" -> Icons.Default.Computer
                            "monitor" -> Icons.Default.DesktopWindows
                            "printer" -> Icons.Default.Print
                            "projector" -> Icons.Default.Videocam
                            "camera" -> Icons.Default.CameraAlt
                            else -> Icons.Default.Devices
                        },
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = Color(0xFF2563EB)
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Device Details
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(device.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.Black)
                        Text(device.category, fontSize = 12.sp, color = Color.Gray)
                    }
                    val statusColor = if (device.status == "available") Color(0xFF2E7D32) else Color(0xFFFF9800)
                    Surface(shape = RoundedCornerShape(20.dp), color = statusColor.copy(alpha = 0.1f)) {
                        Text(
                            device.status.replaceFirstChar { it.uppercaseChar() },
                            color = statusColor,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("₹${device.daily_rate}/day", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF2563EB))
                        Text("Qty: ${device.quantity}", fontSize = 11.sp, color = Color.Gray)
                    }
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF2563EB), modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCardImproved(
    value: String,
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = color)
            Text(label, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun InventoryAddEditDialog(
    device: Device?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, rate: Double, qty: Int, desc: String) -> Unit
) {
    // Predefined categories
    val categories = listOf(
        "Laptop", "Desktop", "Monitor", "Printer", "Scanner",
        "Projector", "Camera", "Server", "Networking", "Audio/Video", "Other"
    )
    
    var name by remember { mutableStateOf(device?.name ?: "") }
    var selectedCategory by remember { mutableStateOf(device?.category ?: categories[0]) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var rate by remember { mutableStateOf(device?.daily_rate ?: "") }
    var qty by remember { mutableStateOf(device?.quantity?.toString() ?: "1") }
    var desc by remember { mutableStateOf(device?.description ?: "") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Text(
                if (device == null) "Add New Device" else "Edit Device",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2563EB)
            )
        },
        text = {
            Column {
                // Device Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Device Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2563EB),
                        focusedLabelColor = Color(0xFF2563EB)
                    )
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Category Dropdown
                Text("Category", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = { categoryExpanded = !categoryExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2563EB)
                        )
                    )
                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category) },
                                onClick = {
                                    selectedCategory = category
                                    categoryExpanded = false
                                },
                                leadingIcon = {
                                    Icon(
                                        when (category.lowercase()) {
                                            "laptop" -> Icons.Default.Laptop
                                            "desktop" -> Icons.Default.Computer
                                            "monitor" -> Icons.Default.DesktopWindows
                                            "printer" -> Icons.Default.Print
                                            "scanner" -> Icons.Default.Scanner
                                            "projector" -> Icons.Default.Videocam
                                            "camera" -> Icons.Default.CameraAlt
                                            "server" -> Icons.Default.Storage
                                            "networking" -> Icons.Default.Wifi
                                            "audio/video" -> Icons.Default.Headphones
                                            else -> Icons.Default.Devices
                                        },
                                        contentDescription = null,
                                        tint = Color(0xFF2563EB)
                                    )
                                }
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Daily Rate and Quantity Row
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = rate,
                        onValueChange = { rate = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Daily Rate (₹)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        leadingIcon = { Text("₹", color = Color(0xFF2563EB), fontWeight = FontWeight.Bold) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2563EB),
                            focusedLabelColor = Color(0xFF2563EB)
                        )
                    )
                    
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it.filter { c -> c.isDigit() } },
                        label = { Text("Quantity") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF2563EB),
                            focusedLabelColor = Color(0xFF2563EB)
                        )
                    )
                }
                
                // Rented info for editing
                if (device != null && device.status == "rented") {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Info, null, tint = Color(0xFFFF9800), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Device is currently rented", fontSize = 12.sp, color = Color(0xFFE65100))
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Description
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF2563EB),
                        focusedLabelColor = Color(0xFF2563EB)
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    onSave(
                        name, 
                        selectedCategory, 
                        rate.toDoubleOrNull() ?: 0.0, 
                        qty.toIntOrNull() ?: 1, 
                        desc
                    ) 
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                enabled = name.isNotBlank() && rate.isNotBlank()
            ) { 
                Text(if (device == null) "Add Device" else "Save Changes") 
            }
        },
        dismissButton = { 
            TextButton(onClick = onDismiss) { 
                Text("Cancel", color = Color.Gray) 
            } 
        }
    )
}
