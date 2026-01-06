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
 * Vendor Profile Content - Premium UI with gradient header
 */
@Composable
fun VendorProfileContent(
    rootNavController: NavController
) {
    var vendorProfile by remember { mutableStateOf<VendorProfile?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var isEditMode by remember { mutableStateOf(false) }
    
    var editCompanyName by remember { mutableStateOf("") }
    var editOwnerName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editGstNumber by remember { mutableStateOf("") }
    
    var isSaving by remember { mutableStateOf(false) }
    var saveMessage by remember { mutableStateOf("") }
    var saveSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    fun loadProfile() {
        val vendorId = SessionManager.vendorId ?: return
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorProfile(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    vendorProfile = response.body()!!.vendor
                    vendorProfile?.let {
                        editCompanyName = it.company_name
                        editOwnerName = it.owner_name
                        editPhone = it.phone
                        editGstNumber = it.gst_number ?: ""
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    fun saveProfile() {
        val vendorId = SessionManager.vendorId ?: return
        isSaving = true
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
                if (response.isSuccessful) {
                    saveMessage = response.body()?.message ?: "Updated"
                    saveSuccess = response.body()?.success ?: false
                    if (saveSuccess) {
                        isEditMode = false
                        loadProfile()
                    }
                }
            } catch (e: Exception) {
                saveMessage = "Error: ${e.message}"
                saveSuccess = false
            } finally {
                isSaving = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadProfile() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FC))
            .verticalScroll(scrollState)
    ) {
        // Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E40AF)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Row - Title and Edit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isEditMode) "Edit Profile" else "My Profile",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!isEditMode && vendorProfile != null) {
                        IconButton(onClick = { isEditMode = true }) {
                            Icon(Icons.Default.Edit, "Edit", tint = Color.White)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .shadow(8.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Business,
                        null,
                        tint = Color(0xFF1E40AF),
                        modifier = Modifier.size(40.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    vendorProfile?.company_name ?: "Loading...",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                
                Text(
                    vendorProfile?.email ?: "",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
        
        // Verification Badge Card (offset into gradient)
        if (vendorProfile != null) {
            val profile = vendorProfile!!
            val isVerified = profile.is_verified == 1
            val isRejected = profile.verification_status == "rejected"
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp, bottom = 12.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        isVerified -> Color(0xFFE8F5E9)
                        isRejected -> Color(0xFFFFEBEE)
                        else -> Color(0xFFFFF3E0)
                    }
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            when {
                                isVerified -> Icons.Default.Verified
                                isRejected -> Icons.Default.Cancel
                                else -> Icons.Default.Schedule
                            },
                            null,
                            tint = when {
                                isVerified -> Color(0xFF2E7D32)
                                isRejected -> Color(0xFFD32F2F)
                                else -> Color(0xFFFF9800)
                            },
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                when {
                                    isVerified -> "Verified Business"
                                    isRejected -> "Verification Rejected"
                                    else -> "Pending Verification"
                                },
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isVerified -> Color(0xFF2E7D32)
                                    isRejected -> Color(0xFFD32F2F)
                                    else -> Color(0xFFE65100)
                                }
                            )
                            Text(
                                when {
                                    isVerified -> "Your business is verified"
                                    isRejected -> "Your application was rejected"
                                    else -> "Under admin review"
                                },
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                        if (isRejected) {
                            TextButton(onClick = { isEditMode = true }) {
                                Text("Update", color = Color(0xFFD32F2F))
                            }
                        }
                    }
                    
                    // Show rejection reason if rejected
                    if (isRejected && !profile.rejection_reason.isNullOrEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = Color(0xFFFFCDD2))
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Info,
                                        null,
                                        tint = Color(0xFFD32F2F),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Reason for Rejection:",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = Color(0xFFD32F2F)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    profile.rejection_reason,
                                    fontSize = 14.sp,
                                    color = Color(0xFF424242),
                                    lineHeight = 20.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Please update your profile and documentation to address the above issues.",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }
        }
        
        // Content
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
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
            
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF1E40AF))
                }
            } else if (vendorProfile != null) {
                val profile = vendorProfile!!
                
                if (isEditMode) {
                    // Edit Mode
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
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
                                label = { Text("Phone") },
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
                } else {
                    // View Mode - Details Card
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
                            VendorDetailRow(Icons.Default.Star, "Rating", profile.rating ?: "0.0")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Quick Links Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column {
                            QuickLinkRow(
                                icon = Icons.Default.Analytics,
                                title = "View Analytics",
                                onClick = { rootNavController.navigate("vendor_analytics") }
                            )
                            Divider(modifier = Modifier.padding(horizontal = 16.dp))
                            QuickLinkRow(
                                icon = Icons.Default.SupportAgent,
                                title = "Support",
                                onClick = { rootNavController.navigate("vendor_support") }
                            )
                            Divider(modifier = Modifier.padding(horizontal = 16.dp))
                            QuickLinkRow(
                                icon = Icons.Default.Logout,
                                title = "Logout",
                                color = Color(0xFFDC2626),
                                onClick = {
                                    SessionManager.clearVendorSession()
                                    rootNavController.navigate("role_selection") {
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
private fun QuickLinkRow(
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
