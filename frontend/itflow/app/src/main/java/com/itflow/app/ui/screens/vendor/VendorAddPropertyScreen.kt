@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

/**
 * Full Page Screen for Adding/Editing Properties (Spaces) with Image Upload
 */
@Composable
fun VendorAddPropertyScreen(
    navController: NavController,
    propertyId: Int? = null // null for add, property id for edit
) {
    val isEditMode = propertyId != null && propertyId > 0
    val context = LocalContext.current
    
    var property by remember { mutableStateOf<RentalProperty?>(null) }
    var isLoading by remember { mutableStateOf(isEditMode) }
    var isSaving by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    // Form fields
    val propertyTypes = listOf("Innovation Lab", "Meeting Room", "Conference Hall", "Co-working Space", "Training Room", "Other")
    val availableAmenities = listOf(
        "WiFi", "AC", "Projector", "Whiteboard", "TV/Display",
        "Video Conferencing", "Coffee/Tea", "Parking", "Power Backup", "Cafeteria"
    )
    
    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(propertyTypes[0]) }
    var typeExpanded by remember { mutableStateOf(false) }
    var capacity by remember { mutableStateOf("10") }
    var hourlyRate by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var selectedAmenities by remember { mutableStateOf<Set<String>>(emptySet()) }
    var location by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf<String?>(null) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            isUploading = true
            errorMessage = ""
            scope.launch {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val tempFile = File.createTempFile("upload_", ".jpg", context.cacheDir)
                    tempFile.outputStream().use { output ->
                        inputStream?.copyTo(output)
                    }
                    
                    val requestFile = tempFile.asRequestBody("image/*".toMediaTypeOrNull())
                    val imagePart = MultipartBody.Part.createFormData("image", tempFile.name, requestFile)
                    val typePart = "property".toRequestBody("text/plain".toMediaTypeOrNull())
                    
                    val response = ApiClient.apiService.uploadImage(imagePart, typePart)
                    if (response.isSuccessful && response.body()?.success == true) {
                        imageUrl = response.body()!!.image_url
                    } else {
                        errorMessage = response.body()?.message ?: "Upload failed"
                    }
                    tempFile.delete()
                } catch (e: Exception) {
                    errorMessage = "Upload error: ${e.message}"
                } finally {
                    isUploading = false
                }
            }
        }
    }
    
    // Load property if editing
    LaunchedEffect(propertyId) {
        if (isEditMode) {
            try {
                val vendorId = SessionManager.vendorId ?: return@LaunchedEffect
                val response = ApiClient.apiService.getVendorProperties(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    property = response.body()!!.properties.find { it.id == propertyId }
                    property?.let {
                        name = it.name
                        selectedType = it.property_type
                        capacity = it.capacity.toString()
                        hourlyRate = it.hourly_rate
                        dailyRate = it.daily_rate ?: ""
                        location = it.location ?: ""
                        desc = it.description ?: ""
                        imageUrl = it.image_url
                        // Parse amenities
                        selectedAmenities = it.amenities?.split(",")?.map { a -> a.trim() }?.filter { a -> a.isNotEmpty() }?.toSet() ?: emptySet()
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load property: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Save property
    fun saveProperty() {
        if (name.isBlank() || hourlyRate.isBlank()) {
            errorMessage = "Name and hourly rate are required"
            return
        }
        
        isSaving = true
        errorMessage = ""
        
        val amenitiesString = selectedAmenities.joinToString(", ")
        
        scope.launch {
            try {
                val vendorId = SessionManager.vendorId ?: return@launch
                
                if (isEditMode && propertyId != null) {
                    // Update existing property
                    val request = UpdatePropertyRequest(
                        property_id = propertyId,
                        name = name,
                        property_type = selectedType,
                        capacity = capacity.toIntOrNull() ?: 10,
                        hourly_rate = hourlyRate.toDoubleOrNull() ?: 0.0,
                        daily_rate = dailyRate.toDoubleOrNull(),
                        amenities = amenitiesString.ifBlank { null },
                        location = location.ifBlank { null },
                        description = desc.ifBlank { null },
                        image_url = imageUrl
                    )
                    val response = ApiClient.apiService.updateProperty(request)
                    if (response.isSuccessful && response.body()?.success == true) {
                        navController.popBackStack()
                    } else {
                        errorMessage = response.body()?.message ?: "Failed to update"
                    }
                } else {
                    // Add new property
                    val request = AddPropertyRequest(
                        vendor_id = vendorId,
                        name = name,
                        property_type = selectedType,
                        capacity = capacity.toIntOrNull() ?: 10,
                        hourly_rate = hourlyRate.toDoubleOrNull() ?: 0.0,
                        daily_rate = dailyRate.toDoubleOrNull(),
                        amenities = amenitiesString.ifBlank { null },
                        location = location.ifBlank { null },
                        description = desc.ifBlank { null },
                        image_url = imageUrl
                    )
                    val response = ApiClient.apiService.addProperty(request)
                    if (response.isSuccessful && response.body()?.success == true) {
                        navController.popBackStack()
                    } else {
                        errorMessage = response.body()?.message ?: "Failed to add"
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isSaving = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditMode) "Edit Property" else "Add New Property") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Button(
                    onClick = { saveProperty() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    enabled = !isSaving && !isUploading && name.isNotBlank() && hourlyRate.isNotBlank()
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            if (isEditMode) Icons.Default.Save else Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (isEditMode) "Save Changes" else "Add Property",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Error message
                if (errorMessage.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("⚠️", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(errorMessage, color = Color(0xFFD32F2F))
                        }
                    }
                }
                
                // Image Upload Section
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Space Image",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF2563EB)
                        )
                        Text(
                            "Add a photo of your space",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(2.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                                .background(Color(0xFFFAFAFA))
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isUploading -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(40.dp),
                                            color = Color(0xFF2563EB)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Uploading...", color = Color.Gray)
                                    }
                                }
                                imageUrl != null || selectedImageUri != null -> {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(imageUrl ?: selectedImageUri)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = "Space image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.3f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = Color.White
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Edit,
                                                    null,
                                                    tint = Color(0xFF2563EB),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Change", color = Color(0xFF2563EB), fontWeight = FontWeight.Medium)
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.AddAPhoto,
                                            null,
                                            tint = Color(0xFF2563EB),
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            "Tap to add image",
                                            color = Color(0xFF2563EB),
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            "JPG, PNG up to 5MB",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Property Info
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Property Information", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2563EB))
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Property Name *") },
                            placeholder = { Text("e.g., Innovation Lab A") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.MeetingRoom, null, tint = Color(0xFF2563EB)) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Type Dropdown
                        Text("Property Type", fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        ExposedDropdownMenuBox(
                            expanded = typeExpanded,
                            onExpandedChange = { typeExpanded = !typeExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedType,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB))
                            )
                            ExposedDropdownMenu(
                                expanded = typeExpanded,
                                onDismissRequest = { typeExpanded = false }
                            ) {
                                propertyTypes.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type) },
                                        onClick = { selectedType = type; typeExpanded = false }
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = location,
                            onValueChange = { location = it },
                            label = { Text("Location") },
                            placeholder = { Text("e.g., Building A, Floor 2") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.LocationOn, null, tint = Color(0xFF2563EB)) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // Pricing & Capacity
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Pricing & Capacity", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2563EB))
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = hourlyRate,
                                onValueChange = { hourlyRate = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("Hourly Rate *") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                leadingIcon = { Text("₹", color = Color(0xFF2563EB), fontWeight = FontWeight.Bold) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(12.dp)
                            )
                            
                            OutlinedTextField(
                                value = dailyRate,
                                onValueChange = { dailyRate = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("Daily Rate") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                leadingIcon = { Text("₹", color = Color(0xFF2563EB), fontWeight = FontWeight.Bold) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB)),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = capacity,
                            onValueChange = { capacity = it.filter { c -> c.isDigit() } },
                            label = { Text("Capacity (people)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.People, null, tint = Color(0xFF2563EB)) },
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // Amenities
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Amenities", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2563EB))
                            if (selectedAmenities.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF2563EB)
                                ) {
                                    Text(
                                        "${selectedAmenities.size} selected",
                                        fontSize = 11.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text("Tap to select amenities available in this space", fontSize = 12.sp, color = Color.Gray)
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Amenities Grid - 2 columns
                        val amenitiesWithIcons = listOf(
                            "WiFi" to Icons.Default.Wifi,
                            "AC" to Icons.Default.AcUnit,
                            "Projector" to Icons.Default.Videocam,
                            "Whiteboard" to Icons.Default.Dashboard,
                            "TV/Display" to Icons.Default.Tv,
                            "Video Conferencing" to Icons.Default.VideoCall,
                            "Coffee/Tea" to Icons.Default.Coffee,
                            "Parking" to Icons.Default.LocalParking,
                            "Power Backup" to Icons.Default.Power,
                            "Cafeteria" to Icons.Default.Restaurant
                        )
                        
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            amenitiesWithIcons.chunked(2).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { (amenity, icon) ->
                                        val isSelected = selectedAmenities.contains(amenity)
                                        Card(
                                            modifier = Modifier
                                                .weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
                                            ),
                                            onClick = {
                                                selectedAmenities = if (isSelected) {
                                                    selectedAmenities - amenity
                                                } else {
                                                    selectedAmenities + amenity
                                                }
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    icon,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp),
                                                    tint = if (isSelected) Color(0xFF2563EB) else Color.Gray
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    amenity,
                                                    fontSize = 13.sp,
                                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                                                    color = if (isSelected) Color(0xFF2563EB) else Color.DarkGray,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isSelected) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = "Selected",
                                                        modifier = Modifier.size(18.dp),
                                                        tint = Color(0xFF2563EB)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    // Fill empty space if odd number of items in last row
                                    if (rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Description
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Description", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF2563EB))
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            label = { Text("Property Description (Optional)") },
                            placeholder = { Text("Describe the space, features, equipment available...") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }

                // Extra space for bottom bar
                Spacer(modifier = Modifier.height(72.dp))
            }
        }
    }
}
