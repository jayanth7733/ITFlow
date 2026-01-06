@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.admin

import androidx.compose.foundation.clickable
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Admin Tenders Screen - Manage Tenders and Bids
 */
@Composable
fun AdminTendersScreen(
    mainNavController: NavController
) {
    var tenders by remember { mutableStateOf<List<Tender>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedTender by remember { mutableStateOf<Tender?>(null) }
    var viewingBidsFor by remember { mutableStateOf<Tender?>(null) }
    
    val scope = rememberCoroutineScope()
    

    
    fun loadTenders() {
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getAdminTenders()
                if (response.isSuccessful && response.body()?.success == true) {
                    tenders = response.body()!!.tenders
                }
            } catch (e: Exception) {
                // error
            } finally {
                isLoading = false
            }
        }
    }
    
    // Initial load and polling
    LaunchedEffect(Unit) { 
        while(true) {
            loadTenders()
            kotlinx.coroutines.delay(10000) // Poll every 10 seconds
        }
    }
    
    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tender Management", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Row {
                IconButton(onClick = { loadTenders() }) {
                    Icon(Icons.Default.Refresh, "Refresh")
                }
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = Color(0xFF1976D2),
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Add, "Add", tint = Color.White)
                }
            }
        }
        
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (tenders.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tenders created yet")
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tenders) { tender ->
                    AdminTenderCard(tender, onViewBids = { viewingBidsFor = tender })
                }
            }
        }
    }
    
    // Create Dialog
    if (showCreateDialog) {
        CreateTenderDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { title, cat, qty, price, start, end, desc ->
                scope.launch {
                    try {
                        val request = CreateTenderRequest(
                            title = title,
                            category = cat,
                            quantity = qty,
                            base_price = price,
                            bid_start_time = start,
                            bid_end_time = end,
                            description = desc,
                            status = "open"
                        )
                        val response = ApiClient.apiService.createTender(request)
                        if (response.isSuccessful && response.body()?.success == true) {
                            loadTenders()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    showCreateDialog = false
                }
            }
        )
    }
    
    // View Bids Sheet/Dialog
    viewingBidsFor?.let { tender ->
        TenderBidsDialog(
            tender = tender,
            onDismiss = { viewingBidsFor = null },
            onAward = { bid ->
                scope.launch {
                    try {
                        val request = UpdateTenderRequest(
                            tender_id = tender.id,
                            winner_vendor_id = bid.vendor_id,
                            winning_bid = bid.bid_amount.toDoubleOrNull()
                        )
                        val response = ApiClient.apiService.updateTender(request)
                        if (response.isSuccessful) {
                            loadTenders()
                            viewingBidsFor = null
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        )
    }
}

@Composable
fun AdminTenderCard(tender: Tender, onViewBids: () -> Unit) {
    val statusColor = when (tender.status) {
        "open" -> Color(0xFF2E7D32)
        "closed" -> Color.Gray
        "awarded" -> Color(0xFF1976D2)
        else -> Color.Black
    }
    
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tender.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(tender.status.uppercase(), color = statusColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Base: ₹${tender.base_price}", fontSize = 13.sp)
                Text("Qty: ${tender.quantity}", fontSize = 13.sp)
            }
            Spacer(Modifier.height(8.dp))
            if (tender.winner_name != null) {
                Text("Winner: ${tender.winner_name}", fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                Text("Bid: ₹${tender.winning_bid}", fontSize = 13.sp)
            } else {
                Text("Bids: ${tender.bid_count ?: 0}", fontWeight = FontWeight.Medium)
                if ((tender.bid_count ?: 0) > 0) {
                     Text("Highest: ₹${tender.highest_bid ?: "0"}", fontSize = 13.sp, color = Color(0xFF2E7D32))
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onViewBids,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
            ) {
                Text(if (tender.status == "awarded") "View Bids (Awarded)" else "View & Manage Bids")
            }
        }
    }
}

@Composable
fun CreateTenderDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, Int, Double, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var basePrice by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    // Simplified date handling for demo - assumes standard format or adds current time
    val today = LocalDate.now().toString()
    val nextWeek = LocalDate.now().plusDays(7).toString()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Tender") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = quantity, onValueChange = { quantity = it }, label = { Text("Qty") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = basePrice, onValueChange = { basePrice = it }, label = { Text("Base Price") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantity.toIntOrNull() ?: 1
                    val price = basePrice.toDoubleOrNull() ?: 0.0
                    // Hardcoding dates for simplicity as requested "admin allocate time"
                    // Ideally would use DatePicker
                    val start = "$today 09:00:00"
                    val end = "$nextWeek 18:00:00"
                    if (title.isNotBlank()) onCreate(title, category, qty, price, start, end, description)
                }
            ) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun TenderBidsDialog(tender: Tender, onDismiss: () -> Unit, onAward: (TenderBid) -> Unit) {
    var bids by remember { mutableStateOf<List<TenderBid>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    LaunchedEffect(tender.id) {
        try {
            val response = ApiClient.apiService.getTenderBids(TenderIdRequest(tender.id))
            if (response.isSuccessful && response.body()?.success == true) {
                bids = response.body()!!.bids
            }
        } catch(e: Exception) {} finally { isLoading = false }
    }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Bids for ${tender.title}") },
        text = {
            if (isLoading) CircularProgressIndicator()
            else if (bids.isEmpty()) Text("No bids received yet.")
            else {
                LazyColumn(modifier = Modifier.heightIn(max = 400.dp)) {
                    // Bids are sorted by amount DESC from API (highest first)
                    items(bids) { bid ->
                        Card(
                            Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (bid.vendor_id == tender.winner_vendor_id) Color(0xFFE8F5E9) else Color(0xFFF5F5F5)
                            )
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(bid.vendor_name ?: "Unknown Vendor", fontWeight = FontWeight.Bold)
                                    Text("₹${bid.bid_amount}", fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                                }
                                Text("Rating: ${bid.vendor_rating ?: "N/A"}", fontSize = 12.sp)
                                if (bid.notes != null) Text("Note: ${bid.notes}", fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                
                                if (tender.status == "open" && tender.winner_vendor_id == null) {
                                    Button(
                                        onClick = { onAward(bid) },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(36.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                                    ) { Text("Award Tender") }
                                } else if (bid.vendor_id == tender.winner_vendor_id) {
                                    Text("🏆 WINNER", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
