@file:OptIn(ExperimentalMaterial3Api::class)

package com.itflow.app.ui.screens.vendor

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

/**
 * Main screen with persistent bottom navigation bar for vendors
 */
@Composable
fun VendorMainScreen(
    rootNavController: NavController
) {
    val localNavController = rememberNavController()
    val navBackStackEntry by localNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = Color(0xFFF6F8FC),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == "vendor_home_content",
                    onClick = {
                        localNavController.navigate("vendor_home_content") {
                            popUpTo("vendor_home_content") { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )

                NavigationBarItem(
                    selected = currentRoute == "vendor_inventory_content",
                    onClick = {
                        localNavController.navigate("vendor_inventory_content") {
                            popUpTo("vendor_home_content")
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.Inventory, contentDescription = "Inventory") },
                    label = { Text("Devices") }
                )
                
                NavigationBarItem(
                    selected = currentRoute == "vendor_properties_content",
                    onClick = {
                        localNavController.navigate("vendor_properties_content") {
                            popUpTo("vendor_home_content")
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.MeetingRoom, contentDescription = "Properties") },
                    label = { Text("Spaces") }
                )
                
                NavigationBarItem(
                    selected = currentRoute == "vendor_bookings_content",
                    onClick = {
                        localNavController.navigate("vendor_bookings_content") {
                            popUpTo("vendor_home_content")
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.Book, contentDescription = "Bookings") },
                    label = { Text("Bookings") }
                )

                NavigationBarItem(
                    selected = currentRoute == "vendor_profile_content",
                    onClick = {
                        localNavController.navigate("vendor_profile_content") {
                            popUpTo("vendor_home_content")
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = localNavController,
            startDestination = "vendor_home_content",
            modifier = Modifier.padding(padding)
        ) {
            composable("vendor_home_content") {
                VendorHomeContent(rootNavController, localNavController)
            }
            composable("vendor_inventory_content") {
                VendorInventoryContent(rootNavController)
            }
            composable("vendor_properties_content") {
                VendorPropertiesContent(rootNavController)
            }
            composable("vendor_bookings_content") {
                VendorBookingsContent(rootNavController)
            }
            composable("vendor_bids_content") {
                VendorMyBidsScreen(rootNavController)
            }
            composable("vendor_tickets_content") {
                VendorTicketsContent(rootNavController)
            }
            composable("vendor_profile_content") {
                VendorProfileContent(rootNavController)
            }
        }
    }
}
