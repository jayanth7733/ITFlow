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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Vendor Bids Screen - View open tenders and my bids
 */
@Composable
fun VendorMyBidsScreen(
    navController: NavController
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: Open Tenders, 1: My Bids
    
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.White,
            contentColor = Color(0xFF2563EB)
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                Text("Open Tenders", modifier = Modifier.padding(16.dp))
            }
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                Text("My Bids", modifier = Modifier.padding(16.dp))
            }
        }
        
        when (selectedTab) {
            0 -> OpenTendersList()
            1 -> MyBidsList()
        }
    }
}

@Composable
fun OpenTendersList() {
    var tenders by remember { mutableStateOf<List<Tender>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var bidTender by remember { mutableStateOf<Tender?>(null) }
    
    val scope = rememberCoroutineScope()
    

    
    fun loadTenders() {
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getOpenTenders()
                if (response.isSuccessful && response.body()?.success == true) {
                    tenders = response.body()!!.tenders
                }
            } catch (e: Exception) {
                // Ignore error
            } finally {
                isLoading = false
            }
        }
    }
    
    // Polling for updates
    LaunchedEffect(Unit) { 
        while(true) {
            loadTenders()
            kotlinx.coroutines.delay(10000)
        }
    }
    
    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else if (tenders.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("\uD83D\uDCDC", fontSize = 48.sp)
                Text("No open tenders", fontWeight = FontWeight.Bold)
            }
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(tenders) { tender ->
                TenderCard(tender, onBid = { bidTender = tender })
            }
        }
    }
    
    bidTender?.let { tender ->
        BidDialog(
            tender = tender,
            onDismiss = { bidTender = null },
            onBid = { amount, notes ->
                scope.launch {
                    try {
                        val vendorId = SessionManager.vendorId ?: return@launch
                        val request = SubmitBidRequest(tender.id, vendorId, amount, notes)
                        val response = ApiClient.apiService.submitBid(request)
                        if (response.isSuccessful && response.body()?.success == true) {
                            loadTenders()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    bidTender = null
                }
            }
        )
    }
}

@Composable
fun MyBidsList() {
    var bids by remember { mutableStateOf<List<TenderBid>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    
    val scope = rememberCoroutineScope()
    
    fun loadBids() {
        isLoading = true
        scope.launch {
            try {
                val vendorId = SessionManager.vendorId ?: return@launch
                val response = ApiClient.apiService.getVendorBids(VendorIdRequest(vendorId))
                if (response.isSuccessful && response.body()?.success == true) {
                    bids = response.body()!!.bids
                }
            } catch (e: Exception) {
                // Ignore error
            } finally {
                isLoading = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadBids() }
    
    if (isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    } else if (bids.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No bids placed yet", color = Color.Gray)
        }
    } else {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(bids) { bid ->
                MyBidCard(bid)
            }
        }
    }
}

@Composable
fun TenderCard(tender: Tender, onBid: () -> Unit) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(tender.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Surface(color = Color(0xFFE3F2FD), shape = RoundedCornerShape(12.dp)) {
                    Text("Qty: ${tender.quantity}", color = Color(0xFF1976D2), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(tender.description ?: "", fontSize = 13.sp, color = Color.Gray)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Base Price", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${tender.base_price}", fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Ends At", fontSize = 11.sp, color = Color.Gray)
                    Text(tender.bid_end_time.take(10), fontWeight = FontWeight.Medium)
                }
                Button(onClick = onBid, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))) {
                    Text("Bid Now")
                }
            }
            if ((tender.bid_count ?: 0) > 0) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.People, null, Modifier.size(14.dp), tint = Color.Gray)
                    Spacer(Modifier.width(4.dp))
                    Text("${tender.bid_count} bids placed", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun MyBidCard(bid: TenderBid) {
    val statusColor = when {
        bid.tender_status == "awarded" && bid.winner_vendor_id == bid.vendor_id -> Color(0xFF2E7D32)
        bid.tender_status == "awarded" -> Color(0xFFD32F2F)
        else -> Color(0xFFFF9800)
    }
    
    val statusText = when {
        bid.tender_status == "awarded" && bid.winner_vendor_id == bid.vendor_id -> "WON"
        bid.tender_status == "awarded" -> "LOST"
        else -> "PENDING"
    }

    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(bid.tender_title, fontWeight = FontWeight.Bold)
                Text(statusText, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("My Bid", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${bid.bid_amount}", fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
                Column {
                    Text("Bid Date", fontSize = 11.sp, color = Color.Gray)
                    Text(bid.bid_time?.take(10) ?: "", fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun BidDialog(tender: Tender, onDismiss: () -> Unit, onBid: (Double, String) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Place Bid") },
        text = {
            Column {
                Text("For: ${tender.title}")
                Text("Base Price: ₹${tender.base_price}", fontSize = 12.sp, color = Color.Gray)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Your Bid Amount (₹)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val bidAmount = amount.toDoubleOrNull()
                    if (bidAmount != null && bidAmount > 0) {
                        onBid(bidAmount, notes)
                    }
                },
                enabled = amount.isNotBlank()
            ) { Text("Submit Bid") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
