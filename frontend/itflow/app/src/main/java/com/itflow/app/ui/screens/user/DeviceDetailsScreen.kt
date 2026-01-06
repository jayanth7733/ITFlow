@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun DeviceDetailsScreen(
    navController: NavController,
    deviceId: Int,
    isReadOnly: Boolean = false
) {
    var device by remember { mutableStateOf<DeviceDetails?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    
    // Booking states
    var showBookingDialog by remember { mutableStateOf(false) }
    var isBooking by remember { mutableStateOf(false) }
    var bookingMessage by remember { mutableStateOf("") }
    var bookingSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    // Load device details
    fun loadDevice() {
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                val response = ApiClient.apiService.getDeviceDetails(DeviceIdRequest(deviceId))
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    if (result.success && result.device != null) {
                        device = result.device
                    } else {
                        errorMessage = result.message ?: "Device not found"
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
    
    LaunchedEffect(deviceId) {
        loadDevice()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(device?.name ?: "Device Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (device != null && !isReadOnly) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Daily Rate", fontSize = 12.sp, color = Color.Gray)
                            Text(
                                "₹${device?.daily_rate}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2563EB)
                            )
                        }
                        
                        Button(
                            onClick = {
                                showBookingDialog = true
                            },
                            modifier = Modifier.height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            enabled = device?.status == "available" && device?.quantity!! > 0
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Rent Now", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            
            // Booking Message
            if (bookingMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (bookingSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    )
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(if (bookingSuccess) "✅" else "⚠️", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            bookingMessage,
                            color = if (bookingSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Loading
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            // Error
            else if (errorMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⚠️ $errorMessage", color = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { loadDevice() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            // Device Details
            else if (device != null) {
                val d = device!!
                
                // Device Image/Icon Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!d.image_url.isNullOrEmpty()) {
                            AsyncImage(
                                model = d.image_url,
                                contentDescription = d.name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = when (d.category.lowercase()) {
                                    "laptop" -> Icons.Default.Laptop
                                    "camera" -> Icons.Default.CameraAlt
                                    "projector" -> Icons.Default.Videocam
                                    "printer" -> Icons.Default.Print
                                    "monitor" -> Icons.Default.DesktopWindows
                                    else -> Icons.Default.Devices
                                },
                                contentDescription = d.category,
                                modifier = Modifier.size(100.dp),
                                tint = Color(0xFF2563EB)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Device Name & Category
                Text(
                    text = d.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AssistChip(
                        onClick = {},
                        label = { Text(d.category) },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Category,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Status
                    val statusColor = if (d.status == "available") Color(0xFF2E7D32) else Color(0xFFFF9800)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = statusColor.copy(alpha = 0.1f)
                    ) {
                        Text(
                            d.status.replaceFirstChar { it.uppercaseChar() },
                            color = statusColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatItem(
                        icon = Icons.Default.Inventory,
                        value = "${d.quantity}",
                        label = "In Stock"
                    )
                    StatItem(
                        icon = Icons.Default.Star,
                        value = d.vendor_rating ?: "N/A",
                        label = "Rating"
                    )
                    StatItem(
                        icon = Icons.Default.CurrencyRupee,
                        value = d.daily_rate,
                        label = "Per Day"
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Description
                if (!d.description.isNullOrEmpty()) {
                    Text(
                        text = "Description",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Text(
                            text = d.description,
                            fontSize = 14.sp,
                            color = Color.DarkGray,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                }
                
                // Vendor Info
                Text(
                    text = "Vendor Information",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF8B5CF6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Store,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column {
                                Text(
                                    text = d.vendor_name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.Black
                                )
                                if (!d.contact_person.isNullOrEmpty()) {
                                    Text(
                                        text = "Contact: ${d.contact_person}",
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Divider()
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Contact Info
                        if (!d.vendor_phone.isNullOrEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Phone,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(d.vendor_phone, fontSize = 14.sp, color = Color.Black)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                        
                        if (!d.vendor_email.isNullOrEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Email,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(d.vendor_email, fontSize = 14.sp, color = Color.Black)
                            }
                        }
                    }
                }
                
                // Spacer for bottom bar
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
    
    // Booking Dialog
    if (showBookingDialog && device != null) {
        BookingDialog(
            device = device!!,
            isBooking = isBooking,
            onDismiss = { showBookingDialog = false },
            onBook = { startDate, endDate ->
                val userId = SessionManager.userId
                if (userId == null) {
                    bookingMessage = "Please login to book"
                    bookingSuccess = false
                    showBookingDialog = false
                    return@BookingDialog
                }
                
                isBooking = true
                scope.launch {
                    try {
                        val request = CreateRentalRequest(
                            user_id = userId,
                            device_id = deviceId,
                            start_date = startDate,
                            end_date = endDate
                        )
                        val response = ApiClient.apiService.createRental(request)
                        if (response.isSuccessful && response.body() != null) {
                            val result = response.body()!!
                            if (result.success) {
                                // Navigate to payment screen
                                val d = device!!
                                val dailyRate = d.daily_rate.toDoubleOrNull() ?: 0.0
                                val startD = LocalDate.parse(startDate, DateTimeFormatter.ISO_LOCAL_DATE)
                                val endD = LocalDate.parse(endDate, DateTimeFormatter.ISO_LOCAL_DATE)
                                val days = ChronoUnit.DAYS.between(startD, endD).toInt().coerceAtLeast(1)
                                val amount = "%.2f".format(dailyRate * days)
                                showBookingDialog = false
                                navController.navigate("device_rental_payment/$amount")
                            } else {
                                bookingMessage = result.message
                                bookingSuccess = false
                            }
                        } else {
                            bookingMessage = "Booking failed"
                            bookingSuccess = false
                        }
                    } catch (e: Exception) {
                        bookingMessage = "Error: ${e.message}"
                        bookingSuccess = false
                    } finally {
                        isBooking = false
                    }
                }
            }
        )
    }
}

@Composable
private fun BookingDialog(
    device: DeviceDetails,
    isBooking: Boolean,
    onDismiss: () -> Unit,
    onBook: (startDate: String, endDate: String) -> Unit
) {
    val today = LocalDate.now()
    var startDate by remember { mutableStateOf(today) }
    var endDate by remember { mutableStateOf(today.plusDays(1)) }
    
    val days = ChronoUnit.DAYS.between(startDate, endDate).toInt().coerceAtLeast(1)
    val dailyRate = device.daily_rate.toDoubleOrNull() ?: 0.0
    val totalAmount = dailyRate * days
    
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    AlertDialog(
        onDismissRequest = { if (!isBooking) onDismiss() },
        title = { Text("Book Device") },
        text = {
            Column {
                Text("Device: ${device.name}", fontWeight = FontWeight.Medium)
                Text("Daily Rate: ₹${device.daily_rate}", fontSize = 13.sp, color = Color.Gray)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Start Date
                Text("Start Date", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(startDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")))
                    Row {
                        IconButton(onClick = { if (startDate > today) startDate = startDate.minusDays(1) }) {
                            Icon(Icons.Default.Remove, null)
                        }
                        IconButton(onClick = { 
                            startDate = startDate.plusDays(1)
                            if (endDate <= startDate) endDate = startDate.plusDays(1)
                        }) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // End Date
                Text("End Date", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(endDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")))
                    Row {
                        IconButton(onClick = { if (endDate > startDate) endDate = endDate.minusDays(1) }) {
                            Icon(Icons.Default.Remove, null)
                        }
                        IconButton(onClick = { endDate = endDate.plusDays(1) }) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Divider()
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Duration:", color = Color.Gray)
                    Text("$days day(s)", fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Amount:", color = Color.Gray)
                    Text("₹${"%.2f".format(totalAmount)}", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onBook(startDate.format(formatter), endDate.format(formatter)) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                enabled = !isBooking
            ) {
                if (isBooking) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                } else {
                    Text("Confirm Booking")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBooking) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun StatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF2563EB),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}
