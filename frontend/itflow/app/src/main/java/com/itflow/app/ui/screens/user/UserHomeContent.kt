package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.itflow.app.network.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/**
 * Home content without the bottom bar (used inside UserMainScreen)
 */
@Composable
fun UserHomeContent(
    navController: NavController,
    userName: String = "User"
) {
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    
    // State for active rentals
    var activeRentals by remember { mutableStateOf<List<UserRental>>(emptyList()) }
    var isLoadingRentals by remember { mutableStateOf(true) }
    
    // State for upcoming returns
    var upcomingReturns by remember { mutableStateOf<List<UserRental>>(emptyList()) }
    var isLoadingReturns by remember { mutableStateOf(true) }
    
    // State for AI recommendations
    var recommendations by remember { mutableStateOf<List<RecommendedDevice>>(emptyList()) }
    var isLoadingRecommendations by remember { mutableStateOf(true) }
    
    // Load data on screen load
    LaunchedEffect(Unit) {
        val userId = SessionManager.userId ?: return@LaunchedEffect
        
        // Load active rentals
        scope.launch {
            try {
                val response = ApiClient.apiService.getUserRentals(
                    UserRentalsRequest(user_id = userId, status = "active")
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    activeRentals = response.body()!!.rentals
                    
                    // Filter for upcoming returns (ending within 3 days)
                    val today = LocalDate.now()
                    upcomingReturns = activeRentals.filter { rental ->
                        try {
                            val endDate = LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
                            val daysUntilReturn = ChronoUnit.DAYS.between(today, endDate)
                            daysUntilReturn in 0..3
                        } catch (e: Exception) {
                            false
                        }
                    }.sortedBy { it.end_date }
                }
            } catch (e: Exception) { }
            isLoadingRentals = false
            isLoadingReturns = false
        }
        
        // Load AI recommendations
        scope.launch {
            try {
                val response = ApiClient.apiService.getAiRecommendations(
                    UserIdRequest(user_id = userId)
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    recommendations = response.body()!!.recommendations
                }
            } catch (e: Exception) { }
            isLoadingRecommendations = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FC))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {

        HomeHeaderSection(
            userName = SessionManager.userName ?: userName,
            navController = navController
        )

        Spacer(modifier = Modifier.height(16.dp))

        HomeSearchBar(navController)

        Spacer(modifier = Modifier.height(20.dp))

        HomeQuickActionsSection(navController)

        Spacer(modifier = Modifier.height(24.dp))

        HomeRecommendedSection(
            navController = navController,
            recommendations = recommendations,
            isLoading = isLoadingRecommendations
        )

        Spacer(modifier = Modifier.height(24.dp))

        HomeActiveRentalsSection(
            navController = navController,
            activeRentals = activeRentals,
            isLoading = isLoadingRentals
        )

        Spacer(modifier = Modifier.height(24.dp))

        HomeUpcomingReturnsSection(
            upcomingReturns = upcomingReturns,
            isLoading = isLoadingReturns,
            navController = navController
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun HomeHeaderSection(
    userName: String,
    navController: NavController
) {
    val greeting = when (java.time.LocalTime.now().hour) {
        in 0..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        else -> "Good Evening"
    }
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF1E3A8A),
                        Color(0xFF3B82F6)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "$greeting,",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Text(
                    userName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Welcome back!",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
            }
            
            // Profile Avatar - Clickable
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(4.dp, CircleShape)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable { navController.navigate("user_profile") },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userName.firstOrNull()?.uppercase() ?: "U",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF3B82F6)
                )
            }
        }
    }
}

@Composable
private fun HomeSearchBar(navController: NavController) {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        placeholder = { Text("Search devices, rooms…") },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { navController.navigate("rent_devices") },
        shape = RoundedCornerShape(14.dp),
        trailingIcon = {
            Icon(Icons.Default.Search, contentDescription = "Search")
        },
        singleLine = true,
        enabled = false // Makes the whole field clickable
    )
}

@Composable
private fun HomeQuickActionsSection(navController: NavController) {
    Column {

        Text("Quick Actions", fontWeight = FontWeight.SemiBold, color = Color.Black)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            HomeQuickActionItem(
                icon = Icons.Default.Laptop,
                title = "Rent Device",
                subtitle = "Browse devices",
                color = Color(0xFF3B82F6),
                modifier = Modifier.weight(1f)
            ) {
                navController.navigate("rent_devices")
            }

            HomeQuickActionItem(
                icon = Icons.Default.MeetingRoom,
                title = "Book Room",
                subtitle = "Find spaces",
                color = Color(0xFF8B5CF6),
                modifier = Modifier.weight(1f)
            ) {
                navController.navigate("user_book_room")
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Create Bundle - Full width action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(16.dp))
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFF10B981), Color(0xFF059669))
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable { navController.navigate("user_bundle") }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Layers, tint = Color.White, contentDescription = null, modifier = Modifier.size(24.dp))
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text("Create Bundle", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Select multiple devices & book together", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            }
            
            Icon(Icons.Default.ArrowForward, tint = Color.White, contentDescription = null)
        }
    }
}

@Composable
private fun HomeQuickActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .height(80.dp) // Fixed height for equal sizing
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, tint = color, contentDescription = title, modifier = Modifier.size(24.dp))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(subtitle, fontSize = 11.sp, color = Color.Gray)
        }
    }
}

@Composable
private fun HomeRecommendedSection(
    navController: NavController,
    recommendations: List<RecommendedDevice>,
    isLoading: Boolean
) {
    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("✨ Recommended for You", fontWeight = FontWeight.SemiBold, color = Color.Black)
            Text(
                "Ask AI",
                color = Color(0xFF3566F2),
                modifier = Modifier.clickable {
                    navController.navigate("user_chat_ai")
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color(0xFF3566F2),
                    strokeWidth = 2.dp
                )
            }
        } else if (recommendations.isEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(16.dp))
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .clickable { navController.navigate("rent_devices") }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Explore, tint = Color(0xFF3566F2), contentDescription = null)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Explore Devices", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("Browse our catalog to get personalized recommendations", fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                recommendations.take(2).forEach { device ->
                    HomeRecommendedCard(
                        device = device,
                        onClick = {
                            navController.navigate("device_details/${device.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeRecommendedCard(
    device: RecommendedDevice,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(
            device.recommendation_reason ?: "Recommended",
            fontSize = 10.sp,
            color = Color(0xFF10B981)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Icon(Icons.Default.Laptop, contentDescription = null, tint = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            device.name,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = Color.Black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            device.category ?: "",
            fontSize = 11.sp,
            color = Color.Gray,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (device.daily_rate != null) {
            Text(
                "₹${device.daily_rate}/day",
                fontSize = 12.sp,
                color = Color(0xFF3566F2),
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text("View →", color = Color(0xFF3566F2), fontSize = 12.sp)
    }
}

@Composable
private fun HomeActiveRentalsSection(
    navController: NavController,
    activeRentals: List<UserRental>,
    isLoading: Boolean
) {
    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Active Rentals", fontWeight = FontWeight.SemiBold, color = Color.Black)
            if (activeRentals.isNotEmpty()) {
                Text(
                    "View All",
                    color = Color(0xFF3566F2),
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        navController.navigate("user_active_rentals")
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color(0xFF3566F2),
                    strokeWidth = 2.dp
                )
            }
        } else if (activeRentals.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(16.dp))
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .clickable { navController.navigate("rent_devices") }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Devices, tint = Color.Gray, contentDescription = null)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("No Active Rentals", fontWeight = FontWeight.Bold, color = Color.Black)
                        Text("Rent a device to get started", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            // Show up to 2 active rentals
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                activeRentals.take(2).forEach { rental ->
                    ActiveRentalCard(
                        rental = rental,
                        onClick = { navController.navigate("user_active_rentals") }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveRentalCard(
    rental: UserRental,
    onClick: () -> Unit
) {
    // Calculate days remaining
    val daysRemaining = try {
        val today = LocalDate.now()
        val endDate = LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        ChronoUnit.DAYS.between(today, endDate).toInt()
    } catch (e: Exception) {
        -1
    }
    
    val statusColor = when (rental.status) {
        "active" -> Color(0xFF10B981)
        "pending" -> Color(0xFFF59E0B)
        else -> Color.Gray
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(rental.device_name, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(
                    rental.vendor_company_name,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = statusColor.copy(alpha = 0.1f)
            ) {
                Text(
                    rental.status.replaceFirstChar { it.uppercaseChar() },
                    color = statusColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Return: ${rental.end_date.take(10)}",
                fontSize = 12.sp,
                color = Color.Gray
            )
            if (daysRemaining >= 0) {
                Text(
                    if (daysRemaining == 0) "Due Today"
                    else if (daysRemaining == 1) "1 day left"
                    else "$daysRemaining days left",
                    fontSize = 12.sp,
                    color = if (daysRemaining <= 1) Color(0xFFF59E0B) else Color(0xFF3566F2),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun HomeUpcomingReturnsSection(
    upcomingReturns: List<UserRental>,
    isLoading: Boolean,
    navController: NavController
) {
    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Upcoming Returns", fontWeight = FontWeight.SemiBold, color = Color.Black)
            if (upcomingReturns.isNotEmpty()) {
                Text(
                    "View All",
                    color = Color(0xFF3566F2),
                    fontSize = 12.sp,
                    modifier = Modifier.clickable {
                        navController.navigate("user_upcoming_returns")
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color(0xFF3566F2),
                    strokeWidth = 2.dp
                )
            }
        } else if (upcomingReturns.isEmpty()) {
            // No upcoming returns
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(6.dp, RoundedCornerShape(16.dp))
                    .background(Color.White, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("All Clear!", fontWeight = FontWeight.Bold, color = Color.Black)
                    Text("No devices due for return in the next 3 days", fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            // Show upcoming returns
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                upcomingReturns.forEach { rental ->
                    UpcomingReturnCard(
                        rental = rental,
                        onClick = { navController.navigate("user_upcoming_returns") }
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingReturnCard(
    rental: UserRental,
    onClick: () -> Unit
) {
    // Calculate days until return
    val daysUntilReturn = try {
        val today = LocalDate.now()
        val endDate = LocalDate.parse(rental.end_date.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        ChronoUnit.DAYS.between(today, endDate).toInt()
    } catch (e: Exception) {
        -1
    }
    
    val urgencyColor = when {
        daysUntilReturn <= 0 -> Color(0xFFDC2626) // Red - overdue or today
        daysUntilReturn == 1 -> Color(0xFFF59E0B) // Orange - tomorrow
        else -> Color(0xFF3B82F6) // Blue - 2-3 days
    }
    
    val urgencyLabel = when {
        daysUntilReturn < 0 -> "Overdue"
        daysUntilReturn == 0 -> "Return Today"
        daysUntilReturn == 1 -> "Tomorrow"
        else -> "In $daysUntilReturn days"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Icon with urgency indicator
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(urgencyColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Schedule,
                contentDescription = null,
                tint = urgencyColor,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(rental.device_name, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(
                "Return by ${rental.end_date.take(10)}",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }

        // Urgency badge
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = urgencyColor.copy(alpha = 0.1f)
        ) {
            Text(
                urgencyLabel,
                color = urgencyColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
