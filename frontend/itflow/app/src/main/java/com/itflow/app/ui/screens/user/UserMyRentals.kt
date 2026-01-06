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
import kotlinx.coroutines.launch
import java.net.URLEncoder

@Composable
fun UserMyRentalsScreen(
    navController: NavController
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Devices", "Spaces")

    // Device rentals state
    var rentals by remember { mutableStateOf<List<UserRental>>(emptyList()) }
    var isLoadingRentals by remember { mutableStateOf(true) }
    var rentalError by remember { mutableStateOf("") }
    var selectedRentalFilter by remember { mutableStateOf("all") }
    var cancelRental by remember { mutableStateOf<UserRental?>(null) }

    // Space bookings state
    var bookings by remember { mutableStateOf<List<SpaceBooking>>(emptyList()) }
    var isLoadingBookings by remember { mutableStateOf(true) }
    var bookingError by remember { mutableStateOf("") }
    var selectedBookingFilter by remember { mutableStateOf("all") }
    var cancelBooking by remember { mutableStateOf<SpaceBooking?>(null) }

    // Action messages
    var actionMessage by remember { mutableStateOf("") }
    var actionSuccess by remember { mutableStateOf(false) }
    
    // Rating state
    var showRatingDialog by remember { mutableStateOf(false) }
    var ratingBookingType by remember { mutableStateOf("") }
    var ratingBookingId by remember { mutableStateOf(0) }
    var ratingItemName by remember { mutableStateOf("") }
    var selectedRating by remember { mutableStateOf(0) }
    var isSubmittingRating by remember { mutableStateOf(false) }
    var existingRating by remember { mutableStateOf(0) } // For edit mode
    
    // Track existing ratings for each booking
    var rentalRatings by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var spaceRatings by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    val scope = rememberCoroutineScope()

    // Load device rentals
    fun loadRentals() {
        val userId = SessionManager.userId ?: return
        isLoadingRentals = true
        rentalError = ""
        scope.launch {
            try {
                val status = if (selectedRentalFilter == "all") null else selectedRentalFilter
                val request = UserRentalsRequest(user_id = userId, status = status)
                val response = ApiClient.apiService.getUserRentals(request)
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    if (result.success) {
                        rentals = result.rentals
                    }
                }
            } catch (e: Exception) {
                rentalError = "Error: ${e.message}"
            } finally {
                isLoadingRentals = false
            }
        }
    }

    // Load space bookings
    fun loadBookings() {
        val userId = SessionManager.userId ?: return
        isLoadingBookings = true
        bookingError = ""
        scope.launch {
            try {
                val status = if (selectedBookingFilter == "all") null else selectedBookingFilter
                val request = UserSpaceBookingsRequest(user_id = userId, status = status)
                val response = ApiClient.apiService.getUserSpaceBookings(request)
                if (response.isSuccessful && response.body()?.success == true) {
                    bookings = response.body()!!.bookings
                }
            } catch (e: Exception) {
                bookingError = "Error: ${e.message}"
            } finally {
                isLoadingBookings = false
            }
        }
    }
    
    // Fetch existing ratings for completed bookings
    fun fetchRatings() {
        scope.launch {
            // Fetch ratings for completed rentals
            val completedRentals = rentals.filter { it.status == "completed" }
            val rentalMap = mutableMapOf<Int, Int>()
            completedRentals.forEach { rental ->
                try {
                    val response = ApiClient.apiService.getRating(GetRatingRequest("rental", rental.id))
                    if (response.isSuccessful && response.body()?.rating != null) {
                        rentalMap[rental.id] = response.body()!!.rating!!.rating.toInt()
                    }
                } catch (e: Exception) { /* ignore */ }
            }
            rentalRatings = rentalMap
            
            // Fetch ratings for completed space bookings
            val completedBookings = bookings.filter { it.status == "completed" }
            val spaceMap = mutableMapOf<Int, Int>()
            completedBookings.forEach { booking ->
                try {
                    val response = ApiClient.apiService.getRating(GetRatingRequest("space", booking.id))
                    if (response.isSuccessful && response.body()?.rating != null) {
                        spaceMap[booking.id] = response.body()!!.rating!!.rating.toInt()
                    }
                } catch (e: Exception) { /* ignore */ }
            }
            spaceRatings = spaceMap
        }
    }

    // Cancel device rental
    fun performCancelRental(rental: UserRental) {
        val userId = SessionManager.userId ?: return
        scope.launch {
            try {
                val request = CancelRentalRequest(rental_id = rental.id, user_id = userId)
                val response = ApiClient.apiService.cancelRental(request)
                if (response.isSuccessful && response.body() != null) {
                    actionMessage = response.body()!!.message
                    actionSuccess = response.body()!!.success
                    if (actionSuccess) loadRentals()
                }
            } catch (e: Exception) {
                actionMessage = "Error: ${e.message}"
                actionSuccess = false
            }
            cancelRental = null
        }
    }

    // Cancel space booking
    fun performCancelBooking(booking: SpaceBooking) {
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

    // Load data on filter change
    LaunchedEffect(selectedRentalFilter) {
        loadRentals()
    }

    LaunchedEffect(selectedBookingFilter) {
        loadBookings()
    }
    
    // Fetch ratings when rentals/bookings change
    LaunchedEffect(rentals, bookings) {
        if (rentals.isNotEmpty() || bookings.isNotEmpty()) {
            fetchRatings()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "My Bookings",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ) 
                },
                actions = {
                    IconButton(onClick = { 
                        if (selectedTab == 0) loadRentals() else loadBookings()
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFF6F8FC)
                )
            )
        },
        containerColor = Color(0xFFF6F8FC)
    ) { padding ->

        Column(modifier = Modifier.padding(padding)) {

            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = Color(0xFF2563EB)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (index == 0) Icons.Default.Devices else Icons.Default.MeetingRoom,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(title)
                                // Count badge
                                val count = if (index == 0) rentals.size else bookings.size
                                if (count > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selectedTab == index) Color(0xFF2563EB) else Color.Gray.copy(alpha = 0.3f)
                                    ) {
                                        Text(
                                            text = count.toString(),
                                            fontSize = 11.sp,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }

            // Action message
            if (actionMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (actionSuccess) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    )
                ) {
                    Row(modifier = Modifier.padding(12.dp)) {
                        Text(if (actionSuccess) "✅" else "⚠️")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            actionMessage,
                            color = if (actionSuccess) Color(0xFF2E7D32) else Color(0xFFD32F2F),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Content based on selected tab
            when (selectedTab) {
                0 -> DeviceRentalsTab(
                    rentals = rentals,
                    isLoading = isLoadingRentals,
                    error = rentalError,
                    selectedFilter = selectedRentalFilter,
                    onFilterChange = { selectedRentalFilter = it },
                    onCancel = { cancelRental = it },
                    onRetry = { loadRentals() },
                    onChat = { vendorId, vendorName, itemName ->
                        val encodedVendor = URLEncoder.encode(vendorName, "UTF-8")
                        val encodedItem = URLEncoder.encode(itemName, "UTF-8")
                        navController.navigate("user_chat/$vendorId/$encodedVendor/$encodedItem")
                    },
                    onRate = { rentalId, deviceName, existingRatingValue ->
                        ratingBookingType = "rental"
                        ratingBookingId = rentalId
                        ratingItemName = deviceName
                        selectedRating = existingRatingValue
                        existingRating = existingRatingValue
                        showRatingDialog = true
                    },
                    rentalRatings = rentalRatings
                )
                1 -> SpaceBookingsTab(
                    bookings = bookings,
                    isLoading = isLoadingBookings,
                    error = bookingError,
                    selectedFilter = selectedBookingFilter,
                    onFilterChange = { selectedBookingFilter = it },
                    onCancel = { cancelBooking = it },
                    onRetry = { loadBookings() },
                    onChat = { vendorId, vendorName, itemName ->
                        val encodedVendor = URLEncoder.encode(vendorName, "UTF-8")
                        val encodedItem = URLEncoder.encode(itemName, "UTF-8")
                        navController.navigate("user_chat/$vendorId/$encodedVendor/$encodedItem")
                    },
                    onRate = { bookingId, propertyName, existingRatingValue ->
                        ratingBookingType = "space"
                        ratingBookingId = bookingId
                        ratingItemName = propertyName
                        selectedRating = existingRatingValue
                        existingRating = existingRatingValue
                        showRatingDialog = true
                    },
                    spaceRatings = spaceRatings
                )
            }
        }
    }

    // Cancel rental confirmation dialog
    cancelRental?.let { rental ->
        AlertDialog(
            onDismissRequest = { cancelRental = null },
            title = { Text("Cancel Device Rental") },
            text = { Text("Cancel the rental for \"${rental.device_name}\"?") },
            confirmButton = {
                Button(
                    onClick = { performCancelRental(rental) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Cancel Rental")
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelRental = null }) { Text("Keep") }
            }
        )
    }

    // Cancel booking confirmation dialog
    cancelBooking?.let { booking ->
        AlertDialog(
            onDismissRequest = { cancelBooking = null },
            title = { Text("Cancel Space Booking") },
            text = { Text("Cancel booking for \"${booking.property_name}\"?") },
            confirmButton = {
                Button(
                    onClick = { performCancelBooking(booking) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Cancel Booking")
                }
            },
            dismissButton = {
                TextButton(onClick = { cancelBooking = null }) { Text("Keep") }
            }
        )
    }
    
    // Rating Dialog
    if (showRatingDialog) {
        AlertDialog(
            onDismissRequest = { 
                showRatingDialog = false
                selectedRating = 0
            },
            title = { Text("Rate Your Experience") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(ratingItemName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.Center) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { selectedRating = star }) {
                                Icon(
                                    if (star <= selectedRating) Icons.Default.Star else Icons.Default.StarOutline,
                                    contentDescription = "Star $star",
                                    tint = if (star <= selectedRating) Color(0xFFFFB300) else Color.Gray,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }
                    }
                    if (selectedRating > 0) {
                        Text(
                            when (selectedRating) {
                                1 -> "Poor"
                                2 -> "Fair"
                                3 -> "Good"
                                4 -> "Very Good"
                                5 -> "Excellent"
                                else -> ""
                            },
                            color = Color(0xFFFFB300),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val userId = SessionManager.userId ?: return@Button
                        isSubmittingRating = true
                        scope.launch {
                            try {
                                val request = SubmitRatingRequest(
                                    user_id = userId,
                                    booking_type = ratingBookingType,
                                    booking_id = ratingBookingId,
                                    rating = selectedRating.toFloat()
                                )
                                val response = ApiClient.apiService.submitRating(request)
                                if (response.isSuccessful && response.body()?.success == true) {
                                    actionMessage = "Rating submitted! Thank you!"
                                    actionSuccess = true
                                } else {
                                    actionMessage = response.body()?.message ?: "Failed to submit rating"
                                    actionSuccess = false
                                }
                            } catch (e: Exception) {
                                actionMessage = "Error: ${e.message}"
                                actionSuccess = false
                            } finally {
                                isSubmittingRating = false
                                showRatingDialog = false
                                selectedRating = 0
                            }
                        }
                    },
                    enabled = selectedRating > 0 && !isSubmittingRating,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    if (isSubmittingRating) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Submit Rating")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showRatingDialog = false
                    selectedRating = 0
                }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DeviceRentalsTab(
    rentals: List<UserRental>,
    isLoading: Boolean,
    error: String,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    onCancel: (UserRental) -> Unit,
    onRetry: () -> Unit,
    onChat: (vendorId: Int, vendorName: String, itemName: String) -> Unit = { _, _, _ -> },
    onRate: (rentalId: Int, deviceName: String, existingRating: Int) -> Unit = { _, _, _ -> },
    rentalRatings: Map<Int, Int> = emptyMap()
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(12.dp))

        // Filter chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedFilter == "all", onClick = { onFilterChange("all") }, label = { Text("All") })
            FilterChip(selected = selectedFilter == "pending", onClick = { onFilterChange("pending") }, label = { Text("Pending") })
            FilterChip(selected = selectedFilter == "active", onClick = { onFilterChange("active") }, label = { Text("Active") })
            FilterChip(selected = selectedFilter == "completed", onClick = { onFilterChange("completed") }, label = { Text("Done") })
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (error.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚠️ $error", color = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) { Text("Retry") }
                }
            }
        } else if (rentals.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📦", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No device rentals", fontWeight = FontWeight.Bold)
                    Text("Your device rentals will appear here", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(rentals) { rental ->
                    val existingRatingValue = rentalRatings[rental.id] ?: 0
                    DeviceRentalCard(
                        rental = rental,
                        onCancel = { onCancel(rental) },
                        onChat = onChat,
                        onRate = { onRate(rental.id, rental.device_name, existingRatingValue) },
                        existingRating = existingRatingValue
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun SpaceBookingsTab(
    bookings: List<SpaceBooking>,
    isLoading: Boolean,
    error: String,
    selectedFilter: String,
    onFilterChange: (String) -> Unit,
    onCancel: (SpaceBooking) -> Unit,
    onRetry: () -> Unit,
    onChat: (vendorId: Int, vendorName: String, itemName: String) -> Unit = { _, _, _ -> },
    onRate: (bookingId: Int, propertyName: String, existingRating: Int) -> Unit = { _, _, _ -> },
    spaceRatings: Map<Int, Int> = emptyMap()
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Spacer(modifier = Modifier.height(12.dp))

        // Filter chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedFilter == "all", onClick = { onFilterChange("all") }, label = { Text("All") })
            FilterChip(selected = selectedFilter == "pending", onClick = { onFilterChange("pending") }, label = { Text("Pending") })
            FilterChip(selected = selectedFilter == "confirmed", onClick = { onFilterChange("confirmed") }, label = { Text("Confirmed") })
            FilterChip(selected = selectedFilter == "completed", onClick = { onFilterChange("completed") }, label = { Text("Done") })
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (error.isNotEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚠️ $error", color = Color(0xFFD32F2F))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = onRetry) { Text("Retry") }
                }
            }
        } else if (bookings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🏢", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No space bookings", fontWeight = FontWeight.Bold)
                    Text("Your space bookings will appear here", fontSize = 13.sp, color = Color.Gray)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(bookings) { booking ->
                    val existingRatingValue = spaceRatings[booking.id] ?: 0
                    SpaceBookingCardItem(
                        booking = booking,
                        onCancel = { onCancel(booking) },
                        onChat = onChat,
                        onRate = { onRate(booking.id, booking.property_name, existingRatingValue) },
                        existingRating = existingRatingValue
                    )
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun DeviceRentalCard(
    rental: UserRental,
    onCancel: () -> Unit,
    onChat: (vendorId: Int, vendorName: String, itemName: String) -> Unit = { _, _, _ -> },
    onRate: () -> Unit = {},
    existingRating: Int = 0
) {
    val statusColor = when (rental.status) {
        "pending" -> Color(0xFFFF9800)
        "active" -> Color(0xFF2E7D32)
        "completed" -> Color(0xFF2563EB)
        "cancelled" -> Color(0xFFD32F2F)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Devices, null, Modifier.size(16.dp), tint = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(rental.device_name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Text(rental.category, fontSize = 12.sp, color = Color.Gray)
                }
                Surface(shape = RoundedCornerShape(20.dp), color = statusColor.copy(alpha = 0.1f)) {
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

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("From", fontSize = 11.sp, color = Color.Gray)
                    Text(rental.start_date, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Column {
                    Text("To", fontSize = 11.sp, color = Color.Gray)
                    Text(rental.end_date, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Column {
                    Text("Amount", fontSize = 11.sp, color = Color.Gray)
                    Text("₹${rental.total_amount}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2563EB))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(rental.vendor_company_name, fontSize = 12.sp, color = Color.Gray)
            }

            if (rental.status == "pending") {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Icon(Icons.Default.Cancel, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cancel Rental")
                }
            }
            
            // Chat with Vendor button for active/pending rentals
            if (rental.status in listOf("active", "pending") && rental.vendor_id != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onChat(rental.vendor_id, rental.vendor_company_name, rental.device_name) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Icon(Icons.Default.Chat, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat with Vendor")
                }
            }
            
            // Rate button for completed rentals
            if (rental.status == "completed") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onRate,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (existingRating > 0) Color(0xFF2E7D32) else Color(0xFFFF9800)
                    )
                ) {
                    Icon(
                        if (existingRating > 0) Icons.Default.Edit else Icons.Default.Star, 
                        null, 
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (existingRating > 0) {
                        Text("Edit Rating ")
                        repeat(existingRating) {
                            Icon(Icons.Default.Star, null, modifier = Modifier.size(14.dp), tint = Color(0xFFFFD700))
                        }
                    } else {
                        Text("Rate Experience")
                    }
                }
            }
        }
    }
}

@Composable
private fun SpaceBookingCardItem(
    booking: SpaceBooking,
    onCancel: () -> Unit,
    onChat: (vendorId: Int, vendorName: String, itemName: String) -> Unit = { _, _, _ -> },
    onRate: () -> Unit = {},
    existingRating: Int = 0
) {
    val statusColor = when (booking.status) {
        "pending" -> Color(0xFFFF9800)
        "confirmed" -> Color(0xFF2E7D32)
        "completed" -> Color(0xFF2563EB)
        "cancelled" -> Color(0xFFD32F2F)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MeetingRoom, null, Modifier.size(16.dp), tint = Color(0xFF8B5CF6))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(booking.property_name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    Text(booking.property_type, fontSize = 12.sp, color = Color(0xFF8B5CF6))
                }
                Surface(shape = RoundedCornerShape(20.dp), color = statusColor.copy(alpha = 0.1f)) {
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

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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

            Spacer(modifier = Modifier.height(8.dp))

            if (!booking.location.isNullOrEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, Modifier.size(14.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(booking.location, fontSize = 12.sp, color = Color.Gray)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Store, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                Spacer(modifier = Modifier.width(4.dp))
                Text(booking.vendor_name, fontSize = 12.sp, color = Color.Gray)
            }

            if (booking.status == "pending") {
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Icon(Icons.Default.Cancel, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cancel Booking")
                }
            }
            
            // Chat with Vendor button for active/pending bookings
            if (booking.status in listOf("active", "confirmed", "pending") && booking.vendor_id != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { onChat(booking.vendor_id, booking.vendor_name, booking.property_name) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Icon(Icons.Default.Chat, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Chat with Vendor")
                }
            }
            
            // Rate button for completed bookings
            if (booking.status == "completed") {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onRate,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (existingRating > 0) Color(0xFF2E7D32) else Color(0xFFFF9800)
                    )
                ) {
                    Icon(
                        if (existingRating > 0) Icons.Default.Edit else Icons.Default.Star, 
                        null, 
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (existingRating > 0) {
                        Text("Edit Rating ")
                        repeat(existingRating) {
                            Icon(Icons.Default.Star, null, modifier = Modifier.size(14.dp), tint = Color(0xFFFFD700))
                        }
                    } else {
                        Text("Rate Experience")
                    }
                }
            }
        }
    }
}
