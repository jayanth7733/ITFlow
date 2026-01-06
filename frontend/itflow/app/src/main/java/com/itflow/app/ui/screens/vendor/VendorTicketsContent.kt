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
 * Vendor Tickets Screen - View and respond to support tickets from users
 */
@Composable
fun VendorTicketsContent(
    rootNavController: NavController
) {
    var tickets by remember { mutableStateOf<List<SupportTicket>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    // Response dialog
    var showResponseDialog by remember { mutableStateOf(false) }
    var selectedTicket by remember { mutableStateOf<SupportTicket?>(null) }
    var isUpdating by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    fun loadTickets() {
        val vendorId = SessionManager.vendorId ?: return
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getVendorTickets(VendorTicketsRequest(vendorId))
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
    
    fun updateTicket(ticketId: Int, status: String? = null, vendorResponse: String? = null) {
        val vendorId = SessionManager.vendorId ?: return
        isUpdating = true
        scope.launch {
            try {
                val response = ApiClient.apiService.updateTicket(
                    UpdateTicketRequest(
                        ticket_id = ticketId,
                        vendor_id = vendorId,
                        status = status,
                        vendor_response = vendorResponse
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    actionMessage = when (status) {
                        "resolved" -> "✅ Ticket resolved!"
                        "in_progress" -> "📝 Response sent"
                        else -> response.body()?.message ?: "Updated"
                    }
                    actionSuccess = true
                    loadTickets()
                } else {
                    actionMessage = response.body()?.message ?: "Update failed"
                    actionSuccess = false
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isUpdating = false
                showResponseDialog = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadTickets() }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Support Tickets", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Respond to customer issues", fontSize = 13.sp, color = Color.Gray)
            }
            IconButton(onClick = { loadTickets(); actionMessage = "" }) {
                Icon(Icons.Default.Refresh, "Refresh", tint = Color(0xFF2563EB))
            }
        }
        
        // Stats
        val openCount = tickets.count { it.status == "open" }
        val urgentCount = tickets.count { it.priority == "urgent" || it.priority == "high" }
        
        if (openCount > 0 || urgentCount > 0) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (openCount > 0) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Email, null, tint = Color(0xFFFF9800), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("$openCount", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFFE65100))
                                Text("Open", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
                if (urgentCount > 0) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = Color(0xFFD32F2F), modifier = Modifier.size(24.dp))
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text("$urgentCount", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFFD32F2F))
                                Text("Urgent/High", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
        
        // Action message
        if (actionMessage.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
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
            Spacer(Modifier.height(8.dp))
        }
        
        // Loading indicator
        if (isUpdating) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Color(0xFF2563EB))
        }
        
        // Content
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF2563EB))
            }
        } else if (tickets.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🎫", fontSize = 56.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("No tickets", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Support tickets from users will appear here", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(tickets) { ticket ->
                    TicketCard(
                        ticket = ticket,
                        onRespond = {
                            selectedTicket = ticket
                            showResponseDialog = true
                        },
                        onResolve = { updateTicket(ticket.id, status = "resolved") }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
    
    // Response Dialog
    if (showResponseDialog && selectedTicket != null) {
        TicketResponseDialog(
            ticket = selectedTicket!!,
            isUpdating = isUpdating,
            onDismiss = { showResponseDialog = false },
            onSubmit = { response, shouldResolve ->
                updateTicket(
                    selectedTicket!!.id,
                    status = if (shouldResolve) "resolved" else "in_progress",
                    vendorResponse = response
                )
            }
        )
    }
}

@Composable
private fun TicketCard(
    ticket: SupportTicket,
    onRespond: () -> Unit,
    onResolve: () -> Unit
) {
    val priorityConfig = when (ticket.priority.lowercase()) {
        "urgent" -> Triple(Color(0xFFD32F2F), Color(0xFFFFEBEE), "🔴 URGENT")
        "high" -> Triple(Color(0xFFFF5722), Color(0xFFFBE9E7), "🟠 High")
        "medium" -> Triple(Color(0xFFFF9800), Color(0xFFFFF3E0), "🟡 Medium")
        else -> Triple(Color(0xFF9E9E9E), Color(0xFFF5F5F5), "⚪ Low")
    }
    
    val statusConfig = when (ticket.status.lowercase()) {
        "open" -> Pair(Color(0xFFFF9800), "Open")
        "in_progress" -> Pair(Color(0xFF2563EB), "In Progress")
        "resolved" -> Pair(Color(0xFF4CAF50), "Resolved")
        "closed" -> Pair(Color(0xFF9E9E9E), "Closed")
        else -> Pair(Color.Gray, ticket.status)
    }
    
    val isOpen = ticket.status.lowercase() == "open"
    val isInProgress = ticket.status.lowercase() == "in_progress"
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isOpen) 4.dp else 1.dp)
    ) {
        Column {
            // Priority banner for urgent/high
            if (ticket.priority.lowercase() in listOf("urgent", "high")) {
                Surface(modifier = Modifier.fillMaxWidth(), color = priorityConfig.second) {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(priorityConfig.third, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = priorityConfig.first)
                    }
                }
            }
            
            Column(Modifier.padding(16.dp)) {
                // Header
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
                            Text(ticket.item_name ?: "Unknown", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Surface(shape = RoundedCornerShape(16.dp), color = statusConfig.first.copy(alpha = 0.15f)) {
                        Text(statusConfig.second, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = statusConfig.first, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                
                // Description
                Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))) {
                    Text(ticket.description, modifier = Modifier.padding(12.dp), fontSize = 13.sp, color = Color.DarkGray, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
                
                Spacer(Modifier.height(12.dp))
                
                // User info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(ticket.user_name ?: "User", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.Default.Schedule, null, tint = Color.Gray, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(ticket.created_at?.take(10) ?: "", fontSize = 12.sp, color = Color.Gray)
                }
                
                // Vendor response if exists
                if (!ticket.vendor_response.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                        Column(Modifier.padding(12.dp)) {
                            Text("Your Response:", fontWeight = FontWeight.Medium, fontSize = 12.sp, color = Color(0xFF2563EB))
                            Text(ticket.vendor_response, fontSize = 13.sp, color = Color.DarkGray)
                        }
                    }
                }
                
                // Action buttons
                if (isOpen || isInProgress) {
                    Spacer(Modifier.height(16.dp))
                    Divider(color = Color(0xFFEEEEEE))
                    Spacer(Modifier.height(12.dp))
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onRespond,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Reply, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Respond")
                        }
                        Button(
                            onClick = onResolve,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                        ) {
                            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Resolve")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TicketResponseDialog(
    ticket: SupportTicket,
    isUpdating: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (response: String, shouldResolve: Boolean) -> Unit
) {
    var response by remember { mutableStateOf(ticket.vendor_response ?: "") }
    var shouldResolve by remember { mutableStateOf(false) }
    
    AlertDialog(
        onDismissRequest = { if (!isUpdating) onDismiss() },
        title = { Text("Respond to Ticket", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB)) },
        text = {
            Column {
                Text("Subject: ${ticket.subject}", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Spacer(Modifier.height(4.dp))
                Text("From: ${ticket.user_name}", fontSize = 13.sp, color = Color.Gray)
                
                Spacer(Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = response,
                    onValueChange = { response = it },
                    label = { Text("Your Response") },
                    placeholder = { Text("Type your response to the customer...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp)
                )
                
                Spacer(Modifier.height(12.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = shouldResolve, onCheckedChange = { shouldResolve = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Mark as resolved", fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(response, shouldResolve) },
                enabled = !isUpdating && response.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
            ) {
                if (isUpdating) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Send")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isUpdating) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}
