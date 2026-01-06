@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun UserActiveRentalsScreen(
    navController: NavController
) {
    var deviceRentals by remember { mutableStateOf<List<UserRental>>(emptyList()) }
    var spaceBookings by remember { mutableStateOf<List<SpaceBooking>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    
    // Extend rental state
    var showExtendDialog by remember { mutableStateOf(false) }
    var extendRental by remember { mutableStateOf<UserRental?>(null) }
    var extendDays by remember { mutableStateOf(1) }
    var isExtending by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    fun loadActive() {
        val userId = SessionManager.userId ?: return
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                // Load device rentals - filter active/pending
                val rentalResponse = ApiClient.apiService.getUserRentals(
                    UserRentalsRequest(user_id = userId, status = null)
                )
                if (rentalResponse.isSuccessful && rentalResponse.body()?.success == true) {
                    deviceRentals = rentalResponse.body()!!.rentals.filter {
                        // Exclude pending, completed, cancelled, rejected
                        it.status !in listOf("pending", "completed", "cancelled", "rejected")
                    }
                }
                
                // Load space bookings - filter active/confirmed/pending
                val bookingResponse = ApiClient.apiService.getUserSpaceBookings(
                    UserSpaceBookingsRequest(user_id = userId, status = null)
                )
                if (bookingResponse.isSuccessful && bookingResponse.body()?.success == true) {
                    spaceBookings = bookingResponse.body()!!.bookings.filter {
                        // Exclude pending, completed, cancelled, rejected
                        it.status !in listOf("pending", "completed", "cancelled", "rejected")
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error loading active rentals: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    fun performExtend(rental: UserRental, additionalDays: Int) {
        val userId = SessionManager.userId ?: return
        isExtending = true
        scope.launch {
            try {
                val currentEnd = LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
                val newEnd = currentEnd.plusDays(additionalDays.toLong())
                val newEndDate = newEnd.format(DateTimeFormatter.ISO_LOCAL_DATE)
                
                val request = ExtendRentalRequest(
                    rental_id = rental.id,
                    user_id = userId,
                    new_end_date = newEndDate
                )
                val response = ApiClient.apiService.extendRental(request)
                if (response.isSuccessful && response.body() != null) {
                    actionMessage = response.body()!!.message
                    actionSuccess = response.body()!!.success
                    if (actionSuccess) loadActive()
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isExtending = false
                showExtendDialog = false
                extendRental = null
                extendDays = 1
            }
        }
    }
    
    LaunchedEffect(Unit) { loadActive() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FC))
    ) {
        // Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF1E40AF), Color(0xFF3B82F6))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Active Rentals", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Currently rented items", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                    IconButton(
                        onClick = { loadActive() },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActiveStatChip(
                        icon = Icons.Default.Devices,
                        value = deviceRentals.size.toString(),
                        label = "Active Devices",
                        modifier = Modifier.weight(1f)
                    )
                    ActiveStatChip(
                        icon = Icons.Default.MeetingRoom,
                        value = spaceBookings.size.toString(),
                        label = "Active Spaces",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        
        // Action message
        if (actionMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                )
            ) {
                Row(modifier = Modifier.padding(12.dp)) {
                    Text(if (actionSuccess) "✅" else "⚠️")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        actionMessage,
                        color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                        fontSize = 13.sp
                    )
                }
            }
        }
        
        // Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Devices (${deviceRentals.size})") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Spaces (${spaceBookings.size})") }
            )
        }
        
        // Content
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF2563EB))
                }
            }
            errorMessage.isNotEmpty() -> {
                Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚠️ $errorMessage", color = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { loadActive() }) { Text("Retry") }
                    }
                }
            }
            else -> {
                when (selectedTab) {
                    0 -> ActiveDeviceList(
                        rentals = deviceRentals,
                        onExtend = { rental ->
                            extendRental = rental
                            showExtendDialog = true
                        }
                    )
                    1 -> ActiveSpaceList(spaceBookings)
                }
            }
        }
    }
    
    // Extend Dialog
    if (showExtendDialog && extendRental != null) {
        val rental = extendRental!!
        val dailyRate = rental.daily_rate?.toDoubleOrNull() ?: 0.0
        val additionalCost = dailyRate * extendDays
        
        AlertDialog(
            onDismissRequest = { 
                if (!isExtending) {
                    showExtendDialog = false
                    extendRental = null
                    extendDays = 1
                }
            },
            title = { Text("Extend Rental", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(rental.device_name, fontWeight = FontWeight.Medium)
                    Text("Current end date: ${rental.end_date}", fontSize = 13.sp, color = Color.Gray)
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text("Additional Days", fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (extendDays > 1) extendDays-- },
                            enabled = extendDays > 1
                        ) {
                            Icon(Icons.Default.Remove, null)
                        }
                        Text("$extendDays day(s)", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { if (extendDays < 30) extendDays++ }) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Daily Rate:", color = Color.Gray)
                        Text("₹${dailyRate}")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Additional Cost:", color = Color.Gray)
                        Text("₹${"%.2f".format(additionalCost)}", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { 
                        // Navigate to payment screen with amount
                        val amount = "%.2f".format(additionalCost)
                        showExtendDialog = false
                        navController.navigate("extend_rental_payment/$amount/${rental.id}/$extendDays")
                    },
                    enabled = !isExtending,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    if (isExtending) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Proceed to Payment")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { 
                        showExtendDialog = false
                        extendRental = null
                        extendDays = 1
                    },
                    enabled = !isExtending
                ) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ActiveStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(value, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp)
                Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
            }
        }
    }
}

@Composable
private fun ActiveDeviceList(
    rentals: List<UserRental>,
    onExtend: (UserRental) -> Unit
) {
    if (rentals.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📦", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("No active rentals", fontWeight = FontWeight.Bold)
                Text("Your active device rentals will appear here", fontSize = 13.sp, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(rentals) { rental ->
                ActiveRentalItemCard(rental = rental, onExtend = { onExtend(rental) })
            }
        }
    }
}

@Composable
private fun ActiveSpaceList(bookings: List<SpaceBooking>) {
    if (bookings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏢", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("No active bookings", fontWeight = FontWeight.Bold)
                Text("Your active space bookings will appear here", fontSize = 13.sp, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(bookings) { booking ->
                ActiveBookingItemCard(booking)
            }
        }
    }
}

@Composable
private fun ActiveRentalItemCard(
    rental: UserRental,
    onExtend: () -> Unit
) {
    // Calculate days remaining
    val daysRemaining = try {
        val today = LocalDate.now()
        val endDate = LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        ChronoUnit.DAYS.between(today, endDate).toInt()
    } catch (e: Exception) {
        -1
    }

    val statusColor = when (rental.status) {
        "active" -> Color(0xFF10B981)
        "pending" -> Color(0xFFF59E0B)
        else -> Color.Gray
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF2563EB).copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Devices, null, tint = Color(0xFF2563EB), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(rental.device_name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(rental.category, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        rental.status.replaceFirstChar { it.uppercaseChar() },
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Rental Period", fontSize = 11.sp, color = Color.Gray)
                    Text("${rental.start_date} - ${rental.end_date}", fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Time Left", fontSize = 11.sp, color = Color.Gray)
                    if (daysRemaining >= 0) {
                        Text(
                            if (daysRemaining == 0) "Usage ends today" 
                            else if (daysRemaining == 1) "1 day remaining" 
                            else "$daysRemaining days remaining",
                            fontWeight = FontWeight.Bold,
                            color = if (daysRemaining <= 2) Color(0xFFF59E0B) else Color(0xFF2563EB)
                        )
                    } else {
                        Text("Unknown", fontSize = 12.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(rental.vendor_company_name, fontSize = 12.sp, color = Color.Gray)
            }
            
            // Extend button for active rentals
            if (rental.status == "active") {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onExtend,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Extend Rental")
                }
            }
        }
    }
}

@Composable
private fun ActiveBookingItemCard(booking: SpaceBooking) {
    val statusColor = when (booking.status) {
        "confirmed", "active" -> Color(0xFF10B981)
        "pending" -> Color(0xFFF59E0B)
        else -> Color.Gray
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF7C3AED).copy(alpha = 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MeetingRoom, null, tint = Color(0xFF7C3AED), modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(booking.property_name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(booking.property_type, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        booking.status.replaceFirstChar { it.uppercaseChar() },
                        color = statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Date & Time", fontSize = 11.sp, color = Color.Gray)
                    Text("${booking.booking_date} • ${booking.start_time.take(5)}", fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Amount", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${booking.total_amount}", fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(booking.vendor_name, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

