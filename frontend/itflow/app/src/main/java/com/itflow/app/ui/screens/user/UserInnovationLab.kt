package com.itflow.app.ui.screens.user

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.itflow.app.network.ApiClient
import com.itflow.app.network.RentalProperty
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserInnovationLabScreen(
    navController: NavController,
    propertyId: Int
) {
    var property by remember { mutableStateOf<RentalProperty?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    // Load property details
    fun loadProperty() {
        isLoading = true
        errorMessage = ""
        scope.launch {
            try {
                val response = ApiClient.apiService.getAllProperties()
                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    if (result.success) {
                        // Find the property with matching ID
                        property = result.properties.find { it.id == propertyId }
                        if (property == null) {
                            errorMessage = "Property not found"
                        }
                    } else {
                        errorMessage = "Failed to load property"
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
                text = property?.name ?: "Property Details",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { loadProperty() }) {
                Icon(Icons.Default.Refresh, "Refresh", tint = Color.Gray)
            }
        }

        // Loading State
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF2563EB))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Loading property details...", color = Color.Gray)
                }
            }
        }
        // Error State
        else if (errorMessage.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("⚠️", fontSize = 40.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(errorMessage, color = Color(0xFFD32F2F))
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { loadProperty() }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
        // Property Details
        else if (property != null) {
            val prop = property!!

            /* ---------------- IMAGE / PREVIEW CARD ---------------- */

            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFE9EEF5)),
                contentAlignment = Alignment.Center
            ) {
                if (!prop.image_url.isNullOrEmpty()) {
                    AsyncImage(
                        model = prop.image_url,
                        contentDescription = prop.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(
                        text = when (prop.property_type) {
                            "Innovation Lab" -> "🔬"
                            "Meeting Room" -> "💼"
                            "Conference Hall" -> "🎤"
                            "Co-working Space" -> "💻"
                            "Training Room" -> "📚"
                            else -> "🏢"
                        },
                        fontSize = 64.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            /* ---------------- TITLE & STATUS ---------------- */

            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = prop.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (prop.status == "available") Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                ) {
                    Text(
                        text = if (prop.status == "available") "Available" else prop.status.replaceFirstChar { it.uppercaseChar() },
                        fontSize = 12.sp,
                        color = if (prop.status == "available") Color(0xFF2E7D32) else Color(0xFFFF9800),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = prop.property_type,
                fontSize = 14.sp,
                color = Color(0xFF2563EB),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Description
            if (!prop.description.isNullOrEmpty()) {
                Text(
                    text = prop.description,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Location
            if (!prop.location.isNullOrEmpty()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = Color.Gray
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(prop.location, fontSize = 13.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            /* ---------------- STATS ROW ---------------- */

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatCard(
                    icon = Icons.Default.People,
                    value = "${prop.capacity}",
                    label = "Capacity"
                )
                StatCard(
                    icon = Icons.Default.AccessTime,
                    value = "₹${prop.hourly_rate}",
                    label = "Per Hour"
                )
                if (!prop.daily_rate.isNullOrEmpty()) {
                    StatCard(
                        icon = Icons.Default.CalendarMonth,
                        value = "₹${prop.daily_rate}",
                        label = "Per Day"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            /* ---------------- AMENITIES ---------------- */

            if (!prop.amenities.isNullOrEmpty()) {
                Text(
                    text = "Amenities",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val amenitiesList = prop.amenities.split(",").map { it.trim() }
                    amenitiesList.take(4).forEach { amenity ->
                        AmenityChip(amenity)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            /* ---------------- VENDOR INFO ---------------- */

            if (!prop.vendor_name.isNullOrEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF2563EB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Store,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prop.vendor_name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            if (!prop.vendor_rating.isNullOrEmpty() && prop.vendor_rating != "0.0") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = Color(0xFFFFC107)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = prop.vendor_rating,
                                        fontSize = 13.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            /* ---------------- BOOK BUTTON ---------------- */

            Button(
                onClick = {
                    navController.navigate("user_innovation_booking/${prop.id}")
                },
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2563EB)
                ),
                enabled = prop.status == "available"
            ) {
                Icon(Icons.Default.Event, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Book Room (₹${prop.hourly_rate}/hr)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(vertical = 16.dp, horizontal = 20.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF2563EB),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = Color.Gray
        )
    }
}

@Composable
private fun AmenityChip(amenity: String) {
    val (icon, label) = when {
        amenity.contains("wifi", ignoreCase = true) -> Icons.Default.Wifi to "WiFi"
        amenity.contains("projector", ignoreCase = true) || amenity.contains("4k", ignoreCase = true) -> Icons.Default.Videocam to "Projector"
        amenity.contains("ac", ignoreCase = true) || amenity.contains("air", ignoreCase = true) -> Icons.Default.AcUnit to "AC"
        amenity.contains("power", ignoreCase = true) || amenity.contains("backup", ignoreCase = true) -> Icons.Default.Power to "Power"
        amenity.contains("coffee", ignoreCase = true) || amenity.contains("cafeteria", ignoreCase = true) -> Icons.Default.Coffee to "Coffee"
        amenity.contains("parking", ignoreCase = true) -> Icons.Default.LocalParking to "Parking"
        else -> Icons.Default.CheckCircle to amenity.take(8)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(vertical = 12.dp, horizontal = 14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF2563EB)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontSize = 11.sp
        )
    }
}
