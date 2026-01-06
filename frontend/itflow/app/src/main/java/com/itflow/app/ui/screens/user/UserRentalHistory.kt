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

@Composable
fun UserRentalHistoryScreen(
    navController: NavController
) {
    var deviceRentals by remember { mutableStateOf<List<UserRental>>(emptyList()) }
    var spaceBookings by remember { mutableStateOf<List<SpaceBooking>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    
    val scope = rememberCoroutineScope()
    
    fun loadHistory() {
        val userId = SessionManager.userId ?: return
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                // Load device rentals - filter completed/cancelled
                val rentalResponse = ApiClient.apiService.getUserRentals(
                    UserRentalsRequest(user_id = userId, status = null)
                )
                if (rentalResponse.isSuccessful && rentalResponse.body()?.success == true) {
                    deviceRentals = rentalResponse.body()!!.rentals.filter {
                        it.status in listOf("completed", "cancelled")
                    }
                }
                
                // Load space bookings - filter completed/cancelled
                val bookingResponse = ApiClient.apiService.getUserSpaceBookings(
                    UserSpaceBookingsRequest(user_id = userId, status = null)
                )
                if (bookingResponse.isSuccessful && bookingResponse.body()?.success == true) {
                    spaceBookings = bookingResponse.body()!!.bookings.filter {
                        it.status in listOf("completed", "cancelled")
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error loading history: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadHistory() }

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
                            Text("Rental History", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Your past rentals & bookings", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                    IconButton(
                        onClick = { loadHistory() },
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
                    HistoryStatChip(
                        icon = Icons.Default.Devices,
                        value = deviceRentals.size.toString(),
                        label = "Device Rentals",
                        modifier = Modifier.weight(1f)
                    )
                    HistoryStatChip(
                        icon = Icons.Default.MeetingRoom,
                        value = spaceBookings.size.toString(),
                        label = "Space Bookings",
                        modifier = Modifier.weight(1f)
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
                        Button(onClick = { loadHistory() }) { Text("Retry") }
                    }
                }
            }
            else -> {
                when (selectedTab) {
                    0 -> DeviceHistoryList(deviceRentals)
                    1 -> SpaceHistoryList(spaceBookings)
                }
            }
        }
    }
}

@Composable
private fun HistoryStatChip(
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
private fun DeviceHistoryList(rentals: List<UserRental>) {
    if (rentals.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📦", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("No device rental history", fontWeight = FontWeight.Bold)
                Text("Your past rentals will appear here", fontSize = 13.sp, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(rentals) { rental ->
                HistoryRentalCard(rental)
            }
        }
    }
}

@Composable
private fun SpaceHistoryList(bookings: List<SpaceBooking>) {
    if (bookings.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🏢", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text("No space booking history", fontWeight = FontWeight.Bold)
                Text("Your past bookings will appear here", fontSize = 13.sp, color = Color.Gray)
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(bookings) { booking ->
                HistoryBookingCard(booking)
            }
        }
    }
}

@Composable
private fun HistoryRentalCard(rental: UserRental) {
    val statusColor = if (rental.status == "completed") Color(0xFF2E7D32) else Color(0xFFD32F2F)
    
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
                    Text("Duration", fontSize = 11.sp, color = Color.Gray)
                    Text("${rental.start_date} - ${rental.end_date}", fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Amount Paid", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${rental.total_amount}", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(rental.vendor_company_name, fontSize = 12.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
private fun HistoryBookingCard(booking: SpaceBooking) {
    val statusColor = if (booking.status == "completed") Color(0xFF2E7D32) else Color(0xFFD32F2F)
    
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
                    Text("Date", fontSize = 11.sp, color = Color.Gray)
                    Text(booking.booking_date, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Amount Paid", fontSize = 11.sp, color = Color.Gray)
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
