package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.itflow.app.network.ApiClient
import com.itflow.app.network.RentalProperty
import kotlinx.coroutines.launch

/* ---------------- SCREEN ---------------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserBookRoomScreen(
    navController: NavController
) {
    var properties by remember { mutableStateOf<List<RentalProperty>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    // Function to load properties
    fun loadProperties() {
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                val response = ApiClient.apiService.getAllProperties()
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    if (result.success) {
                        properties = result.properties
                    } else {
                        errorMessage = "Failed to load properties"
                    }
                } else {
                    errorMessage = "Server error: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Network error: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    // Load properties on first composition
    LaunchedEffect(Unit) {
        loadProperties()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F7FB)),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        /* -------- TOP BAR -------- */

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = 16.dp),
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
                    text = "Book Spaces",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )

                // Refresh button
                IconButton(onClick = { loadProperties() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = Color.Gray
                    )
                }
            }
        }

        /* -------- LOADING STATE -------- */
        if (isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF2563EB))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Loading available spaces...", color = Color.Gray)
                    }
                }
            }
        }

        /* -------- ERROR STATE -------- */
        else if (errorMessage.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⚠️", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = errorMessage,
                            color = Color(0xFFD32F2F),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { loadProperties() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }

        /* -------- EMPTY STATE -------- */
        else if (properties.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(32.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("🏢", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No Spaces Available",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Check back later for available rooms",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        /* -------- PROPERTIES COUNT -------- */
        else {
            item {
                Text(
                    text = "${properties.size} spaces available",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            /* -------- PROPERTY LIST -------- */
            items(properties) { property ->
                PropertyCard(
                    property = property,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = {
                        // Navigate to property details/booking screen
                        navController.navigate("user_innovation_lab/${property.id}")
                    }
                )
            }
        }
    }
}

/* ---------------- PROPERTY CARD ---------------- */

@Composable
fun PropertyCard(
    property: RentalProperty,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isAvailable = property.status == "available"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(20.dp))
            .clickable(enabled = isAvailable) { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFE9EDF4)),
                contentAlignment = Alignment.Center
            ) {
                // Property Image or Placeholder
                if (!property.image_url.isNullOrEmpty()) {
                    AsyncImage(
                        model = property.image_url,
                        contentDescription = property.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = when (property.property_type) {
                                "Innovation Lab" -> "🔬"
                                "Meeting Room" -> "💼"
                                "Conference Hall" -> "🎤"
                                "Co-working Space" -> "💻"
                                "Training Room" -> "📚"
                                else -> "🏢"
                            },
                            fontSize = 48.sp
                        )
                    }
                }

                // Availability chip at top-right
                Box(modifier = Modifier.align(Alignment.TopEnd)) {
                    AvailabilityChip(isAvailable)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Property name
            Text(
                text = property.name,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Property type
            Text(
                text = property.property_type,
                fontSize = 13.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Location row
            if (!property.location.isNullOrEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = property.location,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Vendor info row
            if (!property.vendor_name.isNullOrEmpty()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "by ${property.vendor_name}",
                        fontSize = 12.sp,
                        color = Color(0xFF2563EB)
                    )
                    if (!property.vendor_rating.isNullOrEmpty() && property.vendor_rating != "0.0") {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = Color(0xFFFFC107)
                        )
                        Text(
                            text = property.vendor_rating,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom row with amenities, capacity and price
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Capacity chip
                CapacityChip(property.capacity)

                Spacer(modifier = Modifier.weight(1f))

                // Price
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "₹${property.hourly_rate}/hr",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    if (!property.daily_rate.isNullOrEmpty()) {
                        Text(
                            text = "₹${property.daily_rate}/day",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // Amenities preview
            if (!property.amenities.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = property.amenities,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Book button
            Button(
                onClick = onClick,
                enabled = isAvailable,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB),
                    disabledContainerColor = Color.Gray.copy(alpha = 0.3f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isAvailable) "Book Now" else "Unavailable",
                    color = Color.White
                )
            }
        }
    }
}

/* ---------------- CHIPS ---------------- */

@Composable
fun AvailabilityChip(isAvailable: Boolean) {

    val bgColor = if (isAvailable) Color(0xFFDFF6EA) else Color(0xFFFCE2E2)
    val textColor = if (isAvailable) Color(0xFF2E7D32) else Color(0xFFC62828)

    Box(
        modifier = Modifier
            .padding(8.dp)
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = if (isAvailable) "Available" else "Occupied",
            fontSize = 12.sp,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun CapacityChip(capacity: Int) {

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color(0xFFF1F3F8))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            Icon(
                imageVector = Icons.Default.People,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.Gray
            )

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "$capacity people",
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
