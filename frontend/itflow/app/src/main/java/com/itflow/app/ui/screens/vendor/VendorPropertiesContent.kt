@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
 * Vendor Properties Content - Manage Rental Spaces
 */
@Composable
fun VendorPropertiesContent(
    rootNavController: NavController
) {
    var properties by remember { mutableStateOf<List<RentalProperty>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var deleteProperty by remember { mutableStateOf<RentalProperty?>(null) }
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    fun loadProperties() {
        val vendorId = SessionManager.vendorId ?: return
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorProperties(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    properties = response.body()!!.properties
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isLoading = false
            }
        }
    }
    
    fun deletePropertyAction(propertyId: Int) {
        scope.launch {
            try {
                val request = UpdatePropertyRequest(property_id = propertyId, action = "delete")
                val response = ApiClient.apiService.updateProperty(request)
                if (response.isSuccessful && response.body() != null) {
                    actionMessage = response.body()!!.message
                    actionSuccess = response.body()!!.success
                    if (actionSuccess) loadProperties()
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            }
            deleteProperty = null
        }
    }
    
    LaunchedEffect(Unit) { loadProperties() }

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
                            Color(0xFF7C3AED),
                            Color(0xFFA855F7)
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
                        "My Spaces",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "${properties.size} spaces • ${properties.count { it.status == "available" }} available",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = { loadProperties() },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.2f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    FloatingActionButton(
                        onClick = { rootNavController.navigate("vendor_add_property") },
                        containerColor = Color.White,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Add, "Add", tint = Color(0xFF7C3AED))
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
            SpaceStatCard(
                value = properties.size.toString(),
                label = "Total",
                icon = Icons.Default.MeetingRoom,
                color = Color(0xFF7C3AED),
                modifier = Modifier.weight(1f)
            )
            SpaceStatCard(
                value = properties.count { it.status == "available" }.toString(),
                label = "Available",
                icon = Icons.Default.CheckCircle,
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Message
        if (actionMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Text(if (actionSuccess) "\u2705" else "\u26a0\ufe0f")
                    Spacer(Modifier.width(8.dp))
                    Text(actionMessage, fontSize = 13.sp, color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        
        // Content
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (properties.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("\uD83C\uDFE2", fontSize = 48.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No properties yet", fontWeight = FontWeight.Bold)
                    Text("Add spaces for users to rent", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(properties) { property ->
                    PropertyCard(
                        property = property,
                        onEdit = { rootNavController.navigate("vendor_add_property/${property.id}") },
                        onDelete = { deleteProperty = property }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
    
    // Delete confirmation
    deleteProperty?.let { property ->
        AlertDialog(
            onDismissRequest = { deleteProperty = null },
            title = { Text("Delete Property") },
            text = { Text("Delete \"${property.name}\"?") },
            confirmButton = {
                Button(
                    onClick = { deletePropertyAction(property.id) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteProperty = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SpaceStatCard(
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
private fun PropertyCard(property: RentalProperty, onEdit: () -> Unit, onDelete: () -> Unit) {
    val statusColor = when (property.status) {
        "available" -> Color(0xFF2E7D32)
        "maintenance" -> Color(0xFFFF9800)
        else -> Color(0xFFD32F2F)
    }
    
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(12.dp)) {
            // Property Image
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF5F0FF)),
                contentAlignment = Alignment.Center
            ) {
                if (!property.image_url.isNullOrEmpty()) {
                    AsyncImage(
                        model = property.image_url,
                        contentDescription = property.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.MeetingRoom,
                        contentDescription = null,
                        modifier = Modifier.size(36.dp),
                        tint = Color(0xFF7C3AED)
                    )
                }
            }
            
            Spacer(Modifier.width(12.dp))
            
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(property.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(property.property_type, fontSize = 12.sp, color = Color.Gray)
                    }
                    Surface(shape = RoundedCornerShape(20.dp), color = statusColor.copy(alpha = 0.1f)) {
                        Text(property.status.replaceFirstChar { it.uppercaseChar() }, color = statusColor, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("₹${property.hourly_rate}/hr", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF7C3AED))
                        Text("Capacity: ${property.capacity}", fontSize = 11.sp, color = Color.Gray)
                    }
                    Row {
                        IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.Edit, "Edit", tint = Color(0xFF2563EB), modifier = Modifier.size(20.dp)) }
                        IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) { Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(20.dp)) }
                    }
                }
                if (!property.location.isNullOrEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, Modifier.size(12.dp), tint = Color.Gray)
                        Spacer(Modifier.width(4.dp))
                        Text(property.location, fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyDialog(
    property: RentalProperty?,
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, capacity: Int, hourlyRate: Double, dailyRate: Double, amenities: String, location: String, desc: String) -> Unit
) {
    val propertyTypes = listOf("Innovation Lab", "Meeting Room", "Conference Hall", "Co-working Space", "Training Room", "Other")
    val availableAmenities = listOf(
        "WiFi", "AC", "Projector", "Whiteboard", "TV/Display", 
        "Video Conferencing", "Coffee/Tea", "Parking", "Power Backup", "Cafeteria"
    )
    
    var name by remember { mutableStateOf(property?.name ?: "") }
    var selectedType by remember { mutableStateOf(property?.property_type ?: propertyTypes[0]) }
    var typeExpanded by remember { mutableStateOf(false) }
    var capacity by remember { mutableStateOf(property?.capacity?.toString() ?: "10") }
    var hourlyRate by remember { mutableStateOf(property?.hourly_rate ?: "") }
    var dailyRate by remember { mutableStateOf(property?.daily_rate ?: "") }
    
    // Parse existing amenities into a set
    val initialAmenities = property?.amenities?.split(",")?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet() ?: emptySet()
    var selectedAmenities by remember { mutableStateOf(initialAmenities) }
    
    var location by remember { mutableStateOf(property?.location ?: "") }
    var desc by remember { mutableStateOf(property?.description ?: "") }
    
    val scrollState = rememberScrollState()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (property == null) "Add Property" else "Edit Property", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB)) },
        text = {
            Column(modifier = Modifier.verticalScroll(scrollState)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Property Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB)))
                
                Spacer(Modifier.height(8.dp))
                
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = !typeExpanded }) {
                    OutlinedTextField(value = selectedType, onValueChange = {}, readOnly = true, label = { Text("Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) }, modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        propertyTypes.forEach { type ->
                            DropdownMenuItem(text = { Text(type) }, onClick = { selectedType = type; typeExpanded = false })
                        }
                    }
                }
                
                Spacer(Modifier.height(8.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = capacity, onValueChange = { capacity = it.filter { c -> c.isDigit() } }, label = { Text("Capacity") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = hourlyRate, onValueChange = { hourlyRate = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("₹/Hour") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                
                Spacer(Modifier.height(8.dp))
                
                OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                
                Spacer(Modifier.height(12.dp))
                
                // Amenities multi-select
                Text("Amenities", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
                Spacer(Modifier.height(8.dp))
                
                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableAmenities.take(5).forEach { amenity ->
                        FilterChip(
                            selected = selectedAmenities.contains(amenity),
                            onClick = {
                                selectedAmenities = if (selectedAmenities.contains(amenity)) {
                                    selectedAmenities - amenity
                                } else {
                                    selectedAmenities + amenity
                                }
                            },
                            label = { Text(amenity, fontSize = 11.sp) },
                            modifier = Modifier.height(32.dp)
                        )
                    }
                }
                
                Spacer(Modifier.height(6.dp))
                
                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableAmenities.drop(5).forEach { amenity ->
                        FilterChip(
                            selected = selectedAmenities.contains(amenity),
                            onClick = {
                                selectedAmenities = if (selectedAmenities.contains(amenity)) {
                                    selectedAmenities - amenity
                                } else {
                                    selectedAmenities + amenity
                                }
                            },
                            label = { Text(amenity, fontSize = 11.sp) },
                            modifier = Modifier.height(32.dp)
                        )
                    }
                }
                
                if (selectedAmenities.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Selected: ${selectedAmenities.joinToString(", ")}",
                        fontSize = 11.sp,
                        color = Color(0xFF2563EB)
                    )
                }
                
                Spacer(Modifier.height(8.dp))
                
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = {
            val amenitiesString = selectedAmenities.joinToString(", ")
            Button(
                onClick = { onSave(name, selectedType, capacity.toIntOrNull() ?: 10, hourlyRate.toDoubleOrNull() ?: 0.0, dailyRate.toDoubleOrNull() ?: 0.0, amenitiesString, location, desc) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                enabled = name.isNotBlank() && hourlyRate.isNotBlank()
            ) { Text(if (property == null) "Add" else "Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
