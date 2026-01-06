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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.ApiClient
import com.itflow.app.network.SendOtpRequest
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorCreateAccountScreen(
    navController: NavController
) {
    val context = LocalContext.current
    
    var companyName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var gstNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    // ID Proof upload states
    var idProofUri by remember { mutableStateOf<Uri?>(null) }
    var idProofUrl by remember { mutableStateOf<String?>(null) }
    var isUploadingIdProof by remember { mutableStateOf(false) }
    var idProofFileName by remember { mutableStateOf("") }
    
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    // Document picker launcher
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            idProofUri = it
            // Get file name
            val cursor = context.contentResolver.query(it, null, null, null, null)
            cursor?.use { c ->
                if (c.moveToFirst()) {
                    val nameIndex = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        idProofFileName = c.getString(nameIndex)
                    }
                }
            }
            
            // Upload the document
            isUploadingIdProof = true
            errorMessage = ""
            scope.launch {
                try {
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val extension = idProofFileName.substringAfterLast(".", "jpg")
                    val tempFile = File.createTempFile("id_proof_", ".$extension", context.cacheDir)
                    tempFile.outputStream().use { output ->
                        inputStream?.copyTo(output)
                    }
                    
                    val mimeType = when (extension.lowercase()) {
                        "pdf" -> "application/pdf"
                        "png" -> "image/png"
                        "jpg", "jpeg" -> "image/jpeg"
                        else -> "application/octet-stream"
                    }
                    
                    val requestFile = tempFile.asRequestBody(mimeType.toMediaTypeOrNull())
                    val imagePart = MultipartBody.Part.createFormData("image", tempFile.name, requestFile)
                    val typePart = "id_proof".toRequestBody("text/plain".toMediaTypeOrNull())
                    
                    val response = ApiClient.apiService.uploadImage(imagePart, typePart)
                    if (response.isSuccessful && response.body()?.success == true) {
                        idProofUrl = response.body()!!.image_url
                        successMessage = "ID Proof uploaded successfully!"
                    } else {
                        errorMessage = response.body()?.message ?: "Upload failed"
                    }
                    tempFile.delete()
                } catch (e: Exception) {
                    errorMessage = "Upload error: ${e.message}"
                } finally {
                    isUploadingIdProof = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .verticalScroll(scrollState)
            .padding(20.dp)
    ) {

        // Back Arrow
        Icon(
            imageVector = Icons.Default.ArrowBack,
            contentDescription = "Back",
            modifier = Modifier
                .size(28.dp)
                .clickable { navController.popBackStack() },
            tint = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Create Vendor Account",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )

        Text(
            text = "Register as an IT equipment provider",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Form Fields
        VendorInputField(
            label = "Company Name",
            value = companyName,
            onValueChange = { companyName = it; errorMessage = "" }
        )

        VendorInputField(
            label = "Owner/Contact Name",
            value = ownerName,
            onValueChange = { ownerName = it; errorMessage = "" }
        )

        VendorInputField(
            label = "Email Address",
            value = email,
            onValueChange = { email = it; errorMessage = "" }
        )

        VendorInputField(
            label = "Phone Number",
            value = phone,
            onValueChange = { phone = it; errorMessage = "" }
        )

        VendorInputField(
            label = "GST Number",
            value = gstNumber,
            onValueChange = { gstNumber = it; errorMessage = "" }
        )

        // ID Proof Upload Section
        Column {
            Text(text = "ID Proof (Aadhaar/PAN/Driving License)", fontSize = 13.sp, color = Color.Black)
            Text(text = "Upload image or PDF", fontSize = 11.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(2.dp, if (idProofUrl != null) Color(0xFF2E7D32) else Color(0xFFE0E0E0), RoundedCornerShape(14.dp))
                    .background(if (idProofUrl != null) Color(0xFFE8F5E9) else Color(0xFFFAFAFA))
                    .clickable { documentPickerLauncher.launch("*/*") },
                contentAlignment = Alignment.Center
            ) {
                when {
                    isUploadingIdProof -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp),
                                color = Color(0xFF2563EB)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Uploading...", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    idProofUrl != null -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    "ID Proof Uploaded",
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                                Text(
                                    idProofFileName.take(30) + if (idProofFileName.length > 30) "..." else "",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            TextButton(onClick = { documentPickerLauncher.launch("*/*") }) {
                                Text("Change", fontSize = 12.sp)
                            }
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Upload,
                                contentDescription = null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Tap to upload ID proof",
                                color = Color(0xFF2563EB),
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp
                            )
                            Text(
                                "JPG, PNG, PDF (max 5MB)",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        VendorPasswordField(
            label = "Password",
            value = password,
            onValueChange = { password = it; errorMessage = "" }
        )

        VendorPasswordField(
            label = "Confirm Password",
            value = confirmPassword,
            onValueChange = { confirmPassword = it; errorMessage = "" }
        )

        // Error Message
        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\u26a0\ufe0f", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorMessage,
                        color = Color(0xFFD32F2F),
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Success Message
        if (successMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("\u2705", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = successMessage,
                        color = Color(0xFF2E7D32),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Create Account Button
        Button(
            onClick = {
                // Validation
                errorMessage = ""
                successMessage = ""
                
                if (companyName.isBlank()) {
                    errorMessage = "Please enter company name"
                    return@Button
                }
                if (ownerName.isBlank()) {
                    errorMessage = "Please enter owner/contact name"
                    return@Button
                }
                if (email.isBlank()) {
                    errorMessage = "Please enter email address"
                    return@Button
                }
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    errorMessage = "Please enter a valid email address"
                    return@Button
                }
                if (phone.isBlank()) {
                    errorMessage = "Please enter phone number"
                    return@Button
                }
                if (gstNumber.isBlank()) {
                    errorMessage = "Please enter GST number"
                    return@Button
                }
                if (gstNumber.length != 15) {
                    errorMessage = "Please enter a valid 15-character GST number"
                    return@Button
                }
                if (idProofUrl.isNullOrEmpty()) {
                    errorMessage = "Please upload your ID proof"
                    return@Button
                }
                if (password.isBlank()) {
                    errorMessage = "Please enter password"
                    return@Button
                }
                if (password.length < 8) {
                    errorMessage = "Password must be at least 8 characters"
                    return@Button
                }
                if (!password.any { it.isUpperCase() }) {
                    errorMessage = "Password must contain at least one uppercase letter"
                    return@Button
                }
                if (!password.any { it.isLowerCase() }) {
                    errorMessage = "Password must contain at least one lowercase letter"
                    return@Button
                }
                if (!password.any { it.isDigit() }) {
                    errorMessage = "Password must contain at least one digit"
                    return@Button
                }
                if (!password.any { !it.isLetterOrDigit() }) {
                    errorMessage = "Password must contain at least one special character"
                    return@Button
                }
                if (password != confirmPassword) {
                    errorMessage = "Passwords do not match"
                    return@Button
                }

                // Call API - Send OTP
                isLoading = true
                scope.launch {
                    try {
                        val request = SendOtpRequest(
                            email = email,
                            user_type = "vendor",
                            company_name = companyName,
                            contact_person = ownerName,
                            phone = phone,
                            gst_number = gstNumber,
                            password = password,
                            id_proof_url = idProofUrl
                        )
                        
                        val response = ApiClient.apiService.sendOtp(request)
                        
                        if (response.isSuccessful && response.body() != null) {
                            val result = response.body()!!
                            if (result.success) {
                                successMessage = "OTP sent to your email!"
                                // Navigate to OTP verification screen
                                kotlinx.coroutines.delay(1000)
                                val encodedEmail = URLEncoder.encode(email, "UTF-8")
                                navController.navigate("vendor_otp_verification/$encodedEmail")
                            } else {
                                errorMessage = result.message
                            }
                        } else {
                            errorMessage = "Server error. Please try again."
                        }
                    } catch (e: Exception) {
                        errorMessage = "Network error: ${e.message}"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2563EB)
            ),
            enabled = !isLoading && !isUploadingIdProof
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White
                )
            } else {
                Text(
                    text = "Create Vendor Account",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            Text("Already have a vendor account? ", color = Color.Black)
            Text(
                text = "Log in",
                color = Color(0xFF2563EB),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    navController.navigate("vendor_login")
                }
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

// Input Fields
@Composable
fun VendorInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(text = label, fontSize = 13.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
fun VendorPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(text = label, fontSize = 13.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            shape = RoundedCornerShape(14.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}
