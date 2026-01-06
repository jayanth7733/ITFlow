@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.itflow.app.network.*
import kotlinx.coroutines.launch

@Composable
fun VendorInventoryScreen(
    navController: NavController
) {
    var devices by remember { mutableStateOf<List<Device>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingDevice by remember { mutableStateOf<Device?>(null) }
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Inventory") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { loadDevices() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = Color(0xFF2563EB)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Device", tint = Color.White)
            }
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->
        
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            // Stats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDBE4FF))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(devices.size.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                        Text("Total Devices", fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(devices.count { it.status == "available" }.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("Available", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Action Message
            if (actionMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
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
            
            // Loading
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            // Empty
            else if (devices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("\uD83D\uDCE6", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No devices yet", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Tap + to add your first device", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
            // Devices List
            else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(devices) { device ->
                        DeviceCard(
                            device = device,
                            onEdit = { editingDevice = device },
                            onDelete = { deleteDevice = device }
                        )
                    }
                }
            }
        }
    }
    
    // Add Device Dialog
    if (showAddDialog) {
        AddEditDeviceDialog(
            device = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, category, rate, qty, desc ->
                scope.launch {
                    try {
                        val vendorId = SessionManager.vendorId ?: return@launch
                        val request = AddDeviceRequest(
                            vendor_id = vendorId,
                            name = name,
                            category = category,
                            daily_rate = rate,
                            quantity = qty,
                            description = desc
                        )
                        val response = ApiClient.apiService.addDevice(request)
                        if (response.isSuccessful && response.body()?.success == true) {
                            actionMessage = "Device added successfully"
                            actionSuccess = true
                            loadDevices()
                        } else {
                            actionMessage = response.body()?.message ?: "Failed to add"
                            actionSuccess = false
                        }
                    } catch (e: Exception) {
                        actionMessage = "Error: ${e.message}"
                        actionSuccess = false
                    }
                    showAddDialog = false
                }
            }
        )
    }
    
    // Edit Device Dialog
    editingDevice?.let { device ->
        AddEditDeviceDialog(
            device = device,
            onDismiss = { editingDevice = null },
            onSave = { name, category, rate, qty, desc ->
                scope.launch {
                    try {
                        val request = UpdateDeviceRequest(
                            device_id = device.id,
                            name = name,
                            category = category,
                            daily_rate = rate,
                            quantity = qty,
                            description = desc
                        )
                        val response = ApiClient.apiService.updateDevice(request)
                        if (response.isSuccessful && response.body()?.success == true) {
                            actionMessage = "Device updated successfully"
                            actionSuccess = true
                            loadDevices()
                        } else {
                            actionMessage = response.body()?.message ?: "Failed to update"
                            actionSuccess = false
                        }
                    } catch (e: Exception) {
                        actionMessage = "Error: ${e.message}"
                        actionSuccess = false
                    }
                    editingDevice = null
                }
            }
        )
    }
    
    // Delete Confirmation Dialog
    deleteDevice?.let { device ->
        AlertDialog(
            onDismissRequest = { deleteDevice = null },
            title = { Text("Delete Device") },
            text = { Text("Are you sure you want to delete \"${device.name}\"?") },
            confirmButton = {
                Button(
                    onClick = { performDelete(device.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteDevice = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DeviceCard(
    device: Device,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(device.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
                    Text(device.category, fontSize = 13.sp, color = Color.Gray)
                }
                
                // Status Badge
                val statusColor = when (device.status) {
                    "available" -> Color(0xFF2E7D32)
                    "rented" -> Color(0xFFFF9800)
                    else -> Color.Gray
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        device.status.replaceFirstChar { it.uppercaseChar() },
                        color = statusColor,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("₹${device.daily_rate}/day", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                    Text("Qty: ${device.quantity}", fontSize = 12.sp, color = Color.Gray)
                }
                
                Row {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF2563EB))
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
private fun AddEditDeviceDialog(
    device: Device?,
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, rate: Double, qty: Int, desc: String) -> Unit
) {
    var name by remember { mutableStateOf(device?.name ?: "") }
    var category by remember { mutableStateOf(device?.category ?: "") }
    var rate by remember { mutableStateOf(device?.daily_rate ?: "") }
    var qty by remember { mutableStateOf(device?.quantity?.toString() ?: "1") }
    var desc by remember { mutableStateOf(device?.description ?: "") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (device == null) "Add Device" else "Edit Device") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Device Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g., Laptop, Camera)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = rate,
                    onValueChange = { rate = it },
                    label = { Text("Daily Rate (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = qty,
                    onValueChange = { qty = it },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rateValue = rate.toDoubleOrNull() ?: 0.0
                    val qtyValue = qty.toIntOrNull() ?: 1
                    onSave(name, category, rateValue, qtyValue, desc)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                Text(if (device == null) "Add" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
