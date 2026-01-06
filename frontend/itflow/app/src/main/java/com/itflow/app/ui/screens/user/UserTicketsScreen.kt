@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch

/**
 * User Tickets Screen - View and create support tickets
 */
@Composable
fun UserTicketsScreen(navController: NavController) {
    var tickets by remember { mutableStateOf<List<SupportTicket>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    // For creating ticket - user's active rentals and bookings
    var userRentals by remember { mutableStateOf<List<UserRental>>(emptyList()) }
    var userBookings by remember { mutableStateOf<List<SpaceBooking>>(emptyList()) }
    
    val scope = rememberCoroutineScope()
    
    fun loadTickets() {
        val userId = SessionManager.userId ?: return
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getUserTickets(UserTicketsRequest(userId))
                if (response.isSuccessful && response.body()?.success == true) {
                    tickets = response.body()!!.tickets
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isLoading = false
            }
        }
    }
    
    fun loadUserBookingsAndRentals() {
        val userId = SessionManager.userId ?: return
        scope.launch {
            try {
                // Load rentals
                val rentalsResponse = ApiClient.apiService.getUserRentals(UserRentalsRequest(userId))
                if (rentalsResponse.isSuccessful && rentalsResponse.body()?.success == true) {
                    userRentals = rentalsResponse.body()!!.rentals.filter { it.status in listOf("active", "pending") }
                }
                // Load bookings  
                val bookingsResponse = ApiClient.apiService.getUserSpaceBookings(UserSpaceBookingsRequest(userId))
                if (bookingsResponse.isSuccessful && bookingsResponse.body()?.success == true) {
                    userBookings = bookingsResponse.body()!!.bookings.filter { it.status in listOf("active", "confirmed", "pending") }
                }
            } catch (_: Exception) {}
        }
    }
    
    fun createTicket(subject: String, description: String, priority: String, rentalId: Int?, bookingId: Int?, ticketType: String) {
        val userId = SessionManager.userId ?: return
        scope.launch {
            try {
                val response = ApiClient.apiService.createTicket(
                    CreateTicketRequest(
                        user_id = userId,
                        subject = subject,
                        description = description,
                        priority = priority,
                        rental_id = rentalId,
                        booking_id = bookingId,
                        ticket_type = ticketType
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    actionMessage = "✅ Ticket created! Vendor will respond soon."
                    actionSuccess = true
                    showCreateDialog = false
                    loadTickets()
                } else {
                    actionMessage = response.body()?.message ?: "Failed to create ticket"
                    actionSuccess = false
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            }
        }
    }
    
    LaunchedEffect(Unit) {
        loadTickets()
        loadUserBookingsAndRentals()
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF1E40AF), Color(0xFF3B82F6))
                        )
                    )
                    .padding(16.dp)
            ) {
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
                        Icon(
                            Icons.Default.ReceiptLong,
                            null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "My Tickets",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                "Track your support requests",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                    IconButton(
                        onClick = { loadTickets(); actionMessage = "" },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White)
                    }
                }
            }
        },
        floatingActionButton = {
            if (userRentals.isNotEmpty() || userBookings.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = Color(0xFF2563EB),
                    icon = { Icon(Icons.Default.Add, null, tint = Color.White) },
                    text = { Text("Raise Ticket", color = Color.White) }
                )
            }
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Action message
            if (actionMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                ) {
                    Text(
                        actionMessage,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 14.sp,
                        color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                    )
                }
            }
            
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF2563EB))
                }
            } else if (tickets.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎫", fontSize = 56.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("No tickets yet", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Raise a ticket if you have any issues", fontSize = 13.sp, color = Color.Gray)
                        if (userRentals.isNotEmpty() || userBookings.isNotEmpty()) {
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Raise Ticket")
                            }
                        } else {
                            Spacer(Modifier.height(16.dp))
                            Text("No active bookings to raise ticket for", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item { Spacer(Modifier.height(8.dp)) }
                    items(tickets) { ticket ->
                        UserTicketCard(ticket)
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
    
    // Create Ticket Dialog - Full Screen Bottom Sheet Style
    if (showCreateDialog) {
        CreateTicketDialog(
            rentals = userRentals,
            bookings = userBookings,
            onDismiss = { showCreateDialog = false },
            onCreate = { subject, description, priority, rentalId, bookingId, ticketType ->
                createTicket(subject, description, priority, rentalId, bookingId, ticketType)
            }
        )
    }
}

@Composable
private fun UserTicketCard(ticket: SupportTicket) {
    val statusConfig = when (ticket.status.lowercase()) {
        "open" -> Triple(Color(0xFFFF9800), Color(0xFFFFF3E0), "⏳ Open")
        "in_progress" -> Triple(Color(0xFF2563EB), Color(0xFFE3F2FD), "📝 In Progress")
        "resolved" -> Triple(Color(0xFF4CAF50), Color(0xFFE8F5E9), "✅ Resolved")
        "closed" -> Triple(Color(0xFF9E9E9E), Color(0xFFF5F5F5), "Closed")
        else -> Triple(Color.Gray, Color(0xFFF5F5F5), ticket.status)
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(ticket.subject, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (ticket.ticket_type == "device") Icons.Default.Devices else Icons.Default.MeetingRoom,
                            null,
                            modifier = Modifier.size(14.dp),
                            tint = Color.Gray
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(ticket.item_name ?: "", fontSize = 12.sp, color = Color.Gray)
                    }
                }
                Surface(shape = RoundedCornerShape(16.dp), color = statusConfig.second) {
                    Text(statusConfig.third, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = statusConfig.first, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
            
            Spacer(Modifier.height(10.dp))
            Text(ticket.description, fontSize = 13.sp, color = Color.DarkGray, maxLines = 2, overflow = TextOverflow.Ellipsis)
            
            // Vendor response
            if (!ticket.vendor_response.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                    Column(Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Business, null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Vendor Response", fontWeight = FontWeight.Medium, fontSize = 12.sp, color = Color(0xFF2563EB))
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(ticket.vendor_response, fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }
            
            Spacer(Modifier.height(10.dp))
            
            // Bottom row
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Schedule, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(ticket.created_at?.take(10) ?: "", fontSize = 12.sp, color = Color.Gray)
                }
                Text(ticket.vendor_name ?: "", fontSize = 12.sp, color = Color(0xFF2563EB))
            }
        }
    }
}

@Composable
private fun CreateTicketDialog(
    rentals: List<UserRental>,
    bookings: List<SpaceBooking>,
    onDismiss: () -> Unit,
    onCreate: (subject: String, description: String, priority: String, rentalId: Int?, bookingId: Int?, ticketType: String) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("medium") }
    var selectedRentalId by remember { mutableStateOf<Int?>(null) }
    var selectedBookingId by remember { mutableStateOf<Int?>(null) }
    var selectedType by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Column {
                Text("Raise Support Ticket", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                Text("Select a booking to report an issue", fontSize = 12.sp, color = Color.Gray)
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                // Step 1: Select booking/rental
                Text("📦 Your Device Rentals", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                
                if (rentals.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                    ) {
                        Text("No active device rentals", modifier = Modifier.padding(12.dp), fontSize = 12.sp, color = Color.Gray)
                    }
                } else {
                    rentals.forEach { rental ->
                        val isSelected = selectedRentalId == rental.id
                        Card(
                            onClick = { 
                                selectedRentalId = rental.id
                                selectedBookingId = null
                                selectedType = "device"
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { 
                                        selectedRentalId = rental.id
                                        selectedBookingId = null
                                        selectedType = "device"
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF2563EB))
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(rental.device_name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    Text("${rental.start_date} → ${rental.end_date}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFF9800).copy(alpha = 0.15f)) {
                                    Text(rental.status.replaceFirstChar { it.uppercaseChar() }, fontSize = 10.sp, color = Color(0xFFFF9800), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                
                Spacer(Modifier.height(16.dp))
                
                Text("🏢 Your Space Bookings", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(8.dp))
                
                if (bookings.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
                    ) {
                        Text("No active space bookings", modifier = Modifier.padding(12.dp), fontSize = 12.sp, color = Color.Gray)
                    }
                } else {
                    bookings.forEach { booking ->
                        val isSelected = selectedBookingId == booking.id
                        Card(
                            onClick = { 
                                selectedBookingId = booking.id
                                selectedRentalId = null
                                selectedType = "space"
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { 
                                        selectedBookingId = booking.id
                                        selectedRentalId = null
                                        selectedType = "space"
                                    },
                                    colors = RadioButtonDefaults.colors(selectedColor = Color(0xFF2563EB))
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(booking.property_name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    Text("${booking.booking_date} • ${booking.start_time.take(5)} - ${booking.end_time.take(5)}", fontSize = 11.sp, color = Color.Gray)
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF2E7D32).copy(alpha = 0.15f)) {
                                    Text(booking.status.replaceFirstChar { it.uppercaseChar() }, fontSize = 10.sp, color = Color(0xFF2E7D32), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                
                // Step 2: Issue details (only show after selection)
                if (selectedRentalId != null || selectedBookingId != null) {
                    Spacer(Modifier.height(16.dp))
                    Divider()
                    Spacer(Modifier.height(16.dp))
                    
                    Text("📝 Issue Details", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject") },
                        placeholder = { Text("Brief description of the issue") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp)
                    )
                    
                    Spacer(Modifier.height(12.dp))
                    
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        placeholder = { Text("Describe the issue in detail...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(10.dp)
                    )
                    
                    Spacer(Modifier.height(12.dp))
                    
                    Text("Priority", fontSize = 13.sp, color = Color.Gray)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("low" to "Low", "medium" to "Medium", "high" to "High").forEach { (value, label) ->
                            FilterChip(
                                selected = priority == value,
                                onClick = { priority = value },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(subject, description, priority, selectedRentalId, selectedBookingId, selectedType) },
                enabled = subject.isNotBlank() && description.isNotBlank() && (selectedRentalId != null || selectedBookingId != null),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                Text("Submit Ticket")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.Gray) }
        }
    )
}
