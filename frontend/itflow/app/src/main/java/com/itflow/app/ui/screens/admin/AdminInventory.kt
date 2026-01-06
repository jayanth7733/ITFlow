@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.itflow.app.ui.screens.admin

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.itflow.app.network.*
import kotlinx.coroutines.launch

@Composable
fun AdminInventoryScreen(
    navController: NavController
) {
    val context = LocalContext.current
    var devices by remember { mutableStateOf<List<Device>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    
    // Advanced filter states
    var showFilterSheet by remember { mutableStateOf(false) }
    var selectedStatuses by remember { mutableStateOf<Set<String>>(emptySet()) }
    var maxPrice by remember { mutableStateOf(1000f) }
    var activeFiltersCount by remember { mutableStateOf(0) }
    
    val scope = rememberCoroutineScope()
    
    // Stats
    val totalAssets by remember(devices) { derivedStateOf { devices.size } }
    val liveAssets by remember(devices) { derivedStateOf { devices.count { it.status == "active" } } }
    val uniqueVendors by remember(devices) { derivedStateOf { devices.map { it.vendor_id }.distinct().count() } }
    
    // Dynamic categories
    val categories by remember(devices) {
        derivedStateOf {
            val unique = devices
                .map { it.category }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
            listOf("All") + unique
        }
    }
    
    // Statuses
    // Statuses - Removed maintenance as requested
    val allStatuses = listOf("active", "pending", "review", "blocked")
    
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
                    } else {
                        errorMessage = "Failed to load devices"
                    }
                } else {
                    errorMessage = "Failed to load inventory"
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
        if (selectedStatuses.isNotEmpty()) count++
        if (maxPrice < 1000f) count++
        activeFiltersCount = count
    }
    
    LaunchedEffect(Unit) {
        loadDevices()
    }
    
    // Filter devices
    val filteredDevices = devices.filter { device ->
        val matchesSearch = searchQuery.isEmpty() || 
            device.name.contains(searchQuery, ignoreCase = true) ||
            device.category.contains(searchQuery, ignoreCase = true) ||
            device.vendor_name?.contains(searchQuery, ignoreCase = true) == true
            
        val matchesCategory = selectedCategory == "All" || 
            device.category.equals(selectedCategory, ignoreCase = true)
            
        val matchesStatus = selectedStatuses.isEmpty() ||
            selectedStatuses.any { device.status.equals(it, ignoreCase = true) }
            
        val matchesPrice = device.daily_rate.toFloatOrNull()?.let { it <= maxPrice } ?: true
        
        matchesSearch && matchesCategory && matchesStatus && matchesPrice
    }

    Scaffold(
        containerColor = Color(0xFFF6F8FC),
        topBar = {
            TopAppBar(
                title = { Text("Global Inventory", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { loadDevices() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF6F8FC))
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {

            /* ---------------- STATS ROW ---------------- */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatItem(totalAssets.toString(), "Total Assets", Color.Blue)
                StatItem(liveAssets.toString(), "Live Now", Color(0xFF2E7D32))
                StatItem(uniqueVendors.toString(), "Vendors", Color(0xFF7B1FA2))
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- SEARCH & FILTER ---------------- */
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by device, category, or vendor...") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, null)
                            }
                        }
                    }
                )

                // Filter Button with badge
                Box {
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
                    if (activeFiltersCount > 0) {
                        Badge(
                            modifier = Modifier.align(Alignment.TopEnd),
                            containerColor = Color(0xFF2563EB),
                            contentColor = Color.White
                        ) { Text(activeFiltersCount.toString()) }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            /* ---------------- CATEGORY CHIPS ---------------- */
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
                        label = { Text(category, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2563EB),
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))

            /* ---------------- CONTENT ---------------- */
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF2563EB))
                }
            } else if (errorMessage.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚠️ $errorMessage", color = Color(0xFFD32F2F))
                        Button(onClick = { loadDevices() }) { Text("Retry") }
                    }
                }
            } else if (filteredDevices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📦", fontSize = 48.sp)
                        Text("No devices found", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Text(
                    "${filteredDevices.size} items found", 
                    fontSize = 12.sp, 
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredDevices) { device ->
                        AdminInventoryCard(
                            device = device,
                            onClick = { navController.navigate("admin_device_details/${device.id}") }
                        )
                    }
                }
            }
        }
    }
    
    // Filter Sheet
    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Filters", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(20.dp))
                
                // Status Filter
                Text("Status", fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allStatuses.forEach { status ->
                        FilterChip(
                            selected = status in selectedStatuses,
                            onClick = {
                                selectedStatuses = if (status in selectedStatuses) {
                                    selectedStatuses - status
                                } else {
                                    selectedStatuses + status
                                }
                            },
                            label = { Text(status.replaceFirstChar { it.uppercaseChar() }) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Price
                Text("Max Daily Rate: ₹${maxPrice.toInt()}", fontWeight = FontWeight.SemiBold)
                Slider(
                    value = maxPrice,
                    onValueChange = { maxPrice = it },
                    valueRange = 0f..2000f
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            selectedStatuses = emptySet()
                            maxPrice = 1000f
                        }
                    ) { Text("Reset") }
                    
                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            updateFiltersCount()
                            showFilterSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) { Text("Apply") }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun AdminInventoryCard(
    device: Device,
    onClick: () -> Unit
) {
    val statusColor = when (device.status) {
        "active" -> Color(0xFF2E7D32)
        "pending", "review" -> Color(0xFFF57C00)
        "blocked" -> Color(0xFFD32F2F)
        else -> Color.Gray
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Status Badge
            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.align(Alignment.Start)
            ) {
                Text(
                    text = device.status.uppercase(),
                    color = statusColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp)),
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
                            "desktop" -> Icons.Default.Monitor
                            else -> Icons.Default.Devices
                        },
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Info
            Text(device.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(device.vendor_name ?: "", fontSize = 11.sp, color = Color.Gray, maxLines = 1)
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text("₹${device.daily_rate}/day", color = Color(0xFF2563EB), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        }
    }
}

@Composable
fun StatItem(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, fontSize = 10.sp, color = Color.Gray)
    }
}
