@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch

/**
 * User Space Bookings Screen - View booked spaces
 */
@Composable
fun UserSpaceBookingsScreen(
    navController: NavController
) {
    var bookings by remember { mutableStateOf<List<SpaceBooking>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("all") }
    var cancelBooking by remember { mutableStateOf<SpaceBooking?>(null) }
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    fun loadBookings() {
        val userId = SessionManager.userId ?: return
        isLoading = true
        scope.launch {
            try {
                val status = if (selectedFilter == "all") null else selectedFilter
                val request = UserSpaceBookingsRequest(user_id = userId, status = status)
                val response = ApiClient.apiService.getUserSpaceBookings(request)
                if (response.isSuccessful && response.body()?.success == true) {
                    bookings = response.body()!!.bookings
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isLoading = false
            }
        }
    }
    
    fun performCancel(booking: SpaceBooking) {
        val userId = SessionManager.userId ?: return
        scope.launch {
            try {
                val request = CancelSpaceBookingRequest(booking_id = booking.id, user_id = userId)
                val response = ApiClient.apiService.cancelSpaceBooking(request)
                if (response.isSuccessful && response.body() != null) {
                    actionMessage = response.body()!!.message
                    actionSuccess = response.body()!!.success
                    if (actionSuccess) loadBookings()
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            }
            cancelBooking = null
        }
    }
    
    LaunchedEffect(selectedFilter) { loadBookings() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Space Bookings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { loadBookings() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            )
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(horizontal = 16.dp)) {
            // Filters
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedFilter == "all", onClick = { selectedFilter = "all" }, label = { Text("All") })
                FilterChip(selected = selectedFilter == "pending", onClick = { selectedFilter = "pending" }, label = { Text("Pending") })
                FilterChip(selected = selectedFilter == "confirmed", onClick = { selectedFilter = "confirmed" }, label = { Text("Confirmed") })
                FilterChip(selected = selectedFilter == "completed", onClick = { selectedFilter = "completed" }, label = { Text("Done") })
            }
            
            Spacer(Modifier.height(12.dp))
            
            // Message
            if (actionMessage.isNotEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Text(if (actionSuccess) "✅" else "⚠️")
                        Spacer(Modifier.width(8.dp))
                        Text(actionMessage, fontSize = 13.sp, color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F))
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (bookings.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📅", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No bookings found", fontWeight = FontWeight.Bold)
                        Text("Your space bookings will appear here", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(bookings) { booking ->
                        SpaceBookingCard(booking = booking, onCancel = { cancelBooking = booking })
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
    
    // Cancel confirmation
    cancelBooking?.let { booking ->
        AlertDialog(
            onDismissRequest = { cancelBooking = null },
            title = { Text("Cancel Booking") },
            text = { Text("Cancel booking for \"${booking.property_name}\"?") },
            confirmButton = {
                Button(onClick = { performCancel(booking) }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                    Text("Cancel Booking")
                }
            },
            dismissButton = { TextButton(onClick = { cancelBooking = null }) { Text("Keep") } }
        )
    }
}

@Composable
private fun SpaceBookingCard(booking: SpaceBooking, onCancel: () -> Unit) {
    val statusColor = when (booking.status) {
        "pending" -> Color(0xFFFF9800)
        "confirmed" -> Color(0xFF2E7D32)
        "completed" -> Color(0xFF2563EB)
        "cancelled" -> Color(0xFFD32F2F)
        else -> Color.Gray
    }
    
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(booking.property_name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(booking.property_type, fontSize = 12.sp, color = Color(0xFF8B5CF6))
                }
                Surface(shape = RoundedCornerShape(20.dp), color = statusColor.copy(alpha = 0.1f)) {
                    Text(booking.status.replaceFirstChar { it.uppercaseChar() }, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Date", fontSize = 11.sp, color = Color.Gray)
                    Text(booking.booking_date, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Column {
                    Text("Time", fontSize = 11.sp, color = Color.Gray)
                    Text("${booking.start_time.take(5)} - ${booking.end_time.take(5)}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Column {
                    Text("Amount", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${booking.total_amount}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6))
                }
            }
            
            Spacer(Modifier.height(8.dp))
            
            if (!booking.location.isNullOrEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, Modifier.size(14.dp), tint = Color.Gray)
                    Spacer(Modifier.width(4.dp))
                    Text(booking.location, fontSize = 12.sp, color = Color.Gray)
                }
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, null, Modifier.size(14.dp), tint = Color.Gray)
                Spacer(Modifier.width(4.dp))
                Text(booking.vendor_name, fontSize = 12.sp, color = Color.Gray)
            }
            
            if (booking.status == "pending") {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Icon(Icons.Default.Cancel, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cancel Booking")
                }
            }
        }
    }
}
