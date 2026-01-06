@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.ApiClient
import com.itflow.app.network.Device
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@Composable
fun UserRentDevicesScreen(
    navController: NavController
) {
    var devices by remember { mutableStateOf<List<Device>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    
    // Advanced filter states
    var showFilterSheet by remember { mutableStateOf(false) }
    var selectedDeviceTypes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedPurposes by remember { mutableStateOf<Set<String>>(emptySet()) }
    var maxPrice by remember { mutableStateOf(500f) }
    var availableOnly by remember { mutableStateOf(false) }
    var activeFiltersCount by remember { mutableStateOf(0) }
    
    val scope = rememberCoroutineScope()
    
    // Device types
    val deviceTypes = listOf("Laptops", "Desktops", "Servers", "Monitors", "Network", "Cameras", "Printers", "Projectors")
    val purposes = listOf("AI Training", "Video Editing", "Programming", "Gaming", "Office Work", "Design")
    
    // Dynamic categories extracted from devices
    val categories by remember(devices) {
        derivedStateOf {
            val uniqueCategories = devices
                .map { it.category }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
            listOf("All") + uniqueCategories
        }
    }
    
    // Load devices
    fun loadDevices() {
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                val response = ApiClient.apiService.getAllDevices()
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    if (result.success) {
                        devices = result.devices
                    }
                } else {
                    errorMessage = "Failed to load devices"
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Update active filters count
    fun updateFiltersCount() {
        var count = 0
        if (selectedDeviceTypes.isNotEmpty()) count++
        if (selectedPurposes.isNotEmpty()) count++
        if (maxPrice < 500f) count++
        if (availableOnly) count++
        activeFiltersCount = count
    }
    
    LaunchedEffect(Unit) {
        loadDevices()
    }
    
    // Filter devices
    val filteredDevices = devices.filter { device ->
        val matchesSearch = searchQuery.isEmpty() || 
            device.name.contains(searchQuery, ignoreCase = true) ||
            device.category.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || 
            device.category.equals(selectedCategory, ignoreCase = true)
        val matchesDeviceType = selectedDeviceTypes.isEmpty() ||
            selectedDeviceTypes.any { device.category.contains(it, ignoreCase = true) }
        val matchesPrice = device.daily_rate.toFloatOrNull()?.let { it <= maxPrice } ?: true
        val matchesAvailable = !availableOnly || device.status.equals("available", ignoreCase = true)
        
        matchesSearch && matchesCategory && matchesDeviceType && matchesPrice && matchesAvailable
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Explore Devices",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ) 
                },
                actions = {
                    IconButton(onClick = { loadDevices() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF6F8FC)
                )
            )
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->
        
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Search Bar with Filter Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search devices...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    }
                )
                
                // Filter Button with badge
                Badge(
                    modifier = Modifier.offset(x = (-8).dp, y = 8.dp),
                    containerColor = if (activeFiltersCount > 0) Color(0xFF2563EB) else Color.Transparent,
                    contentColor = Color.White
                ) {
                    if (activeFiltersCount > 0) {
                        Text(activeFiltersCount.toString(), fontSize = 10.sp)
                    }
                }
                FilledTonalIconButton(
                    onClick = { showFilterSheet = true },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (activeFiltersCount > 0) Color(0xFF2563EB).copy(alpha = 0.1f) else Color.White
                    )
                ) {
                    Icon(
                        Icons.Default.FilterList, 
                        contentDescription = "Filters",
                        tint = if (activeFiltersCount > 0) Color(0xFF2563EB) else Color.Gray
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Quick Category Chips (scrollable)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category, fontSize = 12.sp) }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Active Filters Summary
            if (activeFiltersCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$activeFiltersCount filter(s) active",
                        fontSize = 12.sp,
                        color = Color(0xFF2563EB)
                    )
                    TextButton(onClick = {
                        selectedDeviceTypes = emptySet()
                        selectedPurposes = emptySet()
                        maxPrice = 500f
                        availableOnly = false
                        updateFiltersCount()
                    }) {
                        Text("Clear All", fontSize = 12.sp)
                    }
                }
            }
            
            // Stats
            Text(
                text = "${filteredDevices.size} devices available",
                fontSize = 13.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Loading
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            // Error
            else if (errorMessage.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚠️ $errorMessage", color = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { loadDevices() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            // Empty
            else if (filteredDevices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📦", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No devices found", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Try a different search or filters", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
            // Device Grid
            else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredDevices) { device ->
                        DeviceGridCard(
                            device = device,
                            onClick = {
                                navController.navigate("device_details/${device.id}")
                            }
                        )
                    }
                }
            }
        }
    }
    
    // Filter Bottom Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filters", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { showFilterSheet = false }) {
                        Icon(Icons.Default.Close, "Close")
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Device Type
                Text("Device Type", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    deviceTypes.forEach { type ->
                        FilterChip(
                            selected = type in selectedDeviceTypes,
                            onClick = {
                                selectedDeviceTypes = if (type in selectedDeviceTypes) {
                                    selectedDeviceTypes - type
                                } else {
                                    selectedDeviceTypes + type
                                }
                            },
                            label = { Text(type, fontSize = 12.sp) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Purpose
                Text("Purpose (AI Recommended)", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    purposes.forEach { purpose ->
                        FilterChip(
                            selected = purpose in selectedPurposes,
                            onClick = {
                                selectedPurposes = if (purpose in selectedPurposes) {
                                    selectedPurposes - purpose
                                } else {
                                    selectedPurposes + purpose
                                }
                            },
                            label = { Text(purpose, fontSize = 12.sp) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Price Range
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Price Range", fontWeight = FontWeight.SemiBold)
                    Text("₹${maxPrice.toInt()}/day", color = Color(0xFF2563EB))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = maxPrice,
                    onValueChange = { maxPrice = it },
                    valueRange = 0f..500f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF2563EB),
                        activeTrackColor = Color(0xFF2563EB)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("₹0", fontSize = 12.sp, color = Color.Gray)
                    Text("₹500+", fontSize = 12.sp, color = Color.Gray)
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Available Only
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Available Now Only", fontWeight = FontWeight.SemiBold)
                        Text("Hide out of stock items", fontSize = 12.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = availableOnly,
                        onCheckedChange = { availableOnly = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color(0xFF2563EB)
                        )
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            selectedDeviceTypes = emptySet()
                            selectedPurposes = emptySet()
                            maxPrice = 500f
                            availableOnly = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Reset")
                    }
                    Button(
                        onClick = {
                            updateFiltersCount()
                            showFilterSheet = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Text("Apply Filters")
                    }
                }
            }
        }
    }
}

@Composable
private fun DeviceGridCard(
    device: Device,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            
            // Device Icon/Image placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(12.dp))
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
                        imageVector = when (device.category.lowercase()) {
                            "laptop" -> Icons.Default.Laptop
                            "camera" -> Icons.Default.CameraAlt
                            "projector" -> Icons.Default.Videocam
                            "printer" -> Icons.Default.Print
                            "monitor" -> Icons.Default.DesktopWindows
                            else -> Icons.Default.Devices
                        },
                        contentDescription = device.category,
                        modifier = Modifier.size(48.dp),
                        tint = Color(0xFF2563EB)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Device Name
            Text(
                text = device.name,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color.Black,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            // Category
            Text(
                text = device.category,
                fontSize = 12.sp,
                color = Color.Gray
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Vendor
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Store,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = Color.Gray
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = device.vendor_name ?: "",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Price
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "₹${device.daily_rate}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color(0xFF2563EB)
                )
                Text(
                    text = "/day",
                    fontSize = 11.sp,
                    color = Color.Gray
                )
            }
            
            // Rating
            if (!device.vendor_rating.isNullOrEmpty() && device.vendor_rating != "0.0") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = Color(0xFFFFC107)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = device.vendor_rating,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}
