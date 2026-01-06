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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/* ---------------- MAIN SCREEN ---------------- */

@Composable
fun UserHomeScreen(
    navController: NavController,
    userName: String = "Jayanth"
) {
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Color(0xFFF6F8FC),
        bottomBar = { BottomNavBar(navController) }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {

            HeaderSection(userName)

            Spacer(modifier = Modifier.height(16.dp))

            SearchBar()

            Spacer(modifier = Modifier.height(20.dp))

            QuickActionsSection(navController)

            Spacer(modifier = Modifier.height(24.dp))

            RecommendedSection(navController)

            Spacer(modifier = Modifier.height(24.dp))

            ActiveRentalsSection(navController)

            Spacer(modifier = Modifier.height(24.dp))

            UpcomingReturnsSection()

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

/* ---------------- HEADER ---------------- */

@Composable
private fun HeaderSection(userName: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(modifier = Modifier.weight(1f)) {
            Text("Good Morning,", fontSize = 14.sp, color = Color.Gray)
            Text(userName, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(Color(0xFFDCE7FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = userName.first().toString(),
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3566F2)
            )
        }
    }
}

/* ---------------- SEARCH ---------------- */

@Composable
private fun SearchBar() {
    OutlinedTextField(
        value = "",
        onValueChange = {},
        placeholder = { Text("Search devices, rooms…") },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        trailingIcon = {
            Icon(Icons.Default.Tune, contentDescription = "Filter")
        },
        singleLine = true
    )
}

/* ---------------- QUICK ACTIONS ---------------- */

@Composable
private fun QuickActionsSection(navController: NavController) {
    Column {

        Text("Quick Actions", fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            QuickActionItem(
                icon = Icons.Default.Laptop,
                title = "Rent Device",
                color = Color(0xFF3B82F6)
            ) {
                navController.navigate("rent_devices")
            }

            QuickActionItem(
                icon = Icons.Default.LocationOn,
                title = "Book Room",
                color = Color(0xFF8B5CF6)
            ) {
                navController.navigate("user_book_room")
            }

            QuickActionItem(
                icon = Icons.Default.AutoAwesome,
                title = "Bundle",
                color = Color(0xFF10B981)
            ) {
                navController.navigate("user_bundle")
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    title: String,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(100.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, tint = color, contentDescription = title)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

/* ---------------- RECOMMENDED ---------------- */

@Composable
private fun RecommendedSection(navController: NavController) {
    Column {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("✨ Recommended by AI", fontWeight = FontWeight.SemiBold)
            Text(
                "Ask AI",
                color = Color(0xFF3566F2),
                modifier = Modifier.clickable {
                    navController.navigate("user_support")
                }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            RecommendedCard {
                navController.navigate("recommended_details")
            }

            RecommendedCard { }
        }
    }
}

@Composable
private fun RecommendedCard(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(160.dp)
            .shadow(6.dp, RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {

        Text("Best Match", fontSize = 10.sp, color = Color(0xFF10B981))
        Spacer(modifier = Modifier.height(6.dp))
        Icon(Icons.Default.Laptop, contentDescription = null)
        Spacer(modifier = Modifier.height(6.dp))
        Text("MacBook Pro M2", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text("For AI Training", fontSize = 11.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(6.dp))
        Text("View →", color = Color(0xFF3566F2), fontSize = 12.sp)
    }
}

/* ---------------- ACTIVE RENTALS ---------------- */

@Composable
private fun ActiveRentalsSection(navController: NavController) {
    Column {

        Text("Active Rentals", fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(16.dp))
                .background(Color.White, RoundedCornerShape(16.dp))
                .clickable {
                    navController.navigate("user_my_rentals")
                }
                .padding(16.dp)
        ) {

            Text("Dell PowerEdge Server", fontWeight = FontWeight.Bold)
            Text("Running • Healthy", color = Color(0xFF10B981), fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Time Remaining 02:45:00")
        }
    }
}

/* ---------------- UPCOMING RETURNS ---------------- */

@Composable
private fun UpcomingReturnsSection() {
    Column {

        Text("Upcoming Returns", fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(6.dp, RoundedCornerShape(16.dp))
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(Icons.Default.CalendarToday, contentDescription = null)
            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text("HP Workstation", fontWeight = FontWeight.Bold)
                Text("Pickup Today, 6 PM", fontSize = 12.sp)
            }

            Text("Pending", color = Color(0xFFF59E0B), fontSize = 12.sp)
        }
    }
}

/* ---------------- BOTTOM NAV ---------------- */

@Composable
private fun BottomNavBar(
    navController: NavController
) {
    NavigationBar {

        NavigationBarItem(
            selected = true,
            onClick = {},
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("rent_devices")
            },
            icon = { Icon(Icons.Default.Search, null) },
            label = { Text("Explore") }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("user_my_rentals")
            },
            icon = { Icon(Icons.Default.Event, null) },
            label = { Text("Bookings") }
        )

        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("user_support")
            },
            icon = { Icon(Icons.Default.SupportAgent, null) },
            label = { Text("Support") }
        )

        /* ✅ PROFILE → UserProfile.kt */
        NavigationBarItem(
            selected = false,
            onClick = {
                navController.navigate("user_profile")
            },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") }
        )
    }
}

