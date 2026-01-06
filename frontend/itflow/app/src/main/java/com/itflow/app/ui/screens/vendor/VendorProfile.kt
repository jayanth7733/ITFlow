@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch

@Composable
fun VendorProfileScreen(
    navController: NavController
) {
    var vendorProfile by remember { mutableStateOf<VendorProfile?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var isEditMode by remember { mutableStateOf(false) }
    
    // Stats
    var totalDevices by remember { mutableStateOf(0) }
    var totalRentals by remember { mutableStateOf(0) }
    
    // Edit fields
    var editCompanyName by remember { mutableStateOf("") }
    var editOwnerName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editGstNumber by remember { mutableStateOf("") }
    
    var isSaving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf("") }
    var saveSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    // Load profile
    fun loadProfile() {
        val vendorId = SessionManager.vendorId
        if (vendorId == null) {
            errorMessage = "Not logged in"
            isLoading = false
            return
        }
        
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorProfile(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    if (result.success && result.vendor != null) {
                        vendorProfile = result.vendor
                        editCompanyName = result.vendor.company_name
                        editOwnerName = result.vendor.owner_name
                        editPhone = result.vendor.phone
                        editGstNumber = result.vendor.gst_number ?: ""
                    } else {
                        errorMessage = result.message ?: "Failed to load profile"
                    }
                } else {
                    errorMessage = "Server error"
                }
                
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    // Save profile
    fun saveProfile() {
        val vendorId = SessionManager.vendorId ?: return
        
        isSaving = true
        saveMessage = ""
        scope.launch {
            try {
                val request = UpdateProfileRequest(
                    vendor_id = vendorId,
                    company_name = editCompanyName,
                    contact_person = editOwnerName,
                    phone = editPhone,
                    gst_number = editGstNumber
                )
                
                val response = ApiClient.apiService.updateVendorProfile(request)
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    saveMessage = result.message
                    saveSuccess = result.success
                    
                    if (result.success) {
                        isEditMode = false
                        loadProfile()
                    }
                } else {
                    saveMessage = "Update failed"
                    saveSuccess = false
                }
            } catch (e: Exception) {
                saveMessage = "Error: ${e.message}"
                saveSuccess = false
            } finally {
                isSaving = false
            }
        }
    }
    
    LaunchedEffect(Unit) {
        loadProfile()
    }

    Scaffold(
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(scrollState)
        ) {
            
            // Gradient Header - Dark Blue for Vendor
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F172A),
                                Color(0xFF1E40AF)
                            )
                        ),
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { 
                            if (isEditMode) isEditMode = false 
                            else navController.popBackStack() 
                        }) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                        }
                        Text(
                            if (isEditMode) "Edit Profile" else "Business Profile",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (!isEditMode && vendorProfile != null) {
                            IconButton(onClick = { isEditMode = true }) {
                                Icon(Icons.Default.Edit, "Edit", tint = Color.White)
                            }
                        } else {
                            Spacer(modifier = Modifier.size(48.dp))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Business,
                            null,
                            tint = Color(0xFF1E40AF),
                            modifier = Modifier.size(45.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = vendorProfile?.company_name ?: "Loading...",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    
                    Text(
                        text = vendorProfile?.email ?: "",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    // Verification Badge
                    val isVerified = vendorProfile?.is_verified == 1
                    val isRejected = vendorProfile?.verification_status == "rejected"
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = when {
                            isVerified -> Color(0xFF22C55E).copy(alpha = 0.2f)
                            isRejected -> Color(0xFFDC2626).copy(alpha = 0.2f)
                            else -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                when {
                                    isVerified -> Icons.Default.Verified
                                    isRejected -> Icons.Default.Cancel
                                    else -> Icons.Default.Schedule
                                },
                                null,
                                tint = when {
                                    isVerified -> Color(0xFF22C55E)
                                    isRejected -> Color(0xFFDC2626)
                                    else -> Color(0xFFF59E0B)
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                when {
                                    isVerified -> "Verified Business"
                                    isRejected -> "Verification Rejected"
                                    else -> "Pending Verification"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            
            // Stats Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-30).dp)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VendorStatCard(
                    value = totalDevices.toString(),
                    label = "Devices",
                    icon = Icons.Default.Devices,
                    modifier = Modifier.weight(1f)
                )
                VendorStatCard(
                    value = totalRentals.toString(),
                    label = "Rentals",
                    icon = Icons.Default.Receipt,
                    modifier = Modifier.weight(1f)
                )
                VendorStatCard(
                    value = vendorProfile?.rating ?: "0.0",
                    label = "Rating",
                    icon = Icons.Default.Star,
                    modifier = Modifier.weight(1f)
                )
            }
            
            // Content
            Column(
                modifier = Modifier
                    .offset(y = (-15).dp)
                    .padding(horizontal = 20.dp)
            ) {
                // Loading State
                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Color(0xFF1E40AF))
                    }
                }
                // Error State
                else if (errorMessage.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Warning, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(errorMessage, color = Color(0xFFD32F2F), textAlign = TextAlign.Center)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { loadProfile() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
                // Profile Content
                else if (vendorProfile != null) {
                    val profile = vendorProfile!!
                    
                    // Rejection Warning
                    if (profile.verification_status == "rejected") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.Warning, null, tint = Color(0xFFD32F2F))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Profile Rejected", fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                                    Text(
                                        "Please update your details with accurate information.",
                                        fontSize = 13.sp,
                                        color = Color(0xFFB71C1C)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    TextButton(
                                        onClick = { isEditMode = true },
                                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFD32F2F))
                                    ) {
                                        Text("Update Now")
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    
                    // Save Message
                    if (saveMessage.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (saveSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    if (saveSuccess) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    null,
                                    tint = if (saveSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    saveMessage,
                                    color = if (saveSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                                    fontSize = 13.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Edit Mode
                    if (isEditMode) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    "Edit Business Details",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                                
                                Spacer(modifier = Modifier.height(16.dp))
                                
                                OutlinedTextField(
                                    value = editCompanyName,
                                    onValueChange = { editCompanyName = it },
                                    label = { Text("Company Name") },
                                    leadingIcon = { Icon(Icons.Default.Business, null, tint = Color(0xFF1E40AF)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                OutlinedTextField(
                                    value = editOwnerName,
                                    onValueChange = { editOwnerName = it },
                                    label = { Text("Owner Name") },
                                    leadingIcon = { Icon(Icons.Default.Person, null, tint = Color(0xFF1E40AF)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                OutlinedTextField(
                                    value = editPhone,
                                    onValueChange = { editPhone = it },
                                    label = { Text("Phone Number") },
                                    leadingIcon = { Icon(Icons.Default.Phone, null, tint = Color(0xFF1E40AF)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                
                                Spacer(modifier = Modifier.height(12.dp))
                                
                                OutlinedTextField(
                                    value = editGstNumber,
                                    onValueChange = { editGstNumber = it },
                                    label = { Text("GST Number") },
                                    leadingIcon = { Icon(Icons.Default.Badge, null, tint = Color(0xFF1E40AF)) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                
                                Spacer(modifier = Modifier.height(24.dp))
                                
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    OutlinedButton(
                                        onClick = { isEditMode = false },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Cancel")
                                    }
                                    
                                    Button(
                                        onClick = { saveProfile() },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E40AF)),
                                        enabled = !isSaving,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        if (isSaving) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text("Save Changes")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // View Mode
                    else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column(modifier = Modifier.padding(4.dp)) {
                                VendorDetailRow(Icons.Default.Person, "Owner Name", profile.owner_name)
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorDetailRow(Icons.Default.Phone, "Phone", profile.phone)
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorDetailRow(Icons.Default.Email, "Email", profile.email)
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorDetailRow(Icons.Default.Badge, "GST Number", profile.gst_number ?: "Not provided")
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorDetailRow(Icons.Default.CalendarToday, "Member Since", profile.created_at?.take(10) ?: "N/A")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // Quick Links
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            Column {
                                VendorQuickLinkRow(
                                    icon = Icons.Default.Inventory,
                                    title = "My Devices",
                                    onClick = { navController.navigate("vendor_devices") }
                                )
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorQuickLinkRow(
                                    icon = Icons.Default.Receipt,
                                    title = "Rental Orders",
                                    onClick = { navController.navigate("vendor_rentals") }
                                )
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorQuickLinkRow(
                                    icon = Icons.Default.SupportAgent,
                                    title = "Support",
                                    onClick = { navController.navigate("vendor_support") }
                                )
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorQuickLinkRow(
                                    icon = Icons.Default.Lock,
                                    title = "Change Password",
                                    onClick = { navController.navigate("change_password/vendor") }
                                )
                                Divider(modifier = Modifier.padding(horizontal = 16.dp))
                                VendorQuickLinkRow(
                                    icon = Icons.Default.Logout,
                                    title = "Logout",
                                    color = Color(0xFFDC2626),
                                    onClick = {
                                        SessionManager.clearVendorSession()
                                        navController.navigate("role_selection") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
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
private fun VendorDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF1E40AF).copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color(0xFF1E40AF), modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.Black)
        }
    }
}

@Composable
private fun VendorQuickLinkRow(
    icon: ImageVector,
    title: String,
    color: Color = Color.Black,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = color, modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
        }
    }
}
