@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch

/**
 * Unified Vendor Bookings Screen - View and manage all device rentals and space bookings
 * Clear status system for both vendors and users
 */
@Composable
fun VendorBookingsContent(
    rootNavController: NavController
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Device Rentals", "Space Bookings")
    
    // Device rentals state
    var deviceRentals by remember { mutableStateOf<List<VendorRental>>(emptyList()) }
    var isLoadingDevices by remember { mutableStateOf(true) }
    
    // Space bookings state
    var spaceBookings by remember { mutableStateOf<List<VendorSpaceBooking>>(emptyList()) }
    var isLoadingSpaces by remember { mutableStateOf(true) }
    
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    var isUpdating by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    // Load device rentals
    fun loadDeviceRentals() {
        val vendorId = SessionManager.vendorId ?: return
        isLoadingDevices = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorRentals(VendorRentalsRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    deviceRentals = response.body()!!.rentals
                }
            } catch (e: Exception) {
                actionMessage = "Error loading rentals: ${e.message}"
                actionSuccess = false
            } finally {
                isLoadingDevices = false
            }
        }
    }
    
    // Load space bookings
    fun loadSpaceBookings() {
        val vendorId = SessionManager.vendorId ?: return
        isLoadingSpaces = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorSpaceBookings(VendorSpaceBookingsRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    spaceBookings = response.body()!!.bookings
                }
            } catch (e: Exception) {
                actionMessage = "Error loading bookings: ${e.message}"
                actionSuccess = false
            } finally {
                isLoadingSpaces = false
            }
        }
    }
    
    // Quick action for device rental
    fun updateDeviceStatus(rentalId: Int, newStatus: String) {
        isUpdating = true
        scope.launch {
            try {
                val response = ApiClient.apiService.updateRentalStatus(
                    UpdateRentalStatusRequest(rental_id = rentalId, status = newStatus)
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    actionMessage = when (newStatus) {
                        "active" -> "✅ Rental approved! Device is now active."
                        "completed" -> "✅ Rental marked as completed."
                        "cancelled" -> "❌ Rental declined."
                        else -> "Status updated to $newStatus"
                    }
                    actionSuccess = true
                    loadDeviceRentals()
                } else {
                    actionMessage = response.body()?.message ?: "Update failed"
                    actionSuccess = false
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isUpdating = false
            }
        }
    }
    
    // Quick action for space booking
    fun updateSpaceStatus(bookingId: Int, newStatus: String) {
        isUpdating = true
        val vendorId = SessionManager.vendorId ?: return
        scope.launch {
            try {
                val response = ApiClient.apiService.updateSpaceBookingStatus(
                    UpdateSpaceBookingStatusRequest(booking_id = bookingId, status = newStatus, vendor_id = vendorId)
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    actionMessage = when (newStatus) {
                        "confirmed" -> "✅ Booking confirmed!"
                        "active" -> "✅ Booking is now active."
                        "completed" -> "✅ Booking completed."
                        "rejected" -> "❌ Booking rejected."
                        else -> "Status updated to $newStatus"
                    }
                    actionSuccess = true
                    loadSpaceBookings()
                } else {
                    actionMessage = response.body()?.message ?: "Update failed"
                    actionSuccess = false
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isUpdating = false
            }
        }
    }
    
    LaunchedEffect(Unit) {
        loadDeviceRentals()
        loadSpaceBookings()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Bookings", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Manage customer requests", fontSize = 13.sp, color = Color.Gray)
            }
            IconButton(
                onClick = {
                    loadDeviceRentals()
                    loadSpaceBookings()
                    actionMessage = ""
                }
            ) {
                Icon(Icons.Default.Refresh, "Refresh", tint = Color(0xFF2563EB))
            }
        }
        
        // Stats Row - Pending requires attention
        val pendingDevices = deviceRentals.count { it.status == "pending" }
        val pendingSpaces = spaceBookings.count { it.status == "pending" }
        val totalPending = pendingDevices + pendingSpaces
        
        if (totalPending > 0) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.NotificationsActive, null, tint = Color(0xFFFF9800), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("$totalPending Pending Requests", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFE65100))
                        Text("Approve or decline to notify customers", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        
        // Action Message
        if (actionMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(actionMessage, fontSize = 14.sp, color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        
        // Tabs with counts
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = Color(0xFF2563EB)
        ) {
            tabs.forEachIndexed { index, title ->
                val count = if (index == 0) deviceRentals.size else spaceBookings.size
                val pendingCount = if (index == 0) pendingDevices else pendingSpaces
                
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (index == 0) Icons.Default.Devices else Icons.Default.MeetingRoom,
                                null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(title, fontSize = 13.sp)
                            if (pendingCount > 0) {
                                Spacer(Modifier.width(6.dp))
                                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFF9800)) {
                                    Text("$pendingCount", fontSize = 10.sp, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            } else if (count > 0) {
                                Spacer(Modifier.width(6.dp))
                                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFE0E0E0)) {
                                    Text("$count", fontSize = 10.sp, color = Color.DarkGray, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                )
            }
        }
        
        // Loading overlay
        if (isUpdating) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Color(0xFF2563EB))
        }
        
        // Content based on tab
        when (selectedTab) {
            0 -> UnifiedBookingList(
                bookings = deviceRentals.map { rental ->
                    UnifiedBookingItem(
                        id = rental.id,
                        type = "device",
                        title = rental.device_name,
                        subtitle = rental.category,
                        userName = rental.user_name,
                        userPhone = rental.user_phone ?: "",
                        userEmail = rental.user_email ?: "",
                        amount = rental.total_amount,
                        dateInfo = "${rental.start_date} → ${rental.end_date}",
                        status = rental.status
                    )
                },
                isLoading = isLoadingDevices,
                emptyIcon = "📦",
                emptyTitle = "No device rentals",
                emptySubtitle = "Customer device rentals will appear here",
                onApprove = { updateDeviceStatus(it, "active") },
                onReject = { updateDeviceStatus(it, "cancelled") },
                onComplete = { updateDeviceStatus(it, "completed") }
            )
            1 -> UnifiedBookingList(
                bookings = spaceBookings.map { booking ->
                    UnifiedBookingItem(
                        id = booking.id,
                        type = "space",
                        title = booking.property_name,
                        subtitle = booking.property_type,
                        userName = booking.user_name,
                        userPhone = booking.user_phone ?: "",
                        userEmail = booking.user_email ?: "",
                        amount = booking.total_amount,
                        dateInfo = "${booking.booking_date} • ${booking.start_time.take(5)} - ${booking.end_time.take(5)}",
                        status = booking.status
                    )
                },
                isLoading = isLoadingSpaces,
                emptyIcon = "🏢",
                emptyTitle = "No space bookings",
                emptySubtitle = "Customer space bookings will appear here",
                onApprove = { updateSpaceStatus(it, "confirmed") },
                onReject = { updateSpaceStatus(it, "rejected") },
                onComplete = { updateSpaceStatus(it, "completed") }
            )
        }
    }
}

// Unified data class for both booking types
private data class UnifiedBookingItem(
    val id: Int,
    val type: String, // "device" or "space"
    val title: String,
    val subtitle: String,
    val userName: String,
    val userPhone: String,
    val userEmail: String,
    val amount: String,
    val dateInfo: String,
    val status: String
)

@Composable
private fun UnifiedBookingList(
    bookings: List<UnifiedBookingItem>,
    isLoading: Boolean,
    emptyIcon: String,
    emptyTitle: String,
    emptySubtitle: String,
    onApprove: (Int) -> Unit,
    onReject: (Int) -> Unit,
    onComplete: (Int) -> Unit
) {
    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF2563EB))
        }
    } else if (bookings.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(emptyIcon, fontSize = 56.sp)
                Spacer(Modifier.height(12.dp))
                Text(emptyTitle, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(emptySubtitle, fontSize = 13.sp, color = Color.Gray)
            }
        }
    } else {
        // Sort: pending first, then by status
        val sortedBookings = bookings.sortedWith(compareBy { 
            when (it.status.lowercase()) {
                "pending" -> 0
                "confirmed" -> 1
                "active" -> 2
                else -> 3
            }
        })
        
        LazyColumn(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sortedBookings) { booking ->
                UnifiedBookingCard(
                    booking = booking,
                    onApprove = { onApprove(booking.id) },
                    onReject = { onReject(booking.id) },
                    onComplete = { onComplete(booking.id) }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun UnifiedBookingCard(
    booking: UnifiedBookingItem,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onComplete: () -> Unit
) {
    val isPending = booking.status.lowercase() == "pending"
    val isActive = booking.status.lowercase() in listOf("active", "confirmed")
    
    val statusConfig = when (booking.status.lowercase()) {
        "pending" -> Triple(Color(0xFFFF9800), Color(0xFFFFF3E0), "⏳ Awaiting Approval")
        "confirmed" -> Triple(Color(0xFF2563EB), Color(0xFFE3F2FD), "✓ Confirmed")
        "active" -> Triple(Color(0xFF2E7D32), Color(0xFFE8F5E9), "● Active")
        "completed" -> Triple(Color(0xFF4CAF50), Color(0xFFE8F5E9), "✓ Completed")
        "cancelled", "rejected" -> Triple(Color(0xFF9E9E9E), Color(0xFFF5F5F5), "✗ ${booking.status.replaceFirstChar { it.uppercaseChar() }}")
        else -> Triple(Color.Gray, Color(0xFFF5F5F5), booking.status)
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPending) 4.dp else 1.dp)
    ) {
        Column {
            // Status banner for pending
            if (isPending) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFFFF3E0)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.PendingActions, null, tint = Color(0xFFFF9800), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Action Required", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFE65100))
                    }
                }
            }
            
            Column(Modifier.padding(16.dp)) {
                // Header row
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text(booking.title, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(booking.subtitle, fontSize = 13.sp, color = Color.Gray)
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = statusConfig.second
                    ) {
                        Text(
                            statusConfig.third,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = statusConfig.first,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                
                Spacer(Modifier.height(14.dp))
                
                // User info card
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF2563EB)
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.padding(8.dp).size(18.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(booking.userName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                            if (booking.userPhone.isNotEmpty()) {
                                Text(booking.userPhone, fontSize = 12.sp, color = Color.Gray)
                            } else if (booking.userEmail.isNotEmpty()) {
                                Text(booking.userEmail, fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                
                // Date and amount row
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(booking.dateInfo, fontSize = 13.sp, color = Color.DarkGray)
                    }
                    Text("₹${booking.amount}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
                
                // Action buttons based on status
                if (isPending || isActive) {
                    Spacer(Modifier.height(16.dp))
                    Divider(color = Color(0xFFEEEEEE))
                    Spacer(Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isPending) {
                            // Reject button
                            OutlinedButton(
                                onClick = onReject,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFD32F2F))
                            ) {
                                Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Decline", fontWeight = FontWeight.Medium)
                            }
                            
                            // Approve button
                            Button(
                                onClick = onApprove,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                            ) {
                                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Approve", fontWeight = FontWeight.Medium)
                            }
                        } else if (isActive) {
                            // Complete button for active bookings
                            Button(
                                onClick = onComplete,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                            ) {
                                Icon(Icons.Default.Done, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Mark as Completed", fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
