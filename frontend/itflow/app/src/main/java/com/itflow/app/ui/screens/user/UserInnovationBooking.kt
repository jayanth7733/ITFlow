package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserInnovationBookingScreen(
    navController: NavController,
    propertyId: Int
) {
    var property by remember { mutableStateOf<RentalProperty?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }
    var isBooking by remember { mutableStateOf(false) }
    var bookingMessage by remember { mutableStateOf("") }
    var bookingSuccess by remember { mutableStateOf(false) }

    // Booking fields
    val today = LocalDate.now()
    var selectedDate by remember { mutableStateOf(today) }
    var startHour by remember { mutableStateOf(9) }
    var endHour by remember { mutableStateOf(10) }
    var notes by remember { mutableStateOf("") }
    var promoCode by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Calculate pricing
    val hours = (endHour - startHour).coerceAtLeast(1)
    val hourlyRate = property?.hourly_rate?.toDoubleOrNull() ?: 0.0
    val subtotal = hourlyRate * hours
    val gst = subtotal * 0.18 // 18% GST
    val totalAmount = subtotal + gst

    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // Load property
    fun loadProperty() {
        isLoading = true
        scope.launch {
            try {
                val response = ApiClient.apiService.getAllProperties()
                if (response.isSuccessful && response.body()?.success == true) {
                    property = response.body()!!.properties.find { it.id == propertyId }
                    if (property == null) {
                        errorMessage = "Property not found"
                    }
                }
            } catch (e: Exception) {
                errorMessage = "Error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Book space
    fun bookSpace() {
        val userId = SessionManager.userId
        if (userId == null) {
            bookingMessage = "Please login to book"
            bookingSuccess = false
            return
        }

        isBooking = true
        scope.launch {
            try {
                val request = CreateSpaceBookingRequest(
                    user_id = userId,
                    property_id = propertyId,
                    booking_date = selectedDate.format(dateFormatter),
                    start_time = String.format("%02d:00:00", startHour),
                    end_time = String.format("%02d:00:00", endHour),
                    notes = notes.ifBlank { null }
                )
                val response = ApiClient.apiService.createSpaceBooking(request)
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    bookingMessage = result.message
                    bookingSuccess = result.success
                    if (result.success) {
                        // Navigate to confirmation or back
                        navController.navigate("user_space_bookings") {
                            popUpTo("user_home") { inclusive = false }
                        }
                    }
                } else {
                    bookingMessage = "Booking failed"
                    bookingSuccess = false
                }
            } catch (e: Exception) {
                bookingMessage = "Error: ${e.message}"
                bookingSuccess = false
            } finally {
                isBooking = false
            }
        }
    }

    LaunchedEffect(propertyId) {
        loadProperty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FC))
            .verticalScroll(scrollState)
    ) {

        /* ---------------- TOP BAR ---------------- */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { navController.popBackStack() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Booking Summary",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Loading
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF2563EB))
            }
        }
        // Error
        else if (errorMessage.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("⚠️ $errorMessage", color = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { loadProperty() }) {
                        Text("Retry")
                    }
                }
            }
        }
        // Booking form
        else if (property != null) {
            val prop = property!!

            // Booking Message
            if (bookingMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (bookingSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    )
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Text(if (bookingSuccess) "✅" else "⚠️")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            bookingMessage,
                            color = if (bookingSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            /* ---------------- PROPERTY INFO CARD ---------------- */

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFFE9EEF5), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (prop.property_type) {
                                "Innovation Lab" -> "🔬"
                                "Meeting Room" -> "💼"
                                "Conference Hall" -> "🎤"
                                "Co-working Space" -> "💻"
                                "Training Room" -> "📚"
                                else -> "🏢"
                            },
                            fontSize = 28.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prop.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(prop.property_type, fontSize = 13.sp, color = Color(0xFF2563EB))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.People, null, Modifier.size(14.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${prop.capacity} people", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Text(
                        text = "₹${prop.hourly_rate}/hr",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2563EB)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- BOOKING DETAILS CARD ---------------- */

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        text = "Booking Details",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Date Selector
                    Text("Date", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, null, Modifier.size(18.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(selectedDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy")))
                        }
                        Row {
                            IconButton(onClick = { 
                                if (selectedDate > today) selectedDate = selectedDate.minusDays(1) 
                            }) {
                                Icon(Icons.Default.Remove, null)
                            }
                            IconButton(onClick = { selectedDate = selectedDate.plusDays(1) }) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    // Start Time
                    Text("Start Time", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, null, Modifier.size(18.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${startHour}:00")
                        }
                        Row {
                            IconButton(onClick = { 
                                if (startHour > 6) { 
                                    startHour--
                                    if (endHour <= startHour) endHour = startHour + 1 
                                }
                            }) {
                                Icon(Icons.Default.Remove, null)
                            }
                            IconButton(onClick = { 
                                if (startHour < 22) { 
                                    startHour++
                                    if (endHour <= startHour) endHour = startHour + 1 
                                }
                            }) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                    }

                    // End Time
                    Text("End Time", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, null, Modifier.size(18.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${endHour}:00")
                        }
                        Row {
                            IconButton(onClick = { if (endHour > startHour + 1) endHour-- }) {
                                Icon(Icons.Default.Remove, null)
                            }
                            IconButton(onClick = { if (endHour < 23) endHour++ }) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Duration display
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F3F6), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.AccessTime, null, Modifier.size(18.dp), tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$hours hour(s) booking",
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF2563EB)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- ORDER DETAILS CARD ---------------- */

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        text = "Order Details",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(prop.name, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text("${hours} hour(s) × ₹${prop.hourly_rate}", fontSize = 12.sp, color = Color.Gray)
                        }
                        Text("₹${"%.2f".format(subtotal)}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("GST (18%)", fontSize = 13.sp)
                            Text("Tax", fontSize = 11.sp, color = Color.Gray)
                        }
                        Text("₹${"%.2f".format(gst)}", fontSize = 13.sp)
                    }

                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color(0xFFE0E0E0)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "₹${"%.2f".format(totalAmount)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2563EB)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- NOTES CARD ---------------- */

            Card(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {

                Column(modifier = Modifier.padding(16.dp)) {

                    Text(
                        text = "Additional Notes",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = { Text("Any special requirements? (optional)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false,
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            /* ---------------- CONFIRM BUTTON ---------------- */

            Button(
                onClick = { bookSpace() },
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB)
                ),
                enabled = !isBooking && hours > 0
            ) {
                if (isBooking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Confirm Booking • ₹${"%.2f".format(totalAmount)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
