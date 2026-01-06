@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.itflow.navigation.VendorRoutes

/* ---------------- MAIN SCREEN ---------------- */

@Composable
fun VendorHomeScreen(navController: NavController) {

    Scaffold(
        containerColor = Color(0xFFF6F8FC),
        bottomBar = { VendorBottomNav(navController) }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            VendorHeader()
            VendorStats()
            VendorActions(navController)
            RecentActivity()
            AIInsightCard(navController)

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/* ---------------- HEADER ---------------- */

@Composable
private fun VendorHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF2D6BFF), Color(0xFF4B7BFF))
                )
            )
            .padding(16.dp)
    ) {

        Column {
            Text("Verified Vendor", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            Text(
                "TechSolutions Inc.",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text("ID: VND-2024-882", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }

        Icon(
            Icons.Default.Notifications,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.align(Alignment.TopEnd)
        )
    }
}

/* ---------------- STATS ---------------- */

@Composable
private fun VendorStats() {
    Row(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        StatCard("124", "Devices")
        StatCard("12", "Active Bids")
        StatCard("4.8", "Rating")
    }
}

@Composable
private fun StatCard(value: String, label: String) {
    Card(
        modifier = Modifier.width(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF3F6BFF))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, color = Color.White, fontWeight = FontWeight.Bold)
            Text(label, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
        }
    }
}

/* ---------------- ACTIONS (FIXED ALIGNMENT) ---------------- */

@Composable
private fun VendorActions(navController: NavController) {

    Column(modifier = Modifier.padding(16.dp)) {

        Row(modifier = Modifier.fillMaxWidth()) {

            ActionCard(
                icon = Icons.Default.Inventory,
                title = "Inventory",
                modifier = Modifier.weight(1f)
            ) {
                navController.navigate(VendorRoutes.VENDOR_INVENTORY)
            }

            Spacer(modifier = Modifier.width(12.dp))

            ActionCard(
                icon = Icons.Default.Gavel,
                title = "My Bids",
                modifier = Modifier.weight(1f)
            ) {
                navController.navigate(VendorRoutes.VENDOR_MY_BIDS)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {

            ActionCard(
                icon = Icons.Default.Analytics,
                title = "Analytics",
                modifier = Modifier.weight(1f)
            ) {
                navController.navigate(VendorRoutes.VENDOR_ANALYTICS)
            }

            Spacer(modifier = Modifier.width(12.dp))

            ActionCard(
                icon = Icons.Default.SupportAgent,
                title = "Support",
                modifier = Modifier.weight(1f)
            ) {
                navController.navigate(VendorRoutes.VENDOR_SUPPORT)
            }
        }
    }
}

@Composable
private fun ActionCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(120.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, tint = Color(0xFF3F6BFF))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.SemiBold)
        }
    }
}

/* ---------------- RECENT ACTIVITY ---------------- */

@Composable
private fun RecentActivity() {
    Column(modifier = Modifier.padding(16.dp)) {

        Text("Recent Activity", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(8.dp))

        ActivityItem(Icons.Default.Computer, "New Rental", "MacBook Pro", "2m ago")
        ActivityItem(Icons.Default.CheckCircle, "Bid Accepted", "Server Project", "2h ago")
        ActivityItem(Icons.Default.AttachMoney, "Payment", "₹45,000 credited", "1d ago")
    }
}

@Composable
private fun ActivityItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    time: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFEAF0FF)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = Color(0xFF3F6BFF))
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }

        Text(time, fontSize = 10.sp, color = Color.Gray)
    }
}

/* ---------------- AI INSIGHT ---------------- */

@Composable
private fun AIInsightCard(navController: NavController) {
    Card(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF6A5BFF), Color(0xFF8A3DFF))
                    )
                )
                .padding(16.dp)
        ) {
            Column {
                Text("AI Insight", color = Color.White.copy(alpha = 0.8f))
                Text("High Demand Alert", color = Color.White, fontWeight = FontWeight.Bold)
                Text("Laptops are in high demand this week.", color = Color.White)

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { navController.navigate(VendorRoutes.VENDOR_INVENTORY) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text("Add Inventory", color = Color(0xFF6A5BFF))
                }
            }
        }
    }
}

/* ---------------- BOTTOM NAV ---------------- */

@Composable
private fun VendorBottomNav(navController: NavController) {

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    fun navigate(route: String) {
        navController.navigate(route) {
            popUpTo(VendorRoutes.VENDOR_HOME)
            launchSingleTop = true
        }
    }

    NavigationBar {

        NavigationBarItem(
            selected = currentRoute == VendorRoutes.VENDOR_HOME,
            onClick = { navigate(VendorRoutes.VENDOR_HOME) },
            icon = { Icon(Icons.Default.Home, null) },
            label = { Text("Home") }
        )

        NavigationBarItem(
            selected = currentRoute == VendorRoutes.VENDOR_INVENTORY,
            onClick = { navigate(VendorRoutes.VENDOR_INVENTORY) },
            icon = { Icon(Icons.Default.Inventory, null) },
            label = { Text("Inventory") }
        )

        NavigationBarItem(
            selected = currentRoute == VendorRoutes.VENDOR_MY_BIDS,
            onClick = { navigate(VendorRoutes.VENDOR_MY_BIDS) },
            icon = { Icon(Icons.Default.Gavel, null) },
            label = { Text("Bids") }
        )

        NavigationBarItem(
            selected = currentRoute == VendorRoutes.VENDOR_PROFILE,
            onClick = { navigate(VendorRoutes.VENDOR_PROFILE) },
            icon = { Icon(Icons.Default.Person, null) },
            label = { Text("Profile") }
        )
    }
}

