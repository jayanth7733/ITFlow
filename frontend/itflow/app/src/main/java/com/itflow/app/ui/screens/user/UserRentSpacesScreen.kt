@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * User Rent Spaces Screen - Browse and Book Spaces
 */
@Composable
fun UserRentSpacesScreen(
    navController: NavController
) {
    var properties by remember { mutableStateOf<List<RentalProperty>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedProperty by remember { mutableStateOf<RentalProperty?>(null) }
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    val scope = rememberCoroutineScope()
    
    fun loadProperties() {
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getAllProperties()
                if (response.isSuccessful && response.body()?.success == true) {
                    properties = response.body()!!.properties
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            } finally {
                isLoading = false
            }
        }
    }
    
    LaunchedEffect(Unit) { loadProperties() }
    
    val filteredProperties = properties.filter {
        it.name.contains(searchQuery, ignoreCase = true) ||
        it.property_type.contains(searchQuery, ignoreCase = true) ||
        (it.location?.contains(searchQuery, ignoreCase = true) == true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rent Spaces") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { loadProperties() }) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate("user_bundle") },
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Bundle")
            }
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Search
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search spaces...") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )
            
            // Message
            if (actionMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Text(if (actionSuccess) "✅" else "⚠️")
                        Spacer(Modifier.width(8.dp))
                        Text(actionMessage, fontSize = 13.sp, color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F))
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            
            // Count
            Text(
                "${filteredProperties.size} spaces available",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 13.sp,
                color = Color.Gray
            )
            
            Spacer(Modifier.height(8.dp))
            
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (filteredProperties.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏢", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No spaces found", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredProperties) { property ->
                        SpaceCard(property = property, onBook = { selectedProperty = property })
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
    
    // Booking Dialog
    selectedProperty?.let { property ->
        BookSpaceDialog(
            property = property,
            onDismiss = { selectedProperty = null },
            onBook = { date, startTime, endTime, notes ->
                val userId = SessionManager.userId
                if (userId == null) {
                    actionMessage = "Please login to book"
                    actionSuccess = false
                    selectedProperty = null
                    return@BookSpaceDialog
                }
                
                scope.launch {
                    try {
                        val request = CreateSpaceBookingRequest(
                            user_id = userId,
                            property_id = property.id,
                            booking_date = date,
                            start_time = startTime,
                            end_time = endTime,
                            notes = notes.ifBlank { null }
                        )
                        val response = ApiClient.apiService.createSpaceBooking(request)
                        if (response.isSuccessful && response.body() != null) {
                            actionMessage = response.body()!!.message
                            actionSuccess = response.body()!!.success
                        }
                    } catch (e: Exception) {
                        actionMessage = "Error: ${e.message}"
                        actionSuccess = false
                    }
                    selectedProperty = null
                }
            }
        )
    }
}

@Composable
private fun SpaceCard(property: RentalProperty, onBook: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            // Property Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFFF5F0FF)),
                contentAlignment = Alignment.Center
            ) {
                if (!property.image_url.isNullOrEmpty()) {
                    AsyncImage(
                        model = property.image_url,
                        contentDescription = property.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.MeetingRoom,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = Color(0xFF8B5CF6).copy(alpha = 0.5f)
                    )
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(property.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(property.property_type, fontSize = 13.sp, color = Color(0xFF8B5CF6))
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF2E7D32).copy(alpha = 0.1f)
                    ) {
                        Text("Available", color = Color(0xFF2E7D32), fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Row {
                        Icon(Icons.Default.People, null, Modifier.size(16.dp), tint = Color.Gray)
                        Spacer(Modifier.width(4.dp))
                        Text("${property.capacity} people", fontSize = 13.sp, color = Color.Gray)
                    }
                    Text("₹${property.hourly_rate}/hr", fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6))
                }
                
                if (!property.location.isNullOrEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, null, Modifier.size(14.dp), tint = Color.Gray)
                        Spacer(Modifier.width(4.dp))
                        Text(property.location, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                
                if (!property.vendor_name.isNullOrEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Store, null, Modifier.size(14.dp), tint = Color.Gray)
                        Spacer(Modifier.width(4.dp))
                        Text(property.vendor_name, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                
                Button(
                    onClick = onBook,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6))
                ) {
                    Icon(Icons.Default.Event, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Book Now")
                }
            }
        }
    }
}

@Composable
private fun BookSpaceDialog(
    property: RentalProperty,
    onDismiss: () -> Unit,
    onBook: (date: String, startTime: String, endTime: String, notes: String) -> Unit
) {
    val today = LocalDate.now()
    var selectedDate by remember { mutableStateOf(today) }
    var startHour by remember { mutableStateOf(9) }
    var endHour by remember { mutableStateOf(10) }
    var notes by remember { mutableStateOf("") }
    var isBooking by remember { mutableStateOf(false) }
    
    val hours = endHour - startHour
    val hourlyRate = property.hourly_rate.toDoubleOrNull() ?: 0.0
    val totalAmount = hourlyRate * hours
    
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    
    AlertDialog(
        onDismissRequest = { if (!isBooking) onDismiss() },
        title = { Text("Book Space", fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6)) },
        text = {
            Column {
                if (!property.image_url.isNullOrEmpty()) {
                    AsyncImage(
                        model = property.image_url,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Text(property.name, fontWeight = FontWeight.Medium)
                Text("₹${property.hourly_rate}/hour", fontSize = 13.sp, color = Color.Gray)
                
                Spacer(Modifier.height(16.dp))
                
                // Date
                Text("Date", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")))
                    Row {
                        IconButton(onClick = { if (selectedDate > today) selectedDate = selectedDate.minusDays(1) }) {
                            Icon(Icons.Default.Remove, null)
                        }
                        IconButton(onClick = { selectedDate = selectedDate.plusDays(1) }) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                }
                
                Spacer(Modifier.height(8.dp))
                
                // Start Time
                Text("Start Time", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${startHour}:00")
                    Row {
                        IconButton(onClick = { if (startHour > 6) { startHour--; if (endHour <= startHour) endHour = startHour + 1 } }) {
                            Icon(Icons.Default.Remove, null)
                        }
                        IconButton(onClick = { if (startHour < 22) { startHour++; if (endHour <= startHour) endHour = startHour + 1 } }) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                }
                
                // End Time
                Text("End Time", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${endHour}:00")
                    Row {
                        IconButton(onClick = { if (endHour > startHour + 1) endHour-- }) {
                            Icon(Icons.Default.Remove, null)
                        }
                        IconButton(onClick = { if (endHour < 23) endHour++ }) {
                            Icon(Icons.Default.Add, null)
                        }
                    }
                }
                
                Spacer(Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(Modifier.height(16.dp))
                
                Divider()
                
                Spacer(Modifier.height(12.dp))
                
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Duration:", color = Color.Gray)
                    Text("$hours hour(s)", fontWeight = FontWeight.Medium)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total:", color = Color.Gray)
                    Text("₹${"%.2f".format(totalAmount)}", fontWeight = FontWeight.Bold, color = Color(0xFF8B5CF6))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    isBooking = true
                    val startTimeStr = String.format("%02d:00:00", startHour)
                    val endTimeStr = String.format("%02d:00:00", endHour)
                    onBook(selectedDate.format(dateFormatter), startTimeStr, endTimeStr, notes)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                enabled = !isBooking && hours > 0
            ) {
                if (isBooking) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White)
                else Text("Confirm Booking")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isBooking) { Text("Cancel") }
        }
    )
}
