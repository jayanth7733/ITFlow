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
 * Full Page Screen for Adding/Editing Devices with Image Upload
 */
@Composable
fun VendorAddDeviceScreen(
    navController: NavController,
    deviceId: Int? = null // null for add, device id for edit
) {
    val isEditMode = deviceId != null && deviceId > 0
    val context = LocalContext.current
    
    var device by remember { mutableStateOf<Device?>(null) }
    var isLoading by remember { mutableStateOf(isEditMode) }
    var isSaving by remember { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    
    // Form fields
    val categories = listOf(
        "Laptop", "Desktop", "Monitor", "Printer", "Scanner",
        "Projector", "Camera", "Server", "Networking", "Audio/Video", "Other"
    )
    
    var name by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(categories[0]) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var rate by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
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
            // Upload the image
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
                    val typePart = "device".toRequestBody("text/plain".toMediaTypeOrNull())
                    
                    val response = ApiClient.apiService.uploadImage(imagePart, typePart)
                    if (response.isSuccessful && response.body()?.success == true) {
                        imageUrl = response.body()!!.image_url
                        successMessage = "Image uploaded!"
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
    
    // Load device if editing
    LaunchedEffect(deviceId) {
        if (isEditMode) {
            try {
                val vendorId = SessionManager.vendorId ?: return@LaunchedEffect
                val response = ApiClient.apiService.getVendorDevices(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    device = response.body()!!.inventory.find { it.id == deviceId }
                    device?.let {
                        name = it.name
                        selectedCategory = it.category
                        rate = it.daily_rate
                        qty = it.quantity.toString()
                        desc = it.description ?: ""
                        imageUrl = it.image_url
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Failed to load device: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Save device
    fun saveDevice() {
        if (name.isBlank() || rate.isBlank()) {
            errorMessage = "Name and rate are required"
            return
        }
        
        isSaving = true
        errorMessage = ""
        
        scope.launch {
            try {
                val vendorId = SessionManager.vendorId ?: return@launch
                
                if (isEditMode && deviceId != null) {
                    // Update existing device
                    val request = UpdateDeviceRequest(
                        device_id = deviceId,
                        name = name,
                        category = selectedCategory,
                        daily_rate = rate.toDoubleOrNull() ?: 0.0,
                        quantity = qty.toIntOrNull() ?: 1,
                        description = desc.ifBlank { null },
                        image_url = imageUrl
                    )
                    val response = ApiClient.apiService.updateDevice(request)
                    if (response.isSuccessful && response.body()?.success == true) {
                        successMessage = "Device updated successfully!"
                        navController.popBackStack()
                    } else {
                        errorMessage = response.body()?.message ?: "Failed to update"
                    }
                } else {
                    // Add new device
                    val request = AddDeviceRequest(
                        vendor_id = vendorId,
                        name = name,
                        category = selectedCategory,
                        daily_rate = rate.toDoubleOrNull() ?: 0.0,
                        quantity = qty.toIntOrNull() ?: 1,
                        description = desc.ifBlank { null },
                        image_url = imageUrl
                    )
                    val response = ApiClient.apiService.addDevice(request)
                    if (response.isSuccessful && response.body()?.success == true) {
                        successMessage = "Device added successfully!"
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
                title = { Text(if (isEditMode) "Edit Device" else "Add New Device") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = Color.White
            ) {
                Button(
                    onClick = { saveDevice() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    enabled = !isSaving && !isUploading && name.isNotBlank() && rate.isNotBlank()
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
                            if (isEditMode) "Save Changes" else "Add Device",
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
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
                // Error/Success messages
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
                            "Device Image",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF2563EB)
                        )
                        Text(
                            "Add a photo of your device",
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
                                        contentDescription = "Device image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    // Overlay change button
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

                // Device Name
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Device Information",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF2563EB)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Device Name *") },
                            placeholder = { Text("e.g., MacBook Pro 16\"") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Default.Devices, null, tint = Color(0xFF2563EB))
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2563EB),
                                focusedLabelColor = Color(0xFF2563EB)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Category Dropdown
                        Text("Category", fontSize = 14.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        ExposedDropdownMenuBox(
                            expanded = categoryExpanded,
                            onExpandedChange = { categoryExpanded = !categoryExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedCategory,
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                                leadingIcon = {
                                    Icon(
                                        when (selectedCategory.lowercase()) {
                                            "laptop" -> Icons.Default.Laptop
                                            "desktop" -> Icons.Default.Computer
                                            "monitor" -> Icons.Default.DesktopWindows
                                            "printer" -> Icons.Default.Print
                                            "projector" -> Icons.Default.Videocam
                                            "camera" -> Icons.Default.CameraAlt
                                            else -> Icons.Default.Devices
                                        },
                                        null,
                                        tint = Color(0xFF2563EB)
                                    )
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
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
                                                    "projector" -> Icons.Default.Videocam
                                                    "camera" -> Icons.Default.CameraAlt
                                                    else -> Icons.Default.Devices
                                                },
                                                null,
                                                tint = Color(0xFF2563EB)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Pricing & Quantity
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Pricing & Availability",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF2563EB)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = rate,
                                onValueChange = { rate = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text("Daily Rate *") },
                                placeholder = { Text("500") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                leadingIcon = { Text("₹", color = Color(0xFF2563EB), fontWeight = FontWeight.Bold) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2563EB),
                                    focusedLabelColor = Color(0xFF2563EB)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            
                            OutlinedTextField(
                                value = qty,
                                onValueChange = { qty = it.filter { c -> c.isDigit() } },
                                label = { Text("Quantity") },
                                placeholder = { Text("1") },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                leadingIcon = {
                                    Icon(Icons.Default.Inventory, null, tint = Color(0xFF2563EB))
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF2563EB),
                                    focusedLabelColor = Color(0xFF2563EB)
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        
                        // Rented info for editing
                        if (device?.status == "rented") {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Info, null, tint = Color(0xFFFF9800), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("This device is currently rented out", fontSize = 13.sp, color = Color(0xFFE65100))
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
                        Text(
                            "Additional Details",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color(0xFF2563EB)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        OutlinedTextField(
                            value = desc,
                            onValueChange = { desc = it },
                            label = { Text("Description (Optional)") },
                            placeholder = { Text("Enter device specifications, condition, etc.") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF2563EB),
                                focusedLabelColor = Color(0xFF2563EB)
                            ),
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
