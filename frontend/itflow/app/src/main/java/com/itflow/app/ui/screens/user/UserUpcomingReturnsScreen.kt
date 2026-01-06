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
fun UserUpcomingReturnsScreen(
    navController: NavController
) {
    var deviceRentals by remember { mutableStateOf<List<UserRental>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    
    fun loadReturns() {
        val userId = SessionManager.userId ?: return
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                // Load active rentals
                val rentalResponse = ApiClient.apiService.getUserRentals(
                    UserRentalsRequest(user_id = userId, status = null)
                )
                if (rentalResponse.isSuccessful && rentalResponse.body()?.success == true) {
                    val allRentals = rentalResponse.body()!!.rentals.filter {
                        // Exclude pending, completed, cancelled, rejected
                        it.status !in listOf("pending", "completed", "cancelled", "rejected")
                    }
                    
                    // Sort by end date (earliest return first)
                    deviceRentals = allRentals.sortedBy { rental ->
                        try {
                            LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
                        } catch (e: Exception) {
                            LocalDate.MAX
                        }
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error loading returns: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadReturns() }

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
                            Text("Upcoming Returns", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text("Devices due for return soon", fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                    IconButton(
                        onClick = { loadReturns() },
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = Color.White)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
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
                        Button(onClick = { loadReturns() }) { Text("Retry") }
                    }
                }
            }
            deviceRentals.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🎉", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No upcoming returns", fontWeight = FontWeight.Bold)
                        Text("You have no devices due for return", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(deviceRentals) { rental ->
                        UpcomingReturnItemCard(rental)
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            }
        }
    }
}

@Composable
private fun UpcomingReturnItemCard(rental: UserRental) {
    // Calculate days remaining
    val daysRemaining = try {
        val today = LocalDate.now()
        val endDate = LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        ChronoUnit.DAYS.between(today, endDate).toInt()
    } catch (e: Exception) {
        -1
    }

    val urgencyColor = when {
        daysRemaining <= 1 -> Color(0xFFD32F2F) // Critical (Today or Tomorrow)
        daysRemaining <= 3 -> Color(0xFFF57C00) // Warning (Next 3 days)
        else -> Color(0xFF2E7D32) // Healthy
    }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header: Device Info + Urgency Badge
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
                        Text(rental.vendor_company_name, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = urgencyColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        if (daysRemaining == 0) "DUE TODAY" 
                        else if (daysRemaining == 1) "Due Tomorrow"
                        else if (daysRemaining < 0) "OVERDUE"
                        else "$daysRemaining Days Left",
                        color = urgencyColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            Divider(color = Color(0xFFEEEEEE))
            Spacer(modifier = Modifier.height(14.dp))
            
            // Return Details Grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("Return Date", fontSize = 11.sp, color = Color.Gray)
                    Text(rental.end_date.take(10), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                
                Column {
                    Text("Status", fontSize = 11.sp, color = Color.Gray)
                    Text(rental.status.replaceFirstChar { it.uppercaseChar() }, fontSize = 13.sp, color = Color(0xFF2563EB))
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text("Security Deposit", fontSize = 11.sp, color = Color.Gray)
                    // Assuming deposit is part of rental or just showing total for now
                    Text("₹${rental.total_amount}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) 
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Button removed as per request
            if (daysRemaining <= 0) {
                 Button(
                    onClick = { /* Request extension logic */ },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = urgencyColor),
                    shape = RoundedCornerShape(8.dp)
                ) {
                     Text("Request Time Extension")
                }
            }
        }
    }
}
